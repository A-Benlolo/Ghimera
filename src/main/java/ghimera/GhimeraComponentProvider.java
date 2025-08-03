package ghimera;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

import docking.WindowPosition;
import docking.widgets.button.GButton;
import docking.widgets.combobox.GComboBox;
import docking.widgets.label.GLabel;
import docking.widgets.table.GTable;
import docking.widgets.textfield.HexOrDecimalInput;
import ghidra.app.util.AddressInput;
import ghidra.framework.plugintool.ComponentProviderAdapter;
import ghidra.framework.plugintool.PluginTool;
import ghidra.program.model.address.Address;
import ghidra.program.model.lang.Register;
import ghidra.program.model.listing.Program;
import ghidra.util.Msg;
import tableconstraint.Comparator_t;
import tableconstraint.Constraint;
import tableregister.RegisterTableModel;
import tableregister.RegisterTableRow;

/**
 * Component to provide the window to manage Ghimera
 */
public class GhimeraComponentProvider extends ComponentProviderAdapter {
    // Class members
    private JPanel panel;
    private GhimeraPlugin plugin;
    
    
    /**
     * Creates a new component provider with the a location
     * 
     * @param plugin - the plugin.
     * @param owner  The owner of this provider, usually a plugin name.
     */
    public GhimeraComponentProvider(GhimeraPlugin plugin, PluginTool tool, String owner) {
        super(tool, "Ghimera Manager", owner);
        this.plugin = plugin;
        createWindow();

        setDefaultWindowPosition(WindowPosition.RIGHT);
        setTitle("Ghimera Manager");
        setVisible(true);
    }

    /**
     * Returns the component to be displayed
     * 
     * @return the component to be displayed
     */
    @Override
    public JComponent getComponent() {
        return panel;
    }
    
    
    /**
     * 
     */
    private void createWindow() {
        // Create the parent panel
        panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Validate that there is a current program
        Program program = plugin.getCurrentProgram();
        if (program == null) {
            Msg.error(this, "Failed to get current program");
            return;
        }
        
        // Create the table model for the base registers
        List<Register> allregs = program.getLanguage().getRegisters();
        List<Register> baseregs = new ArrayList<>();
        for(Register r : allregs) {
            if(r.isBaseRegister()) baseregs.add(r);
        }
        RegisterTableModel regTableModel = new RegisterTableModel(this);
        regTableModel.addRegisters(baseregs);
        
        // Initialize the layout constraints for the table
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.gridheight = 5;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(4, 0, 4, 0);

        // Add the register table to a scroll pane on the panel
        GTable regTable = new GTable(regTableModel);
        regTable.setAutoLookupColumn(2);
        regTable.setAutoCreateColumnsFromModel(false);
        regTable.setRowSelectionAllowed(false);
        panel.add(new JScrollPane(regTable), c);
        
        // Add a text field for the start address
        c.gridx = 0;
        c.gridy += c.gridheight;
        c.gridwidth = 1;
        c.gridheight = 1;
        c.weightx = 0.25;
        c.weighty = 0;
        GLabel startLabel = new GLabel("Start Address");
        panel.add(startLabel, c);
        c.gridx += c.gridwidth;
        AddressInput startInput = new AddressInput(program);
        panel.add(startInput, c);
        
        // Add a rigid area for padding between address components
        c.gridx += c.gridwidth;
        panel.add(Box.createRigidArea(new Dimension(0, 0)), c);

        // Add a text field for the target address
        c.gridx += c.gridwidth;
        GLabel targetLabel = new GLabel("Target Address");
        panel.add(targetLabel, c);
        c.gridx += c.gridwidth;
        AddressInput targetInput = new AddressInput(program);
        panel.add(targetInput, c);

        // Add a spinner for the maximum visits
        c.gridx = 0;
        c.gridy += c.gridheight;
        c.gridwidth = 1;
        c.weightx = 0.25;
        GLabel visitsLabel = new GLabel("Maximum Visits");
        panel.add(visitsLabel, c);
        c.gridx += c.gridwidth;
        SpinnerNumberModel visitsModel = new SpinnerNumberModel(256, 0, 0x1000, 1);
        JSpinner visitsInput = new JSpinner(visitsModel);
        panel.add(visitsInput, c);
        
        // Add a rigid area for padding between limit components
        c.gridx += c.gridwidth;
        panel.add(Box.createRigidArea(new Dimension(0, 0)), c);

        // Add a spinner for the maximum depth
        c.gridx += c.gridwidth;
        c.weightx = 0.25;
        GLabel depthLabel = new GLabel("Maximum Depth");
        panel.add(depthLabel, c);
        c.gridx += c.gridwidth;
        SpinnerNumberModel depthModel = new SpinnerNumberModel(8, 0, 0x1000, 1);
        JSpinner depthInput = new JSpinner(depthModel);
        panel.add(depthInput, c);
        
        // Create the ComboBox of register options
        c.gridx = 0;
        c.gridy += c.gridheight;
        c.weightx = 0.33;
        Register[] tmpregs = new Register[baseregs.size()];
        for(int i = 0; i < tmpregs.length; i++)
            tmpregs[i] = baseregs.get(i);
        GComboBox<Register> registerComboBox = new GComboBox<>(tmpregs);
        panel.add(registerComboBox, c);
        
        // Add a rigid area for padding between limit components
        c.gridx += c.gridwidth;
        panel.add(Box.createRigidArea(new Dimension(0, 0)), c);
        
        // Create the ComboBox of comparator options
        c.gridx += c.gridwidth;
        GComboBox<Comparator_t> comparatorComboBox = new GComboBox<>(Comparator_t.getValues());
        panel.add(comparatorComboBox, c);
        
        // Add a rigid area for padding between limit components
        c.gridx += c.gridwidth;
        panel.add(Box.createRigidArea(new Dimension(0, 0)), c);
        
        // Create the input for the value
        c.gridx += c.gridwidth;
        HexOrDecimalInput constraintValueInput = new HexOrDecimalInput();
        constraintValueInput.setHexMode();
        panel.add(constraintValueInput, c);
        
        // Add a button that invokes Ghimera
        c.gridx = 0;
        c.gridy += c.gridheight;
        c.gridwidth = GridBagConstraints.REMAINDER;
        c.gridheight = 1;
        c.weightx = 0.33;
        c.weighty = 0;
        c.anchor = GridBagConstraints.PAGE_END;
        GButton runBtn = new GButton("Run");
        runBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Dereference the data
                Address start = startInput.getAddress();
                Address target = targetInput.getAddress();
                Constraint cnstr = new Constraint( (Register) registerComboBox.getSelectedItem()
                                                 , (Comparator_t) comparatorComboBox.getSelectedItem()
                                                 , constraintValueInput.getValue());
                Collection<RegisterTableRow> regTblRows = regTableModel.getRows();
                
                // Validate a start and target
                if(start == null || target == null) {
                    Msg.error(runBtn, "Cannot run without start and target");
                    return;
                }
                
                
                plugin.solve( regTblRows
                            , start
                            , target
                            , (Integer) visitsInput.getValue()
                            , (Integer) depthInput.getValue()
                            , cnstr);
            }
        });
        panel.add(runBtn, c);
    }

}
