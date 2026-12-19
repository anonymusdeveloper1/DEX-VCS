package cli;

import commands.branch.BranchCommand;
import commands.commit.CommitCommand;
import commands.help.HelpCommand;
import commands.init.InitCommand;
import commands.log.LogCommand;
import commands.merge.MergeCommand;
import commands.show.ShowCommand;

import java.util.HashMap;

public class CommandRegistry {

    private final HashMap<String, Command<?>> registry;

    private CommandRegistry(){
        this.registry = new HashMap<>();
        this.registry.put("commit", new CommitCommand());
        this.registry.put("help", new HelpCommand());
        this.registry.put("init", new InitCommand());
        this.registry.put("branch", new BranchCommand());
        this.registry.put("merge", new MergeCommand());
        this.registry.put("show", new ShowCommand());
        this.registry.put("log", new LogCommand());
    }

    private static class Holder {
        static final CommandRegistry INSTANCE = new CommandRegistry();
    }

    public static CommandRegistry getInstance() {
        return Holder.INSTANCE;
    }


    public HashMap<String, Command<?>> getRegistry() {
        return registry;
    }

    public Command<?> find(String cmdName){
        return this.registry.get(cmdName);
    }

}
