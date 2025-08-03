package ghimera;


import java.util.Collection;

import emulator.GhimeraSymbolicExecutor;
import ghidra.app.plugin.PluginCategoryNames;
import ghidra.app.plugin.ProgramPlugin;
import ghidra.framework.plugintool.*;
import ghidra.framework.plugintool.util.PluginStatus;
import ghidra.program.model.address.Address;
import ghidra.program.model.listing.Program;
import ghidra.program.util.ProgramSelection;
import ghidra.util.Msg;
import tableconstraint.Constraint;
import tableregister.RegisterTableRow;


/**
 * Provide class-level documentation that describes what this plugin does.
 */
//@formatter:off
@PluginInfo(
    status = PluginStatus.UNSTABLE,
    packageName = "Ghimera",
    category = PluginCategoryNames.ANALYSIS,
    shortDescription = "Symbolic solver using pcode",
    description = "Symbolic solver using pcode"
)


//@formatter:on
public class GhimeraPlugin extends ProgramPlugin {
    
    // Class members
    private GhimeraSymbolicExecutor exec;
    private GhimeraMenu menu;
    private GhimeraComponentProvider provider;
    
    
    public GhimeraPlugin(PluginTool tool) {
        super(tool);
        menu = new GhimeraMenu(this);
    }
    
    
    @Override
    public void init() {
        super.init();
        // Acquire services here if necessary
    }
    
    
    @Override
    public void programActivated(Program program) {
        provider = new GhimeraComponentProvider(this, tool, getName());
    }
    
    
    /**
     * Perform symbolic solving of the program selection
     */
    protected void solveSelection() {
        // Echo solve start
        Msg.info(this, "Solving...");
        
        // Get the current program
        Program prog = getCurrentProgram();
        if(prog == null)
            return;
        
        // Verify there is a selection
        ProgramSelection selection = getProgramSelection();
        if(selection == null || selection.getNumAddresses() == 0)
            return;
        
        // Emulate the selection
        exec = new GhimeraSymbolicExecutor(prog);
        exec.run(selection.getMinAddress(), selection.getMaxAddress());
        
        // Echo solve end
        Msg.info(this, "Solving attempt complete");
    }
    
    
    protected void solve(Collection<RegisterTableRow> regs, Address start, Address target, int maxVisits, int maxDepth, Constraint cnstr) {
        // Echo solve start
        Msg.info(this, "Solving...");
                
        // Get the current program
        Program prog = getCurrentProgram();
        if(prog == null) {
            Msg.error(this, "Failed to load current program");
            return;
        }
        
        // TODO: Add a function to the executor that receives registers
        // TODO: Or maybe a constructor?
        // TODO: Also deal with visits and depth
        exec = new GhimeraSymbolicExecutor(prog);
        exec.run(regs, start, target, maxVisits, maxDepth, cnstr);
        
        // Echo solve end
        Msg.info(this, "Solving attempt complete");
    }
}
