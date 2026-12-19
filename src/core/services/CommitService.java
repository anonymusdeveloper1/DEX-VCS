package core.services;

import core.BranchStore;
import core.HeadStore;
import core.ObjectStore;
import core.Branch;
import core.parser.DexParser;
import core.parser.Parser;
import exceptions.DexException;
import utils.FileKeys;
import utils.RepoName;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class CommitService {

    public final ObjectStore objectStore;
    public final BranchStore branchStore;
    public final HeadStore headStore;
    public final Path repoRoot;
    public final Parser parser;

    public CommitService(
            ObjectStore objectStore,
            BranchStore branchStore,
            HeadStore headStore,
            Path repoRoot
    ){
        this.objectStore = objectStore;
        this.branchStore = branchStore;
        this.headStore = headStore;
        this.repoRoot = repoRoot;
        this.parser = new DexParser();
    }

    private byte[] readBytes(Path path){
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public void commit(String message){

        String headBranch = this.headStore.readHead().get(FileKeys.HEAD_BRANCH_KEY);


        try {
            Map<String, String> pathToHash = Files.walk(this.repoRoot)
                    .filter(Files::isRegularFile)
                    .filter(path -> !repoRoot.relativize(path).startsWith(RepoName.DEX_REPO))
                    .map(path -> Map.entry(
                                this.repoRoot.relativize(path).toString().replace("\\", "/"),
                                this.objectStore.hash(readBytes(path))
                            )
                    )
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (first, second) -> second,
                            TreeMap::new
                    ));

            if (!branchStore.checkBranch(headBranch)){

                Map<String, String> commitMap = new LinkedHashMap<>();

                pathToHash.forEach((key, value) -> this.objectStore.copy(this.repoRoot.resolve(key), value));

                commitMap.put(FileKeys.COMMIT_PARENT_HASH, "");
                commitMap.put(FileKeys.COMMIT_SECOND_PARENT_HASH, "null");
                commitMap.put(FileKeys.COMMIT_CREATED_AT, String.valueOf(System.currentTimeMillis()));
                commitMap.put(FileKeys.COMMIT_AUTHOR, "LOCAL");
                commitMap.put(FileKeys.COMMIT_MESSAGE, message);
                pathToHash.forEach((path, hash) -> commitMap.put(FileKeys.FILE_PREFIX + path, hash));
                String commitSerialized = parser.serialize(commitMap);

                String commitHash = objectStore.hash(commitSerialized.getBytes(StandardCharsets.UTF_8));
                this.objectStore.save(commitHash, commitSerialized);
                Branch branch = new Branch(headBranch, commitHash, String.valueOf(System.currentTimeMillis()));
                branchStore.createBranch(branch);
                return;
            }

            Branch branchData = this.branchStore.readBranch(headBranch);
            String commitHash = branchData.commitHash();
            String byteString = new String(this.objectStore.load(commitHash), StandardCharsets.UTF_8);
            Map<String, String> commitData = this.parser.deserialize(byteString);

            Map<String, String> files = commitData.entrySet().stream()
                    .filter(entry-> entry.getKey().startsWith(FileKeys.FILE_PREFIX))
                    .map(entry -> Map.entry(entry.getKey().substring(FileKeys.FILE_PREFIX.length()), entry.getValue()))
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            Map.Entry::getValue,
                            (first, second) -> second,
                            TreeMap::new
                    ));

            if (pathToHash.equals(files)){
                throw new DexException("Nothing to commit.");
            }

            Map<String, String> newCommitMap = new LinkedHashMap<>();

            pathToHash.forEach((key, value) -> this.objectStore.copy(this.repoRoot.resolve(key), value));

            newCommitMap.put(FileKeys.COMMIT_PARENT_HASH, branchData.commitHash());
            newCommitMap.put(FileKeys.COMMIT_SECOND_PARENT_HASH, "null");
            newCommitMap.put(FileKeys.COMMIT_CREATED_AT, String.valueOf(System.currentTimeMillis()));
            newCommitMap.put(FileKeys.COMMIT_AUTHOR, "LOCAL");
            newCommitMap.put(FileKeys.COMMIT_MESSAGE, message);
            pathToHash.forEach((path, hash) -> newCommitMap.put(FileKeys.FILE_PREFIX + path, hash));
            String newCommitSerialized = parser.serialize(newCommitMap);
            String newCommitHash = this.objectStore.hash(newCommitSerialized.getBytes(StandardCharsets.UTF_8));
            this.objectStore.save(newCommitHash, newCommitSerialized);


            this.branchStore.updateBranch(new Branch(branchData.name(), newCommitHash, branchData.createdAt()));



        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }


    }

}
