package core.services;

import commands.merge.MergeArgs;
import commands.merge.MergeConflictResolver;
import core.*;
import exceptions.DexException;
import utils.FileKeys;
import java.util.*;

public class MergeService {


    private final HeadStore headStore;
    private final BranchStore branchStore;
    private final CommitRepository commitRepository;
    private final WorkingDirectoryStore workingDirectoryStore;
    private MergeConflictResolver resolver = null;

    public MergeService(
            HeadStore headStore,
            BranchStore branchStore,
            CommitRepository commitRepository,
            WorkingDirectoryStore workingDirectoryStore
    ){
        this.headStore = headStore;
        this.branchStore = branchStore;
        this.commitRepository = commitRepository;
        this.workingDirectoryStore = workingDirectoryStore;
    }


    public void merge(MergeArgs args){

        String branch = args.branch();
        this.resolver = args.resolver();
        String headBranchRaw = this.headStore.readHead().get(FileKeys.HEAD_BRANCH_KEY);
        Branch headBranch = this.branchStore.readBranch(headBranchRaw);
        Branch mergingBranch = this.branchStore.readBranch(branch);

        if (headBranch.commitHash().equals(mergingBranch.commitHash()) || isAncestor(mergingBranch.commitHash(), headBranch.commitHash())){
            throw new DexException("Already up to date");
        }

        Commit latestCommitHead = this.commitRepository.readCommit(headBranch.commitHash());
        if (this.workingDirectoryStore.hasUncommittedChanges(latestCommitHead.commitFiles())){
            throw new DexException("Latest changes are not commited use, dex commit -m <message>");
        }

        if (isFastForwardMerge(headBranch, mergingBranch)){
            fastForwardMerge(headBranch, mergingBranch);
        }else{
            threeWayMerge(headBranch, mergingBranch);
        }

    }

    private void threeWayMerge(Branch headBranch, Branch mergingBranch){
        String currentCommitHash = headBranch.commitHash();
        Set<String> headCommits = this.commitRepository.traverseCommits(currentCommitHash).keySet();

        Deque<String> waitingCommits = new ArrayDeque<>();

        String currentMergingHash = mergingBranch.commitHash();
        waitingCommits.push(currentMergingHash);
        String splitCommitHash = null;

        while (!waitingCommits.isEmpty()){
            String processingHash = waitingCommits.pop();
            if (headCommits.contains(processingHash)){
                splitCommitHash = processingHash;
                break;
            }
            Commit curCommit = this.commitRepository.readCommit(processingHash);
            if (curCommit.hasParent()){
                waitingCommits.push(curCommit.parentHash());
            }
            if (curCommit.hasSecondParentHash()){
                waitingCommits.push(curCommit.secondParentHash());
            }

        }

        if (splitCommitHash == null){
            throw new DexException("No common ancestor found between the two branches!");
        }


        Commit newMergeCommit = createNewMergeCommit(
                headBranch.commitHash(),
                splitCommitHash,
                mergingBranch.commitHash()
        );

        String newCommitHash = this.commitRepository.createCommit(newMergeCommit);

        Map<String, String> currentFiles = this.commitRepository.readCommit(headBranch.commitHash()).commitFiles();
        Map<String, String> targetFiles = newMergeCommit.commitFiles();
        this.workingDirectoryStore.update(currentFiles, targetFiles);

        Branch updateHeadBranch = new Branch(
                headBranch.name(),
                newCommitHash,
                headBranch.createdAt()
        );
        this.branchStore.updateBranch(updateHeadBranch);


    }

    private Commit createNewMergeCommit(
            String headBranchHashCommit,
            String splitCommitHash,
            String mergingBranchHashCommit
    ) {

        Commit headBranchCommit = this.commitRepository.readCommit(headBranchHashCommit);
        Commit splitCommit = this.commitRepository.readCommit(splitCommitHash);
        Commit mergingBranchCommit = this.commitRepository.readCommit(mergingBranchHashCommit);


        Map<String, String> newCommitFiles = mergeCommitFiles(
                headBranchCommit.commitFiles(),
                splitCommit.commitFiles(),
                mergingBranchCommit.commitFiles()

        );

        return new Commit(
                headBranchHashCommit,
                mergingBranchHashCommit,
                String.valueOf(System.currentTimeMillis()),
                "LOCAL",
                "New merge commit",
                newCommitFiles
        );

    }

    private boolean isAncestor(String olderHash, String newerHash){

        Deque<String> waitingCommits = new ArrayDeque<>();
        waitingCommits.push(newerHash);
        while (!waitingCommits.isEmpty()){
            String processingHash = waitingCommits.pop();
            if (processingHash.equals(olderHash)){
                return true;
            }
            Commit curCommit = this.commitRepository.readCommit(processingHash);
            if (curCommit.hasParent()){
                waitingCommits.push(curCommit.parentHash());
            }
            if (curCommit.hasSecondParentHash()){
                waitingCommits.push(curCommit.secondParentHash());
            }

        }

        return false;
    }


    private Map<String, String> mergeCommitFiles(
            Map<String, String> headBranchCommitFiles,
            Map<String, String> splitCommitFiles,
            Map<String, String> mergingCommitFiles
    ){

        Map<String, String> result = new LinkedHashMap<>();

        Set<String> allPaths = new HashSet<>();
        allPaths.addAll(headBranchCommitFiles.keySet());
        allPaths.addAll(splitCommitFiles.keySet());
        allPaths.addAll(mergingCommitFiles.keySet());

        allPaths.forEach(path -> {
            String headFileHash = headBranchCommitFiles.get(path);
            String splitFileHash = splitCommitFiles.get(path);
            String mergeFileHash = mergingCommitFiles.get(path);

            if (Objects.equals(headFileHash, mergeFileHash)){
                if (headFileHash != null){
                    result.put(path, headFileHash);
                }
            }else if(Objects.equals(headFileHash, splitFileHash)){
                if (mergeFileHash != null){
                    result.put(path, mergeFileHash);
                }
            }else if(Objects.equals(mergeFileHash, splitFileHash)){
                if (headFileHash != null){
                    result.put(path, headFileHash);
                }
            }else{
                if (this.resolver == MergeConflictResolver.KEEP){
                    //Keep the current commit files
                    if (headFileHash != null){
                        result.put(path, headFileHash);
                    }
                }else if (this.resolver == MergeConflictResolver.TAKE){
                    //Take the other commit files
                    if (mergeFileHash != null){
                        result.put(path, mergeFileHash);
                    }
                }else{
                    throw new DexException("Merge conflict both commits changed the file in their way: " + path);
                }
            }


        });

        return result;
    }

    private boolean isFastForwardMerge(Branch headBranch, Branch mergingBranch){
        return isAncestor(headBranch.commitHash(), mergingBranch.commitHash());
    }

    private void fastForwardMerge(Branch headBranch, Branch mergingBranch){
        String commitHash = mergingBranch.commitHash();
        Map<String, String> currentFiles = this.commitRepository.readCommit(headBranch.commitHash()).commitFiles();
        Map<String, String> targetFiles = this.commitRepository.readCommit(commitHash).commitFiles();
        this.workingDirectoryStore.update(currentFiles, targetFiles);
        Branch newHeadBranch = new Branch(headBranch.name(), commitHash, headBranch.createdAt());
        this.branchStore.updateBranch(newHeadBranch);
    }



}
