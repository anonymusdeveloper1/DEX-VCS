package commands.branch.delete;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import commands.branch.BranchArgs;
import exceptions.DexException;

import java.util.Optional;

public class ForceDeleteBranchCommand implements Command<BranchArgs> {
    @Override
    public CommandResult execute(BranchArgs branchArgs, CommandContext ctx) {
        String name = branchArgs.name().orElse("");
        if (name.isEmpty()){
            throw new DexException("Cant switch a branch without a name");
        }
        ctx.services().branchService().forceDeleteBranch(name);
        return new BasicCommandResult("Force delete the branch " + name, true);
    }

    @Override
    public BranchArgs parse(String[] args) {
        if (args.length == 0){
            throw new DexException("ForceDeleteBranch can't have 0 args!");
        }
        return new BranchArgs(Optional.of("-D"), Optional.of(args[0]));
    }

    @Override
    public String commandName() {
        return "dex branch -D <name>";
    }

    @Override
    public String commandDescription() {
        return "Force delete the provided branch";
    }
}
