package service;

import model.PortBinding;

import java.io.IOException;
import java.util.List;

public interface PortInspector {
    List<PortBinding> findByPort(int port)
        throws IOException, InterruptedException;
}
