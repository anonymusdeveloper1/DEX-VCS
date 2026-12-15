package cli;

import core.services.Services;

import java.nio.file.Path;
import java.util.Optional;

public record CommandContext(
        Path workingDir,
        Optional<Path> repo,
        CommandRegistry registry,
        Services services
){}
