package cli;

public interface Command <ARGS> {
    CommandResult execute(ARGS args, CommandContext ctx);
    ARGS parse(String[] args);
    default CommandResult run(String[] args, CommandContext ctx) {
        return this.execute(this.parse(args), ctx);
    }

    String commandName();
    String commandDescription();

}
