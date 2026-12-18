package core;

import core.mapper.CommitMapper;
import core.mapper.Mapper;
import core.parser.DexParser;
import core.parser.Parser;
import exceptions.DexException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class CommitRepository {


    private final ObjectStore objectStore;
    private final Mapper<Commit, Map<String, String>> commitMapper;
    private final Parser parser;

    public CommitRepository(ObjectStore objectStore){
        this.objectStore = objectStore;
        this.commitMapper = new CommitMapper();
        this.parser = new DexParser();
    }

    public String createCommit(Commit newCommit){
        if (!Files.exists(this.objectStore.getObjectStorePath())){
            throw new DexException("The object store does not exist try, dex init");
        }
        Map<String, String> fromCommit = this.commitMapper.fromMap(newCommit);
        String parsedCommit = this.parser.serialize(fromCommit);
        String commitHash = this.objectStore.hash(parsedCommit.getBytes(StandardCharsets.UTF_8));
        this.objectStore.save(commitHash, parsedCommit);
        return commitHash;
    }

    public List<Commit> traverseCommits(String startingHash){
        Commit curCommit = readCommit(startingHash);
        List<Commit> commits = new ArrayList<>();
        while (!curCommit.parentHash().isEmpty()){
            commits.add(curCommit);
            curCommit = readCommit(curCommit.parentHash());
        }
        return commits;
    }

    public Commit readCommit(String commitHash){
        if (!Files.exists(this.objectStore.getObjectStorePath())){
            throw new DexException("The object store does not exist try, dex init");
        }
        if (!Files.exists(this.objectStore.getObjectStorePath().resolve(commitHash))){
            throw new DexException("The commit does not exist under that hash: " + commitHash);
        }
        byte[] commitRawBytes = this.objectStore.load(commitHash);
        String commitRawData = new String(commitRawBytes, StandardCharsets.UTF_8);
        Map<String, String> commitMap = this.parser.deserialize(commitRawData);
        return this.commitMapper.toMap(commitMap);
    }



}
