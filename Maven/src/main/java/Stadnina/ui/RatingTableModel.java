package Stadnina.ui;

import Stadnina.entity.Rating;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class RatingTableModel extends AbstractTableModel {
    private List<Rating> ratings;
    private final String[] cols = {"Ocena", "Opis", "Data"};

    public RatingTableModel(List<Rating> ratings) {
        this.ratings = ratings;
    }

    public void setRatings(List<Rating> ratings) {
        this.ratings = ratings;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return ratings == null ? 0 : ratings.size();
    }

    @Override
    public int getColumnCount() {
        return cols.length;
    }

    @Override
    public String getColumnName(int col) {
        return cols[col];
    }

    @Override
    public Object getValueAt(int row, int col) {
        Rating r = ratings.get(row);
        return switch (col) {
            case 0 -> r.getScore();
            case 1 -> r.getDescription();
            case 2 -> r.getDate();
            default -> null;
        };
    }
}
