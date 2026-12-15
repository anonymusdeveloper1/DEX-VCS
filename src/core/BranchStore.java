package core;

import core.parser.DexParser;
import core.parser.Parser;
import exceptions.BranchExistsException;
import exceptions.DexException;
import utils.DexDirectories;
import utils.FileKeys;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class BranchStore {

    private final Path dex;
    private final Parser parser;

    public BranchStore(Path dex) {
        this.dex = dex;
        this.parser = new DexParser();
    }

    public boolean checkBranch(String name){
        Path branchesDir = this.dex.resolve(DexDirectories.BRANCHES_STORE);
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant check branch since the branches folder is not created yet, use: dex init");
        }
        return Files.exists(branchesDir.resolve(name));
    }

    public void updateBranch(Branch branch){
        Path branchesDir = this.dex.resolve(DexDirectories.BRANCHES_STORE);
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant get branch since the branches folder is not created yet, use: dex init");
        }

        if (!Files.exists(branchesDir.resolve(branch.name()))){
            throw new DexException("There is no such a branch: " + branch.name());
        }

        try {
            Path branchFile = branchesDir.resolve(branch.name());
            Map<String, String> branchMap = new HashMap<>();
            branchMap.put(FileKeys.BRANCH_NAME_KEY, branch.name());
            branchMap.put(FileKeys.BRANCH_COMMIT_HASH_KEY, branch.commitHash());
            branchMap.put(FileKeys.BRANCH_CREATED_AT_KEY, branch.createdAt());
            String branchData = parser.serialize(branchMap);
            Files.writeString(branchFile, branchData);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public Branch readBranch(String name){
        Path branchesDir = this.dex.resolve(DexDirectories.BRANCHES_STORE);
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant get branch since the branches folder is not created yet, use: dex init");
        }

        if (!Files.exists(branchesDir.resolve(name))){
            throw new DexException("There is no such a branch: " + name);
        }
        try {
            String branchData = Files.readString(branchesDir.resolve(name));
            Map<String, String> branchDeserializedData = parser.deserialize(branchData);
            return new Branch(
                    branchDeserializedData.get(FileKeys.BRANCH_NAME_KEY),
                    branchDeserializedData.get(FileKeys.BRANCH_COMMIT_HASH_KEY),
                    branchDeserializedData.get(FileKeys.BRANCH_CREATED_AT_KEY)
            );
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }

    }


    public Path createBranch(Branch branch) {
        Path branchFile = this.dex.resolve(DexDirectories.BRANCHES_STORE).resolve(branch.name());
        if (Files.exists(branchFile)){
            throw new BranchExistsException("Branch with name" + branch.name() + "already exists.");
        }
        try {
            branchFile = Files.createFile(branchFile);
            Map<String, String> branchMap = new HashMap<>();
            branchMap.put(FileKeys.BRANCH_NAME_KEY, branch.name());
            branchMap.put(FileKeys.BRANCH_COMMIT_HASH_KEY, branch.commitHash());
            branchMap.put(FileKeys.BRANCH_CREATED_AT_KEY, String.valueOf(System.currentTimeMillis()));
            String branchData = parser.serialize(branchMap);
            Files.writeString(branchFile, branchData);
            return branchFile;
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }

    }

    public void init() {
        Path branchStore = this.dex.resolve(DexDirectories.BRANCHES_STORE);
        if (Files.exists(branchStore)){
            throw new DexException("Branches directory already exists.");
        }
        try {
            Files.createDirectory(branchStore);
        }catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }
}
