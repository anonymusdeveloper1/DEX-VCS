package cli;

public abstract class CommandResult {

    private final String message;
    private final boolean isSuccess;

    public CommandResult(String message, boolean isSuccess){
        this.message = message;
        this.isSuccess = isSuccess;
    }

    public boolean isSuccess() {
        return isSuccess;
    }

    public String getMessage() {
        return message;
    }
}
