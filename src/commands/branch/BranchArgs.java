package commands.branch;

import java.util.Optional;

public record BranchArgs(Optional<String> arg, Optional<String> name) {
}
