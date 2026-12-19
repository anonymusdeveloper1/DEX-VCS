package core.services;

import core.*;
import utils.RepoName;

import java.nio.file.Path;
import java.util.Optional;

public class Services {

    private final Path workingDir;
    private final Optional<Path> repoRoot;

    private ObjectStore objectStore;
    private HeadStore headStore;
    private BranchStore branchStore;
    private WorkingDirectoryStore workingDirectoryStore;
    private InitService initService;
    private CommitService commitService;
    private BranchService branchService;
    private MergeService mergeService;
    private HistoryService historyService;

    private CommitRepository commitRepository;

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


    public HistoryService historyService(){
        if (historyService == null){
            historyService = new HistoryService(
                    this.commitRepository(),
                    this.headStore(),
                    this.branchStore()
            );
        }
        return historyService;
    }

    public MergeService mergeService(){
        if (mergeService == null){
            mergeService = new MergeService(
                    this.headStore(),
                    this.branchStore(),
                    this.commitRepository(),
                    this.workingDirectoryStore()
            );
        }
        return mergeService;
    }

    public CommitService commitService(){
        if (commitService == null){
            commitService = new CommitService(
                    this.objectStore(),
                    this.branchStore(),
                    this.headStore(),
                    this.repoRoot.get()
            );
        }
        return commitService;
    }

    public BranchService branchService(){
        if (this.branchService == null){
            this.branchService = new BranchService(
                    this.branchStore(),
                    this.headStore(),
                    this.objectStore(),
                    this.workingDirectoryStore(),
                    this.commitRepository()
            );
        }
        return this.branchService;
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

    private CommitRepository commitRepository(){
        if (commitRepository == null){
            this.commitRepository = new CommitRepository(this.objectStore());
        }
        return this.commitRepository;
    }

    private WorkingDirectoryStore workingDirectoryStore(){
        if (workingDirectoryStore == null){
            this.workingDirectoryStore = new WorkingDirectoryStore(this.objectStore(), this.repoRoot.get());
        }
        return this.workingDirectoryStore;
    }



    private Path dexDir(){
        return this.repoRoot
                .orElseThrow(() -> new IllegalStateException("Not a dex repository. Run dex init"))
                .resolve(RepoName.DEX_REPO);
    }





}
