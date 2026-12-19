package core.services;

import core.*;
import utils.FileKeys;

import java.util.List;
import java.util.Map;

public class HistoryService {


    private final CommitRepository commitRepository;
    private final HeadStore headStore;
    private final BranchStore branchStore;

    public HistoryService(
            CommitRepository commitRepository,
            HeadStore headStore,
            BranchStore branchStore
    ){
        this.commitRepository = commitRepository;
        this.headStore = headStore;
        this.branchStore = branchStore;
    }


    public Map<String, Commit> log(){
        String hash = this.branchStore.readBranch(this.headStore.readHead().get(FileKeys.HEAD_BRANCH_KEY)).commitHash();
        return this.commitRepository.traverseCommits(hash);
    }


    public Commit show(String hash){
        return this.commitRepository.readCommit(hash);
    }


}
