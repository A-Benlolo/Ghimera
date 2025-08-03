package tableconstraint;

import java.util.ArrayList;
import java.util.List;

import docking.widgets.combobox.GComboBox;
import docking.widgets.table.AbstractDynamicTableColumn;
import docking.widgets.table.GDynamicColumnTableModel;
import docking.widgets.table.TableColumnDescriptor;
import ghidra.docking.settings.Settings;
import ghidra.framework.plugintool.ServiceProvider;
import ghimera.GhimeraComponentProvider;


public class ConstraintTableModel extends GDynamicColumnTableModel<Constraint, Object> {
    // Class Members
    private List<Constraint> constraintList;
    
    // Class Constants
    private static String REGISTER_COLUMN = "Register";
    private static String COMPARATOR_COLUMN = "Comparator";
    private static String VALUE_COLUMN = "Value";
    
    public ConstraintTableModel(GhimeraComponentProvider provider) {
        super(provider.getTool());
        constraintList = new ArrayList<>();
    }

    @Override
    public String getName() {
        return "Ghimera Constraint Table";
    }

    @Override
    public List<Constraint> getModelData() {
        return constraintList;
    }

    @Override
    protected TableColumnDescriptor<Constraint> createTableColumnDescriptor() {
        TableColumnDescriptor<Constraint> descriptor = new TableColumnDescriptor<>();
        descriptor.addVisibleColumn(new ComparatorColumn());
        descriptor.addVisibleColumn(new ValueColumn());
        return descriptor;
    }

    @Override
    public Object getDataSource() {
        return null;
    }
    
    @Override
    public boolean isCellEditable(int row, int col) {
        return true;
    }
    
    @Override
    public void setValueAt(Object value, int row, int col) {
        // TODO
        return;
    }

    
    // ==================================================================================================
    // Inner classes for representing data on the table
    // ==================================================================================================
    
    private class ComparatorColumn extends AbstractDynamicTableColumn<Constraint, Comparator_t, Object> {
        @Override
        public String getColumnDescription() {
            return "The relationship between the register and the value";
        }

        @Override
        public String getColumnName() {
            return COMPARATOR_COLUMN;
        }

        @Override
        public Comparator_t getValue(Constraint rowObject, Settings settings, Object p, ServiceProvider sp)
                throws IllegalArgumentException {
            return Comparator_t.EQUALS;
        }
    }
    
    
    private class ValueColumn extends AbstractDynamicTableColumn<Constraint, String, Object> {
        @Override
        public String getColumnDescription() {
            return "This value is compared to the register";
        }

        @Override
        public String getColumnName() {
            return VALUE_COLUMN;
        }

        @Override
        public String getValue(Constraint rowObject, Settings settings, Object data, ServiceProvider sp)
                throws IllegalArgumentException {
            return "";
        }
    }
}
