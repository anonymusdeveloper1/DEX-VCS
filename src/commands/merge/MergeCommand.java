package commands.merge;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import exceptions.DexException;

import java.util.Locale;

//dex merge <branch>
public class MergeCommand implements Command<MergeArgs> {

    @Override
    public CommandResult execute(MergeArgs mergeArgs, CommandContext ctx) {
        ctx.services().mergeService().merge(mergeArgs);
        return new BasicCommandResult(
                "Successfully merged the branch " + mergeArgs.branch() + " with the current/head branch",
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
        if (args.length > 1 && !args[1].isEmpty()){
            return new MergeArgs(args[0], commands.merge.MergeConflictResolver.valueOf(args[1].substring(2).toUpperCase(Locale.ROOT)));
        }
        return new MergeArgs(args[0], null);
    }

    @Override
    public String commandName() {
        return "dex merge <branch>: ";
    }

    @Override
    public String commandDescription() {
        return "Merges the provided branch to the current/head branch \n or use dex merge <branch> --keep or take to resolve merge conflicts";
    }
}
