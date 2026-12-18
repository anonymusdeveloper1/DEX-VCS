package commands.branch.view;

import cli.*;
import core.Branch;

import java.util.List;
import java.util.stream.Collectors;

public class ListBranchesCommand implements Command<NoArgs> {
    @Override
    public CommandResult execute(NoArgs branchArgs, CommandContext ctx) {
        List<Branch> branches = ctx.services().branchService().listBranches();
        String formatedBranches = branches.stream()
                .map(branch -> branch.name() + "\n" + branch.commitHash() + "\n" + branch.createdAt())
                .collect(Collectors.joining("\n\n"));
        return new BasicCommandResult(formatedBranches, true);
    }

    @Override
    public NoArgs parse(String[] args) {
        return new NoArgs();
    }

    @Override
    public String commandName() {
        return "dex branch -l";
    }

    @Override
    public String commandDescription() {
        return "Listing all available branches";
    }
}
