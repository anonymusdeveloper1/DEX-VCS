package commands.log;

import cli.*;
import core.Commit;
import utils.CommitFormater;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class LogCommand implements Command<NoArgs> {
    @Override
    public CommandResult execute(NoArgs noArgs, CommandContext ctx) {
        Map<String, Commit> commits = ctx.services().historyService().log();
        String commitsAsString = commits.entrySet().stream()
                .map(entry -> CommitFormater.format(entry.getValue(), entry.getKey()))
                .collect(Collectors.joining("\n\n\n"));
        return new BasicCommandResult(commitsAsString, true);
    }

    @Override
    public NoArgs parse(String[] args) {
        return new NoArgs();
    }

    @Override
    public String commandName() {
        return "dex log: ";
    }

    @Override
    public String commandDescription() {
        return "List all commits inside the current branch";
    }
}
