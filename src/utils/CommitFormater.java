package utils;

import core.Commit;

import java.util.stream.Collectors;

public class CommitFormater {

    public static String format(Commit commit, String commitHash){
        StringBuilder sb = new StringBuilder();
        sb.append("Commit: ").append(commitHash).append("\n");
        sb.append("Parent Commit: ").append(commit.parentHash()).append("\n");
        sb.append("Second Parent Commit: ").append(commit.secondParentHash()).append("\n\n");
        sb.append("Author: ").append(commit.author()).append("\n");
        sb.append("Message: ").append(commit.message()).append("\n");
        sb.append("Create at: ").append(DateFormater.fromMillis(commit.createdAt())).append("\n\n");
        sb.append("Files: ").append("\n");
        String files = commit.commitFiles().keySet().stream()
                .map(key -> key.replace(FileKeys.FILE_PREFIX, ""))
                .collect(Collectors.joining("\n"));
        sb.append(files);
        return sb.toString();
    }

}
