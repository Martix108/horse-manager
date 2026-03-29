package Stadnina.ui;

import Stadnina.entity.Stable;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class StableTableModel extends AbstractTableModel {
    private List<Stable> stables;
    private final String[] cols = new String[] {"Nazwa", "Pojemność", "Liczba koni"};

    public StableTableModel(List<Stable> stables) {
        this.stables = stables;
    }

    public void setStables(List<Stable> stables) {
        this.stables = stables;
        fireTableDataChanged();
    }

    public Stable getStableAt(int row) {
        return stables.get(row);
    }

    @Override
    public int getRowCount() {
        return stables == null ? 0 : stables.size();
    }

    @Override
    public int getColumnCount() {
        return cols.length;
    }

    @Override
    public String getColumnName(int column) {
        return cols[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Stable stable = stables.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> stable.getStableName();
            case 1 -> stable.getMaxCapacity();
            case 2 -> stable.getHorseList().size();
            default -> null;
        };
    }
}
