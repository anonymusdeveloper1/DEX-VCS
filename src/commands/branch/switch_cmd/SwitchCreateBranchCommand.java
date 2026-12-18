package commands.branch.switch_cmd;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import commands.branch.BranchArgs;
import exceptions.DexException;

import java.util.Optional;

public class SwitchCreateBranchCommand implements Command<BranchArgs> {
    @Override
    public CommandResult execute(BranchArgs branchArgs, CommandContext ctx) {
        String branchName = branchArgs.name().orElse("");
        if (branchName.isEmpty()){
            throw new DexException("Please provide the name of the new branch");
        }
        ctx.services().branchService().switchCreateBranch(branchName);
        return new BasicCommandResult("Successfully switched and created the new branch with name: " + branchName, true);
    }

    @Override
    public BranchArgs parse(String[] args) {
        if (args.length == 0){
            throw new DexException("SwitchCreateBranch can't have 0 args!");
        }
        return new BranchArgs(Optional.of("-sc"), Optional.of(args[0]));
    }

    @Override
    public String commandName() {
        return "dex branch -sc <name>";
    }

    @Override
    public String commandDescription() {
        return "Switches and create a new branch from the provided name";
    }
}
