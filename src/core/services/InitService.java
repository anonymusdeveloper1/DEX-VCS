package core.services;

import core.BranchStore;
import core.HeadStore;
import core.ObjectStore;
import exceptions.DexException;
import exceptions.DexRepoAlreadyExistsException;
import utils.RepoName;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;

public class InitService {

    private final ObjectStore objectStore;
    private final HeadStore headStore;
    private final BranchStore branchStore;
    private final Path workingDir;

    public InitService(Path workingDir, ObjectStore objectStore, HeadStore headStore, BranchStore branchStore){
        this.objectStore = objectStore;
        this.headStore = headStore;
        this.branchStore = branchStore;
        this.workingDir = workingDir;
    }

    public Path init() throws DexException {
        Path dexDir = this.createDexDirectory();
        this.headStore.init();
        this.branchStore.init();
        this.objectStore.init();
        return dexDir;
    }

    private Path createDexDirectory() throws DexException {
        Path dexPath = this.workingDir.resolve(RepoName.DEX_REPO);
        if (Files.exists(dexPath)){
            throw new DexRepoAlreadyExistsException("The .dex repo files already exists.");
        }

        try {
            return Files.createDirectory(dexPath);
        }catch (FileAlreadyExistsException e){
            throw new DexRepoAlreadyExistsException("The .dex repo files already exits.");
        } catch (IOException io){
            throw new DexException("Could not create .dex directory");
        }

    }



}
