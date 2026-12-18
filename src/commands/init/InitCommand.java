package commands.init;

import cli.*;
import exceptions.DexException;

import java.nio.file.Path;

public class InitCommand implements Command<NoArgs> {
    @Override
    public CommandResult execute(NoArgs noArgs, CommandContext ctx) {
        try {
            Path dexPath = ctx.services().initService().init();
            return new BasicCommandResult(dexPath.toString(), true);
        }catch (DexException e) {
            return new BasicCommandResult(e.getMessage(), false);
        }
    }

    @Override
    public NoArgs parse(String[] args) {
        return new NoArgs();
    }

    @Override
    public String commandName() {
        return "dex init: ";
    }

    @Override
    public String commandDescription() {
        return "Initializes the needed files for .dex";
    }
}
