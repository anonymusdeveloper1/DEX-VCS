package commands.help;

import java.util.Optional;

public record HelpArgs (
        Optional<String> command
){}
