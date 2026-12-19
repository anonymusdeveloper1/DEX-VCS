package commands.branch.switch_cmd;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import commands.branch.BranchArgs;
import exceptions.DexException;

import java.util.Optional;

public class SwitchBranchCommand implements Command<BranchArgs> {
    @Override
    public CommandResult execute(BranchArgs branchArgs, CommandContext ctx) {
        String name = branchArgs.name().orElse("");
        if (name.isEmpty()){
            throw new DexException("Cant switch a branch without a name");
        }
        ctx.services().branchService().switchBranch(name);
        return new BasicCommandResult("Successfully switch to branch " + name, true);
    }

    @Override
    public BranchArgs parse(String[] args) {
        if (args.length == 0){
            throw new IllegalArgumentException("Switching to a branch expects a name, try dex help branch");
        }
        return new BranchArgs(Optional.of("-c"), Optional.of(args[0]));
    }

    @Override
    public String commandName() {
        return "dex branch -s <name>";
    }

    @Override
    public String commandDescription() {
        return "Switches to the new branch provided by the name";
    }
}
