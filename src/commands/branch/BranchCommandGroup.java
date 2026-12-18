package commands.branch;

import cli.Command;
import commands.branch.create.CreateBranchCommand;
import commands.branch.delete.ForceDeleteBranchCommand;
import commands.branch.switch_cmd.SwitchBranchCommand;
import commands.branch.switch_cmd.SwitchCreateBranchCommand;
import commands.branch.view.CurrentBranchCommand;
import commands.branch.view.ListBranchesCommand;
import exceptions.DexException;

import java.util.HashMap;
import java.util.Map;

public class BranchCommandGroup {

    Map<String, Command<?>> cmdGroup;

    public BranchCommandGroup(){
        this.cmdGroup = new HashMap<>();
        cmdGroup.put("-lc", new CurrentBranchCommand());
        cmdGroup.put("-l", new ListBranchesCommand());
        cmdGroup.put("-c", new CreateBranchCommand());
        cmdGroup.put("-s", new SwitchBranchCommand());
        cmdGroup.put("-sc", new SwitchCreateBranchCommand());
        cmdGroup.put("-D", new ForceDeleteBranchCommand());
    }

    public Command<?> findCommand(String name){
        Command<?> cmd = this.cmdGroup.get(name);
        if (cmd == null){
            throw new DexException("Branch command doesnt exist, try dex help");
        }
        return cmd;
    }

    public Map<String, Command<?>> getCmdGroup() {
        return this.cmdGroup;
    }
}
