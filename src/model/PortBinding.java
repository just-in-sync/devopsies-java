package model;

import java.util.Set;

public record PortBinding(
        int port,
        String protocol,
        String localAddress,
        String state,
        long pid,
        String processName
) {
    private static final Set<String> SYSTEM_PROCESSES = Set.of(
            "system", "idle", "svchost.exe", "lsass.exe", "csrss.exe", "services.exe", "wininit.exe"
    );

    public boolean isSystemProcess() {
        return processName != null && SYSTEM_PROCESSES.contains(processName.toLowerCase());
    }
}
