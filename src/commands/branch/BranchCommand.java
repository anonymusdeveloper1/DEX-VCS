package commands.branch;

import cli.BasicCommandResult;
import cli.Command;
import cli.CommandContext;
import cli.CommandResult;
import core.Branch;
import exceptions.DexException;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BranchCommand implements Command<BranchArgs> {

    private final BranchCommandGroup cmdGroup;

    public BranchCommand(){
        this.cmdGroup = new BranchCommandGroup();
    }

    //View
    //dex branch -l - List all branches
    //dex branch -c - list current branch
    //Create and Switch
    //dex branch -c <name> - Create a new branch
    //dex branch -sc <name> - Switch head to that branch and create it
    //dex branch -s <name> - Just switch head to that branch
    //Delete
    //dex branch -d <name> - Safely deletes a branch (prevents deletion if it has unmerged changes).
    //dex branch -D <name> - Force-deletes a branch, even if it has unmerged change

    @Override
    public CommandResult execute(BranchArgs branchArgs, CommandContext ctx) {
        if (branchArgs.arg().isEmpty()){
            throw new DexException("No command group arg provided");
        }
        String[] args = {branchArgs.name().orElse("")};
        return this.cmdGroup.findCommand(branchArgs.arg().get()).run(args, ctx);
    }

    @Override
    public BranchArgs parse(String[] args) {
        if (args.length == 0){
            throw new IllegalArgumentException("BranchCommand expects at least one argument");
        }
        if (args.length == 1){
            return new BranchArgs(Optional.of(args[0]), Optional.empty());
        }
        return new BranchArgs(Optional.of(args[0]), Optional.of(args[1]));
    }

    @Override
    public String commandName() {
        return "branch:\n";
    }

    @Override
    public String commandDescription() {
        return this.cmdGroup.getCmdGroup().values().stream()
                .map(cmd -> "   " + cmd.commandName() + ": " + cmd.commandDescription())
                .collect(Collectors.joining("\n"));
    }
}
