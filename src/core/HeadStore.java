package core;

import core.parser.DexParser;
import core.parser.Parser;
import exceptions.DexException;
import exceptions.DexRepoAlreadyExistsException;
import utils.DexDirectories;
import utils.FileKeys;
import utils.RepoName;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class HeadStore {

    private final Path dex;
    private final Parser parser;

    public HeadStore(Path dex) {
        this.dex = dex;
        this.parser = new DexParser();
    }

    public Map<String, String> readHead(){
        Path headFile = this.dex.resolve(DexDirectories.HEAD_STORE);
        if (!Files.exists(headFile)){
            throw new DexException("Head file doesnt exists yet, use dex init");
        }
        try {
            String headData = Files.readString(headFile);
            return parser.deserialize(headData);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public void updateHead(Map<String, String> headMap){
        Path headFile = this.dex.resolve(DexDirectories.HEAD_STORE);
        if (!Files.exists(headFile)){
            throw new DexException("Head file doesnt exists yet, use dex init");
        }

        try {
            String headData = this.parser.serialize(headMap);
            Files.writeString(headFile, headData);
        }catch (IOException e){
            throw new DexException(e.getMessage());
        }

    }

    private void createHead() throws DexException {
        Path headFile = this.dex.resolve(DexDirectories.HEAD_STORE);
        if (Files.exists(headFile)){
            throw new DexException("Head file already exists");
        }
        try {
            headFile = Files.createFile(headFile);
            Map<String, String> values = new HashMap<>();
            values.put(FileKeys.HEAD_BRANCH_KEY, RepoName.DEFAULT_BRANCH_NAME);
            Files.writeString(headFile, parser.serialize(values));
        }catch (FileAlreadyExistsException e){
            throw new DexException("The head files already exists.");
        } catch (IOException io){
            throw new DexException("Could not create head file");
        }
    }

    public void init() throws DexException {
        this.createHead();
    }
}
