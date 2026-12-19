package commands.merge;


public record MergeArgs(
        String branch,
        MergeConflictResolver resolver
) {
}

