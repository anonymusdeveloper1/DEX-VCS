package core.services;

import core.BranchStore;
import core.HeadStore;
import core.ObjectStore;
import utils.RepoName;

import java.nio.file.Path;
import java.util.Optional;

public class Services {

    private final Path workingDir;
    private final Optional<Path> repoRoot;

    private ObjectStore objectStore;
    private HeadStore headStore;
    private BranchStore branchStore;
    private InitService initService;
    private CommitService commitService;

    public Services(Path workingDir, Optional<Path> repoRoot){
        this.workingDir = workingDir;
        this.repoRoot = repoRoot;
    }

    public InitService initService(){
        if (initService == null){
            initService = new InitService(
                    workingDir,
                    new ObjectStore(workingDir.resolve(RepoName.DEX_REPO)),
                    new HeadStore(workingDir.resolve(RepoName.DEX_REPO)),
                    new BranchStore(workingDir.resolve(RepoName.DEX_REPO))
            );
        }
        return initService;
    }

    public CommitService commitService(){
        if (commitService == null){
            commitService = new CommitService(this.objectStore(), this.branchStore(), this.headStore(), this.repoRoot.get());
        }
        return commitService;
    }

    private ObjectStore objectStore(){
        if (this.objectStore == null){
            this.objectStore = new ObjectStore(dexDir());
        }
        return objectStore;
    }

    private HeadStore headStore(){
        if (this.headStore == null){
            this.headStore = new HeadStore(dexDir());
        }
        return headStore;
    }

    private BranchStore branchStore(){
        if (this.branchStore == null){
            this.branchStore = new BranchStore(dexDir());
        }
        return branchStore;
    }


    private Path dexDir(){
        return this.repoRoot
                .orElseThrow(() -> new IllegalStateException("Not a dex repository. Run dex init"))
                .resolve(RepoName.DEX_REPO);
    }





}
