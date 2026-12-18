package core;

import java.util.Map;

public record Commit(
        String parentHash,
        String createdAt,
        String author,
        String message,
        Map<String, String> commitFiles
) {
}
