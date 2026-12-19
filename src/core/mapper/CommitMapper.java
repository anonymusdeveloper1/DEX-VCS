package core.mapper;

import core.Commit;
import utils.FileKeys;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class CommitMapper implements Mapper<Commit, Map<String, String>>{

    @Override
    public Commit from(Map<String, String> rawData) {
        String parentHash = rawData.get(FileKeys.COMMIT_PARENT_HASH);
        String secondParentHash = rawData.get(FileKeys.COMMIT_SECOND_PARENT_HASH);
        String createdAt = rawData.get(FileKeys.COMMIT_CREATED_AT);
        String author = rawData.get(FileKeys.COMMIT_AUTHOR);
        String message = rawData.get(FileKeys.COMMIT_MESSAGE);

        Map<String, String> fileToHash = rawData.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(FileKeys.FILE_PREFIX))
                .collect(Collectors.toMap(
                        entry -> entry.getKey().substring(FileKeys.FILE_PREFIX.length()),
                        Map.Entry::getValue,
                        (first, second) -> second,
                        TreeMap::new
                ));

        return new Commit(
                parentHash,
                secondParentHash,
                createdAt,
                author,
                message,
                fileToHash
        );
    }

    @Override
    public Map<String, String> to(Commit data) {
        Map<String, String> commitMap = new HashMap<>();
        commitMap.put(FileKeys.COMMIT_PARENT_HASH, data.parentHash());
        commitMap.put(FileKeys.COMMIT_SECOND_PARENT_HASH, data.secondParentHash());
        commitMap.put(FileKeys.COMMIT_CREATED_AT, data.createdAt());
        commitMap.put(FileKeys.COMMIT_AUTHOR, data.author());
        commitMap.put(FileKeys.COMMIT_MESSAGE, data.message());
        data.commitFiles().forEach((path, hash) -> {
            commitMap.put(FileKeys.FILE_PREFIX + path, hash);
        });
        return commitMap;
    }
}
