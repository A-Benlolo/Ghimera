package tableregister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;

import docking.widgets.table.DynamicTableColumn;
import docking.widgets.table.GDynamicColumnTableModel;
import docking.widgets.table.TableColumnDescriptor;
import ghidra.docking.settings.Settings;
import ghidra.framework.plugintool.ServiceProvider;
import ghidra.program.model.lang.Register;
import ghidra.program.model.listing.Program;
import ghidra.util.table.field.AbstractProgramBasedDynamicTableColumn;
import ghimera.GhimeraComponentProvider;


public class RegisterTableModel extends GDynamicColumnTableModel<Register, Object> {
    // Class Members
    private List<Register> registerList;
    private HashMap<Register, RegisterTableRow> rowManager;

    // Class Constants
    private static String CONCRETE_COLUMN = "Is Concrete";
    private static String NAME_COLUMN = "Name";
    private static String VALUE_COLUMN = "Value";

    public RegisterTableModel(GhimeraComponentProvider provider) {
        super(provider.getTool());
        registerList = new ArrayList<>();
        rowManager = new HashMap<>();
    }
    
    public Collection<RegisterTableRow> getRows() {
        return rowManager.values();
    }

    @Override
    public String getName() {
        return "Ghimera Registers Table";
    }

    @Override
    public List<Register> getModelData() {
        return registerList;
    }

    @Override
    protected TableColumnDescriptor<Register> createTableColumnDescriptor() {
        TableColumnDescriptor<Register> descriptor = new TableColumnDescriptor<>();
        descriptor.addVisibleColumn(new ToggleConcreteColumn());
        descriptor.addVisibleColumn(new NameColumn());
        descriptor.addVisibleColumn(new ValueColumn());
        return descriptor;
    }

    @Override
    public Object getDataSource() {
        return null;
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        DynamicTableColumn<Register, ?, ?> column = getColumn(col);
        String columnName = column.getColumnName();

        if (columnName.equals(CONCRETE_COLUMN))
            return true;

        else if (columnName.equals(VALUE_COLUMN)) {
            Register reg = registerList.get(row);
            return rowManager.containsKey(reg) && rowManager.get(reg).isConcrete();
        }

        return false;
    }

    @Override
    public void setValueAt(Object value, int row, int col) {
        DynamicTableColumn<Register, ?, ?> column = getColumn(col);
        String columnName = column.getColumnName();
        Register reg = registerList.get(row);
        RegisterTableRow tableRow = rowManager.get(reg);

        if (columnName.equals(CONCRETE_COLUMN)) {
            tableRow.setConcrete(!tableRow.isConcrete());
            if (tableRow.isConcrete())
                tableRow.setValue("0");
            else
                tableRow.setValue("");
        }

        else if (columnName.equals(VALUE_COLUMN)) {
            tableRow.setValue(value.toString());
        }

        fireTableRowsUpdated(row, row);
    }

    public void addRegisters(List<Register> regs) {
        int rowStart = registerList.size();
        for (Register reg : regs) {
            registerList.add(reg);
            RegisterTableRow tableRow = new RegisterTableRow(reg);
            tableRow.setConcrete(false);
            tableRow.setValue("");
            rowManager.put(reg, new RegisterTableRow(reg));
        }
        fireTableRowsInserted(rowStart, rowStart + regs.size() - 1);
    }

    // ==================================================================================================
    // Inner classes for representing data on the table
    // ==================================================================================================

    private class ToggleConcreteColumn extends AbstractProgramBasedDynamicTableColumn<Register, Boolean> {
        @Override
        public String getColumnDescription() {
            return "When selected, the register is assigned a concrete value before exploration";
        }

        @Override
        public String getColumnName() {
            return CONCRETE_COLUMN;
        }

        @Override
        public Boolean getValue(Register rowObject, Settings settings, Program p, ServiceProvider sp)
                throws IllegalArgumentException {
            return rowManager.containsKey(rowObject) && rowManager.get(rowObject).isConcrete();
        }
    }

    private class NameColumn extends AbstractProgramBasedDynamicTableColumn<Register, String> {
        @Override
        public String getColumnDescription() {
            return "A register can be assigned a concrete value or left symbolic";
        }

        @Override
        public String getColumnName() {
            return NAME_COLUMN;
        }

        @Override
        public String getValue(Register rowObject, Settings settings, Program p, ServiceProvider sp)
                throws IllegalArgumentException {
            return rowObject.getName();
        }
    }

    private class ValueColumn extends AbstractProgramBasedDynamicTableColumn<Register, String> {
        @Override
        public String getColumnDescription() {
            return "When a register is concrete, this value is assigned before exploration";
        }

        @Override
        public String getColumnName() {
            return VALUE_COLUMN;
        }

        @Override
        public String getValue(Register rowObject, Settings settings, Program p, ServiceProvider sp)
                throws IllegalArgumentException {
            if (!rowManager.containsKey(rowObject))
                return "";
            return rowManager.get(rowObject).getValue();
        }
    }
}
