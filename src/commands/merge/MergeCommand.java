package commands.merge;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import exceptions.DexException;

//dex merge <branch>
public class MergeCommand implements Command<MergeArgs> {

    @Override
    public CommandResult execute(MergeArgs mergeArgs, CommandContext ctx) {
        String branch = mergeArgs.branch();
        ctx.services().mergeService().merge(branch);
        return new BasicCommandResult(
                "Successfully merged the branch " + branch + " with the current/head branch",
                true
        );
    }

    @Override
    public MergeArgs parse(String[] args) {
        if (args.length == 0){
            throw new DexException("Please provide the branch name");
        }
        if (args[0].isEmpty()){
            throw new DexException("Please provide the branch name");
        }
        return new MergeArgs(args[0]);
    }

    @Override
    public String commandName() {
        return "dex merge <branch>: ";
    }

    @Override
    public String commandDescription() {
        return "Merges the provided branch to the current/head branch";
    }
}
