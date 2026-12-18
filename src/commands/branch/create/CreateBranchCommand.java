package commands.branch.create;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import commands.branch.BranchArgs;
import exceptions.DexException;

import java.util.Optional;

public class CreateBranchCommand implements Command<BranchArgs> {
    @Override
    public CommandResult execute(BranchArgs branchArgs, CommandContext ctx) {
        String branchName = branchArgs.name().orElse("");
        if (branchName.isEmpty()){
            throw new DexException("No branch name provided!");
        }
        ctx.services().branchService().createBranch(branchArgs.name().get());
        return new BasicCommandResult("Successfully create a branch by name: " + branchName, true);
    }

    @Override
    public BranchArgs parse(String[] args) {
        if (args.length == 0){
            throw new IllegalArgumentException("Creating a branch expects a name, try dex help branch");
        }
        return new BranchArgs(Optional.of("-c"), Optional.of(args[0]));
    }

    @Override
    public String commandName() {
        return "dex branch -c <name>";
    }

    @Override
    public String commandDescription() {
        return "Creates a new branch with the provided name";
    }
}
