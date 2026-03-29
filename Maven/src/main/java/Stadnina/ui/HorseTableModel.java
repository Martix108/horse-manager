package Stadnina.ui;

import Stadnina.entity.Horse;

import javax.swing.table.AbstractTableModel;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HorseTableModel extends AbstractTableModel {
    private List<Horse> horses;
    private final String[] cols = new String[] {"Imię","Rasa","Typ","Wiek","Cena","Waga","Stan","Liczba ocen","Średnia ocena"};
    private Map<Long, Object[]> ratingStats = new HashMap<>();

    public HorseTableModel(List<Horse> horses) {
        this.horses = horses;
    }

    public void setHorses(List<Horse> horses) {
        this.horses = horses;
        fireTableDataChanged();
    }

    public void setRatingStats(Map<Long, Object[]> stats) {
        this.ratingStats = stats;
        fireTableDataChanged();
    }

    public Horse getHorseAt(int row) {
        return horses.get(row);
    }

    @Override
    public int getRowCount() {
        return horses == null ? 0 : horses.size();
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
        Horse horse = horses.get(rowIndex);
        Object[] stats = ratingStats.getOrDefault(horse.getId(), new Object[]{0L, 0.0});
        return switch(columnIndex) {
            case 0 -> horse.getName();
            case 1 -> horse.getBreed();
            case 2 -> horse.getType();
            case 3 -> horse.getAge();
            case 4 -> horse.getPrice();
            case 5 -> horse.getWeight();
            case 6 -> horse.getCondition();
            case 7 -> stats[0];
            case 8 -> stats[1];
            default -> null;
        };
    }
}
