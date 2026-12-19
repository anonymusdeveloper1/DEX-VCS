package core;

import java.util.Map;

public record Commit(
        String parentHash,
        String secondParentHash,
        String createdAt,
        String author,
        String message,
        Map<String, String> commitFiles
) {

    private boolean hasHash(String hash) {
        return hash != null
                && !hash.isBlank()
                && !hash.equals("null");
    }

    public boolean hasSecondParentHash() {
        return hasHash(secondParentHash);
    }

    public boolean hasParent(){
        return hasHash(parentHash);
    }

}
