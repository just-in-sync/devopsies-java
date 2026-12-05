package controller;

import model.PortBinding;
import service.PortInspector;
import view.ConsoleView;

import java.io.IOException;
import java.util.List;

public class CliController {
    private final PortInspector portInspector;
    private final ConsoleView view;

    public CliController(
            PortInspector portInspector,
            ConsoleView view
    ) {
        this.portInspector = portInspector;
        this.view = view;
    }

    public void run(String[] args)
            throws IOException, InterruptedException
    {
        if (args.length < 2 || !"who".equalsIgnoreCase(args[0])) {
            view.renderUsage();
            return;
        }

        int port;
        try {
            port = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            view.renderError("Port must be a valid integer: " + args[1]);
            view.renderUsage();
            return;
        }

        if (port < 1 || port > 65535) {
            view.renderError("Port out of range (1-65535): " + port);
            view.renderUsage();
            return;
        }

        List<PortBinding> bindings = portInspector.findByPort(port);
        view.renderPortLookup(port, bindings);
    }
}
