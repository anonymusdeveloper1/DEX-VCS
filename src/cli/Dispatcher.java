package cli;

import core.services.Services;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;

public class Dispatcher {

    private final CommandRegistry registry;

    public Dispatcher(CommandRegistry registry){
        this.registry = registry;
    }


    public int dispatch(String[] args){

        if (args.length == 0 || !Objects.equals(args[0], "dex")){
            System.err.println("usage: dex <command> [args]. Try 'dex help'.");
            return 1;
        }

        if (args.length < 2){
            System.err.println("usage: dex <command> [args]. Try 'dex help'.");
            return 1;
        }


        String commandName = args[1];
        String[] leftArgs = Arrays.copyOfRange(args, 2, args.length);

        Command<?> command = this.registry.find(commandName);
        if (command == null){
            System.err.println("Unknown command '" + commandName + "'");
            return 1;
        }

        try {
            CommandResult commandResult = command.run(leftArgs, buildContext());
            return this.printResult(commandResult);
        }catch (Exception e){
            System.err.println(e.getMessage());
            return 1;
        }
    }

    private CommandContext buildContext(){
        Path workingDir = Path.of("").toAbsolutePath();
        Optional<Path> repoRoot = findRepoRoot(workingDir);
        Services services = new Services(workingDir, repoRoot);
        return new CommandContext(
                workingDir,
                repoRoot,
                this.registry,
                services
        );
    }

    private Optional<Path> findRepoRoot(Path start){
        Path current = start;
        while (current != null){
            if (Files.isDirectory(current.resolve(".dex"))){
                return Optional.of(current);
            }
            current = current.getParent();
        }
        return Optional.empty();
    }

    private int printResult(CommandResult commandResult){
        if (commandResult.isSuccess()){
            System.out.println(commandResult.getMessage());
            return 0;
        }else {
            System.err.println(commandResult.getMessage());
            return 1;
        }
    }



}
