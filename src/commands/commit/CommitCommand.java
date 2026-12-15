package commands.commit;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import exceptions.DexException;

public class CommitCommand implements Command<CommitArgs> {


    @Override
    public CommandResult execute(CommitArgs commitArgs, CommandContext ctx) {
        try {
            ctx.services().commitService().commit(commitArgs.message());
            return new BasicCommandResult("Commited Successfully with message: " + commitArgs.message(), true);
        }catch (DexException e){
            return new BasicCommandResult(e.getLocalizedMessage(), false);

        }
    }

    @Override
    public CommitArgs parse(String[] args) {
        String usage = "usage: dex commit -m \"message\"";
        if (args.length == 0){
            throw new IllegalArgumentException("Missing args. " + usage);
        }
        if (!"-m".equals(args[0]) && !"--message".equals(args[0])){
            throw new IllegalArgumentException("Unknown option '" + args[0] + "'. " + usage);
        }
        if (args.length < 2) {
            throw new IllegalArgumentException("-m needs a message. " + usage);
        }
        if (args.length > 2) {
            throw new IllegalArgumentException("Too many arguments. Put the message in quotes. " + usage);
        }
        return new CommitArgs(args[1]);
    }

    @Override
    public String commandName() {
        return "commit";
    }

    @Override
    public String commandDescription() {
        return "usage: dex commit -m/--message \"message\"";
    }
}
