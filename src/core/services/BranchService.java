package core.services;

import core.*;
import exceptions.DexException;
import kotlin.io.FilesKt;
import utils.FileKeys;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BranchService {


    public final BranchStore branchStore;
    public final HeadStore headStore;
    public final ObjectStore objectStore;
    public final WorkingDirectoryStore workingDirectoryStore;
    public final CommitRepository commitRepository;

    public BranchService(
            BranchStore branchStore,
            HeadStore headStore,
            ObjectStore objectStore,
            WorkingDirectoryStore workingDirectoryStore,
            CommitRepository commitRepository
    ){
        this.branchStore = branchStore;
        this.headStore = headStore;
        this.objectStore = objectStore;
        this.workingDirectoryStore = workingDirectoryStore;
        this.commitRepository = commitRepository;
    }

    public Branch currentBranch(){
        Map<String, String> headBranchMap = this.headStore.readHead();
        String headBranch = headBranchMap.get(FileKeys.HEAD_BRANCH_KEY);

        return this.branchStore.readBranch(headBranch);
    }

    public List<Branch> listBranches() {
        Map<String, String> headBranchMap = this.headStore.readHead();
        String headBranch = headBranchMap.get(FileKeys.HEAD_BRANCH_KEY);

        List<Branch> branches = this.branchStore.readBranches().stream()
                .map(branch -> branch.name().equals(headBranch)
                            ? new Branch(branch.name() + "*", branch.commitHash(), branch.createdAt())
                            : branch
                ).collect(Collectors.toList());

        return branches;
    }

    public void forceDeleteBranch(String name){

        Map<String, String> headBranchMap = this.headStore.readHead();
        String headBranchName = headBranchMap.get(FileKeys.HEAD_BRANCH_KEY);
        this.branchStore.deleteBranch(name);

        if (headBranchName.equals(name)){
            Branch branch = this.branchStore.readBranches().get(0);
            headBranchMap.put(FileKeys.HEAD_BRANCH_KEY, branch.name());
            this.headStore.updateHead(headBranchMap);
        }
    }

    public void switchCreateBranch(String name){

        if (this.branchStore.checkBranch(name)){
            throw new DexException("Branch with that name already exists, use: dex branch -s " + name);
        }

        this.createBranch(name);
        this.switchBranch(name);
    }

    public void switchBranch(String target){
        Map<String, String> headBranchMap = this.headStore.readHead();
        Branch headBranch = this.branchStore.readBranch(headBranchMap.get(FileKeys.HEAD_BRANCH_KEY));
        Branch targetBranch = this.branchStore.readBranch(target);
        Map<String, String> currentFiles = this.commitRepository.readCommit(headBranch.commitHash()).commitFiles();
        if (this.workingDirectoryStore.hasUncommittedChanges(currentFiles)){
            throw new DexException("The current branch files are not commited use, dex commit -m <message>");
        }
        Map<String, String> targetFiles = this.commitRepository.readCommit(targetBranch.commitHash()).commitFiles();
        this.workingDirectoryStore.update(currentFiles, targetFiles);
        headBranchMap.put(FileKeys.HEAD_BRANCH_KEY, targetBranch.name());
        this.headStore.updateHead(headBranchMap);
    }

    public void createBranch(String name){
        Map<String, String> headBranchMap = this.headStore.readHead();
        String headBranch = headBranchMap.get(FileKeys.HEAD_BRANCH_KEY);
        Branch branch = this.branchStore.readBranch(headBranch);

        Branch newBranch = new Branch(
                name,
                branch.commitHash(),
                ""
        );
        this.branchStore.createBranch(newBranch);
    }


}
