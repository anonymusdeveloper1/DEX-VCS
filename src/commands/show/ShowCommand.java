package commands.show;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import core.Commit;
import exceptions.DexException;
import utils.CommitFormater;
import utils.DateFormater;
import utils.FileKeys;

import java.util.stream.Collectors;

public class ShowCommand implements Command<ShowArgs> {
    @Override
    public CommandResult execute(ShowArgs showArgs, CommandContext ctx) {
        Commit commit = ctx.services().historyService().show(showArgs.commitHash());
        return new BasicCommandResult(CommitFormater.format(commit, showArgs.commitHash()), true);
    }

    @Override
    public ShowArgs parse(String[] args) {
        if (args.length == 0){
            throw new DexException("Please provide the hash of the commit");
        }
        return new ShowArgs(args[0]);
    }

    @Override
    public String commandName() {
        return "dex show <hash>";
    }

    @Override
    public String commandDescription() {
        return "Shows the data of the provided commit";
    }
}
