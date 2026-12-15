import cli.CommandRegistry;
import cli.Dispatcher;

public class App {
    public static void main(String[] args) {
        CommandRegistry registry = CommandRegistry.getInstance();
        Dispatcher dispatcher = new Dispatcher(registry);
        int dispatchResult = dispatcher.dispatch(args);
        System.exit(dispatchResult);
    }
}