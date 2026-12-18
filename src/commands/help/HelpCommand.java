package commands.help;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;

import java.util.Optional;

public class HelpCommand implements Command<HelpArgs> {
    @Override
    public CommandResult execute(HelpArgs args, CommandContext ctx) {
        StringBuilder builder = new StringBuilder();
        if (args.command().isEmpty()){
            ctx.registry()
                    .getRegistry()
                    .values()
                    .forEach(cmd -> {
                        builder.append(cmd.commandName())
                                .append(" ")
                                .append(cmd.commandDescription())
                                .append("\n");
                    });
        }else {
            Command<?> command = ctx.registry().getRegistry().get(args.command().get());
            if (command == null){
                return new BasicCommandResult("Unknown command. Try dex help", false);
            }
            builder.append(command.commandName())
                    .append(" ")
                    .append(command.commandDescription())
                    .append("\n");
        }

        return new BasicCommandResult(builder.toString(), true);

    }

    @Override
    public HelpArgs parse(String[] args) {
        if (args.length == 0){
            return new HelpArgs(Optional.empty());
        }
        return new HelpArgs(Optional.of(args[0]));
    }

    @Override
    public String commandName() {
        return "dex help: ";
    }

    @Override
    public String commandDescription() {
        return "Lists all commands in dex, also dex help <command_name>";
    }
}
