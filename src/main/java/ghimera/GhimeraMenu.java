package ghimera;


import docking.action.MenuData;
import ghidra.app.context.ListingActionContext;
import ghidra.app.context.ListingContextAction;
import ghidra.framework.plugintool.PluginTool;

public class GhimeraMenu extends ListingContextAction {
    public final String menuName = "Ghimera Menu";
    public final String groupName = "Ghimera Group";
    
    private PluginTool tool;
    private GhimeraPlugin plugin;
    
    public GhimeraMenu(GhimeraPlugin plugin) {
        super("GhimeraPlugin", plugin.getName());
        tool = plugin.getTool();
        this.plugin = plugin;
        createMenus();
    }
    
    
    private void createMenus() {
        tool.setMenuGroup(new String[] {menuName}, groupName);
        
        ListingContextAction solve = new ListingContextAction("Ghimera Solve", getName()) {
            @Override
            protected void actionPerformed(ListingActionContext ctxt) {
                plugin.solveSelection();
            }
        };
        solve.setPopupMenuData(new MenuData(new String[] {
                "Ghimera",
                "Solve"
        }, null, groupName));
        tool.addAction(solve);
        solve.setMenuBarData(new MenuData(new String[] {
                "Tools",
                "Ghimera",
                "Solve"
        }, null, groupName));
        
    }
}
