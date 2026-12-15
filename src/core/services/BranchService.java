package core.services;

import core.Branch;
import core.BranchStore;

public class BranchService {

    public final BranchStore branchStore;

    public BranchService(BranchStore branchStore){
        this.branchStore = branchStore;
    }


    public void createBranch(String name){
        //NOT DONE
        this.branchStore.createBranch(new Branch(
                name,
                "",
                null
        ));
    }


}
