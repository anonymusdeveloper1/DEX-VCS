package core;

import core.parser.Parser;
import exceptions.DexException;
import utils.RepoName;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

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
                    Path filePath = this.repoRoot.resolve(path);
                    Files.deleteIfExists(filePath);
                    Path parent = filePath.getParent();
                    while (parent != null && !parent.equals(repoRoot)){
                        if (isDirEmpty(parent)){
                            Files.delete(parent);
                        }else {
                            break;
                        }
                        parent = parent.getParent();
                    }
                }else if (currentFileHash == null) {
                    //load the file from objects
                    byte[] loadedFile = this.objectStore.load(targetFileHash);
                    Path filePath = this.repoRoot.resolve(path);
                    Files.createDirectories(filePath.getParent());
                    Files.write(filePath, loadedFile);
                }else if (!currentFileHash.equals(targetFileHash)){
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

    public Map<String, String> snapshot() {
        try {
            return Files.walk(this.repoRoot)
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
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    private byte[] readBytes(Path path){
        try {
            return Files.readAllBytes(path);
        } catch (IOException e) {
            throw new DexException(e.getMessage());
        }
    }

    public boolean hasUncommittedChanges(Map<String, String> latestCommitFiles){
        return !this.snapshot().equals(latestCommitFiles);
    }

    private boolean isDirEmpty(Path dir) throws IOException {
        return Files.list(dir).findAny().isEmpty();
    }


}
