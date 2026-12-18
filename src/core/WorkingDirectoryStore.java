package core;

import core.parser.Parser;
import exceptions.DexException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class WorkingDirectoryStore {


    private final ObjectStore objectStore;
    private final Path repoRoot;


    public WorkingDirectoryStore(
            ObjectStore objectStore,
            Path repoRoot
    ){
        this.objectStore = objectStore;
        this.repoRoot = repoRoot;
    }


    public void update(
            Map<String, String> currentFiles,
            Map<String, String> targetFiles
    ){


        Set<String> filePaths = new HashSet<>();
        filePaths.addAll(currentFiles.keySet());
        filePaths.addAll(targetFiles.keySet());

        filePaths.forEach(path -> {
            String currentFileHash = currentFiles.get(path);
            String targetFileHash = targetFiles.get(path);

            try {
                if (targetFileHash == null){
                    //delete file
                    Files.deleteIfExists(this.repoRoot.resolve(path));
                }else if (currentFileHash == null) {
                    //load the file from objects
                    byte[] loadedFile = this.objectStore.load(targetFileHash);
                    Path filePath = this.repoRoot.resolve(path);
                    Files.createDirectories(filePath.getParent());
                    Files.write(filePath, loadedFile);
                }
            }catch (IOException e) {
                throw new DexException(e.getMessage());
            }

        });


    }



}
