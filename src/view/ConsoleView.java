package view;

import model.PortBinding;

import java.util.List;

public class ConsoleView {

    public void renderPortLookup(
            int port,
            List<PortBinding> bindings
    ) {
        if (bindings.isEmpty()) {
            System.out.println(
                    "Port " + port + " is FREE (no active socket found)."
            );
            return;
        }

        System.out.println("Port " + port + " is IN USE:");
        System.out.printf("%-6s %-22s %-12s %-8s %s%n",
                "PROTO", "LOCAL ADDRESS", "STATE", "PID", "PROCESS");
        for (PortBinding b : bindings) {
            System.out.printf("%-6s %-22s %-12s %-8d %s%n",
                    b.protocol(), b.localAddress(), b.state(), b.pid(), b.processName());
        }
    }

    public void renderError(String message) {
        System.err.println("Error: " + message);
    }

    public void renderUsage() {
        System.out.println("Usage: who <port>   (port must be 1-65535)");
    }
}
