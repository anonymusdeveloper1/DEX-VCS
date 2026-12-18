package commands.branch.view;

import cli.*;
import core.Branch;

public class CurrentBranchCommand implements Command<NoArgs> {
    @Override
    public CommandResult execute(NoArgs branchArgs, CommandContext ctx) {
        Branch curBranch = ctx.services().branchService().currentBranch();
        return new BasicCommandResult(
                curBranch.name() + "\n" + curBranch.commitHash() + "\n" + curBranch.createdAt(),
                true
        );
    }

    @Override
    public NoArgs parse(String[] args) {
        return new NoArgs();
    }

    @Override
    public String commandName() {
        return "dex branch -lc";
    }

    @Override
    public String commandDescription() {
        return "Listing the current branch.";
    }
}
