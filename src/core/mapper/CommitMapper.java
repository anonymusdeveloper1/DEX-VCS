package core.mapper;

import core.Commit;
import utils.FileKeys;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class CommitMapper implements Mapper<Commit, Map<String, String>>{

    @Override
    public Commit toMap(Map<String, String> rawData) {
        String parentHash = rawData.get(FileKeys.COMMIT_PARENT_HASH);
        String createdAt = rawData.get(FileKeys.COMMIT_CREATED_AT);
        String author = rawData.get(FileKeys.COMMIT_AUTHOR);
        String message = rawData.get(FileKeys.COMMIT_MESSAGE);

        Map<String, String> fileToHash = rawData.entrySet().stream()
                .skip(4)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (first, second) -> second,
                        TreeMap::new
                ));

        return new Commit(
                parentHash,
                createdAt,
                author,
                message,
                fileToHash
        );
    }

    @Override
    public Map<String, String> fromMap(Commit data) {
        Map<String, String> commitMap = new HashMap<>();
        commitMap.put(FileKeys.COMMIT_PARENT_HASH, data.parentHash());
        commitMap.put(FileKeys.COMMIT_CREATED_AT, data.createdAt());
        commitMap.put(FileKeys.COMMIT_AUTHOR, data.author());
        commitMap.put(FileKeys.COMMIT_MESSAGE, data.message());
        commitMap.putAll(data.commitFiles());
        return commitMap;
    }
}
