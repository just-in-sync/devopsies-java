package service;

import model.PortBinding;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WindowsNetstatPortInspector implements PortInspector{

    @Override
    public List<PortBinding> findByPort(int targetPort)
            throws IOException, InterruptedException {
        if (targetPort < 1 || targetPort > 65535) {
            throw new IllegalArgumentException("Port must be between 1 and 65535, got: " + targetPort);
        }

        Map<Long, String> pidToProcess = loadPidNames();
        List<PortBinding> results = new ArrayList<>();

        Process process = new ProcessBuilder("netstat", "-ano")
                .redirectErrorStream(true)
                .start();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
        )) {
            String line;
            while((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if(!trimmed.startsWith("TCP") && !trimmed.startsWith("UDP")){
                    continue;
                }

                String[] parts = trimmed.split("\\s+");
                if(parts.length < 4) {
                    continue;
                }

                String protocol = parts[0];
                String localAddress = parts[1];
                int port = extractPort(localAddress);
                if (port != targetPort) {
                    continue;
                }

                boolean isTcp = "TCP".equalsIgnoreCase(protocol);
                String state = isTcp && parts.length >= 5 ? parts[3] : "STATELESS";
                String pidToken = isTcp && parts.length >=5 ? parts[4] : parts[3];

                long pid;
                try{
                    pid = Long.parseLong(pidToken);
                } catch (NumberFormatException e) {
                    continue;
                }

                String procName = pidToProcess.getOrDefault(pid, "unknown");
                results.add(new PortBinding(port, protocol, localAddress, state, pid, procName));
            }
        }

        process.waitFor();
        return results;
    }

    private Map<Long, String> loadPidNames()
            throws IOException, InterruptedException
    {
        Map<Long, String> map = new HashMap<>();
        Process process = new ProcessBuilder(
                "tasklist", "/FO", "CSV", "/NH")
                .redirectErrorStream(true)
                .start();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                List<String> cols = parseCsvLine(line);
                if (cols.size() >= 2) {
                    try {
                        String imageName = cols.get(0);
                        long pid = Long.parseLong(cols.get(1).trim());
                        map.putIfAbsent(pid, imageName);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        process.waitFor();
        return map;
    }

    private int extractPort(String localAddress) {
        int colonIdx = localAddress.lastIndexOf(':');

        if (colonIdx < 0 || colonIdx == localAddress.length() - 1) {
            return -1;
        }

        String portPart = localAddress.substring(colonIdx + 1);

        try {
            return Integer.parseInt(portPart);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private List<String> parseCsvLine(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                out.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }

        out.add(current.toString());
        return out;
    }
}
