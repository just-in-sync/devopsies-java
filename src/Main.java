import controller.CliController;
import service.PortInspector;
import service.WindowsNetstatPortInspector;
import view.ConsoleView;

public class Main {
    public static void main(String[] args)
            throws Exception
    {
        PortInspector inspector = new WindowsNetstatPortInspector();
        ConsoleView view = new ConsoleView();
        CliController controller = new CliController(inspector, view);
        controller.run(args);
    }

    private static final class MainControllerWiring
            extends CliController
    {
        MainControllerWiring(
                PortInspector inspector,
                ConsoleView view
        ) {
            super(inspector, view);
        }
    }
}
