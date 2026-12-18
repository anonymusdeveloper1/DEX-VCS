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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BranchStore {

    private final Path dex;
    private final Parser parser;
    private final Path branchesDir;


    public BranchStore(Path dex) {
        this.dex = dex;
        this.parser = new DexParser();
        this.branchesDir = this.dex.resolve(DexDirectories.BRANCHES_STORE);
    }

    public void deleteBranch(String name){
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant check branch since the branches folder is not created yet, use: dex init");
        }
        if (!Files.exists(this.branchesDir.resolve(name))){
            throw new DexException("Branch does not exist!");
        }
        try {
            Files.delete(this.branchesDir.resolve(name));
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public boolean checkBranch(String name) {
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant check branch since the branches folder is not created yet, use: dex init");
        }
        return Files.exists(branchesDir.resolve(name));
    }

    public List<Branch> readBranches(){
        try {
            return Files.walk(this.branchesDir).parallel()
                    .filter(Files::isRegularFile)
                    .map(this::readFileSafely)
                    .map(this.parser::deserialize)
                    .map(mappedData -> {
                        return new Branch(
                                mappedData.get(FileKeys.BRANCH_NAME_KEY),
                                mappedData.get(FileKeys.BRANCH_COMMIT_HASH_KEY),
                                mappedData.get(FileKeys.BRANCH_CREATED_AT_KEY)
                        );
                    })
                    .collect(Collectors.toList());
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    private String readFileSafely(Path path) {
        try {
            return Files.readString(path);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public void updateBranch(Branch branch){
        if (!Files.exists(branchesDir)){
            throw new DexException("Cant get branch since the branches folder is not created yet, use: dex init");
        }

        if (!Files.exists(branchesDir.resolve(branch.name()))){
            throw new DexException("There is no such a branch: " + branch.name());
        }

        try {
            Path branchFile = branchesDir.resolve(branch.name());
            Map<String, String> branchMap = new LinkedHashMap<>();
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
        Path branchFile = this.branchesDir.resolve(branch.name());
        if (Files.exists(branchFile)){
            throw new BranchExistsException("Branch with name " + branch.name() + " already exists.");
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
        Path branchStore = this.branchesDir;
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
