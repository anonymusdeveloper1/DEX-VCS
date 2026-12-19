package core;

import core.mapper.CommitMapper;
import core.mapper.Mapper;
import core.parser.DexParser;
import core.parser.Parser;
import exceptions.DexException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;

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
        Map<String, String> fromCommit = this.commitMapper.to(newCommit);
        String parsedCommit = this.parser.serialize(fromCommit);
        String commitHash = this.objectStore.hash(parsedCommit.getBytes(StandardCharsets.UTF_8));
        this.objectStore.save(commitHash, parsedCommit);
        return commitHash;
    }

    public Map<String, Commit> traverseCommits(String hash){

        Map<String, Commit> commitMap = new LinkedHashMap<>();
        Deque<String> waitingHashes = new ArrayDeque<>();
        waitingHashes.push(hash);


        while (!waitingHashes.isEmpty()){
            String commitHash = waitingHashes.pop();
            if (commitMap.containsKey(commitHash)){
                continue;
            }
            Commit curCommit = readCommit(commitHash);
            commitMap.put(commitHash, curCommit);
            if (curCommit.hasParent()){
                waitingHashes.push(curCommit.parentHash());
            }
            if (curCommit.hasSecondParentHash()){
                waitingHashes.push(curCommit.secondParentHash());
            }
        }

        return commitMap;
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
        return this.commitMapper.from(commitMap);
    }



}
