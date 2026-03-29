package Stadnina.ui;

import Stadnina.*;
import Stadnina.controller.StableController;
import Stadnina.entity.Horse;
import Stadnina.entity.Stable;
import Stadnina.util.CsvUtil;
import Stadnina.util.SerializationUtil;
import Stadnina.util.ValidatorUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class AdminPanel extends JPanel {
    private StableController controller;
    private StableTableModel stableModel;
    private HorseTableModel horseModel;
    private RatingTableModel ratingModel;
    private JTable stableTable;
    private JTable horseTable;
    private JTable ratingTable;

    public AdminPanel(StableController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8,8));

        stableModel = new StableTableModel(controller.getStables());
        stableTable = new JTable(stableModel);

        horseModel = new HorseTableModel(List.of());
        horseTable = new JTable(horseModel);

        ratingModel = new RatingTableModel(List.of());
        ratingTable = new JTable(ratingModel);

        JSplitPane rightSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(horseTable),
                new JScrollPane(ratingTable)
        );
        rightSplit.setDividerLocation(750);

        JSplitPane mainSplit = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(stableTable),
                rightSplit
        );
        mainSplit.setDividerLocation(350);

        add(mainSplit, BorderLayout.CENTER);

        add(buildTopPanel(), BorderLayout.NORTH);

        add(new HorseFilterPanel(stableTable, horseModel, controller), BorderLayout.SOUTH);

        stableTable.getSelectionModel().addListSelectionListener(e -> {
            int row = stableTable.getSelectedRow();
            if (row >= 0) {
                Stable stable = stableModel.getStableAt(row);
                horseModel.setHorses(controller.getHorsesForStable(stable.getId()));

                Map<Long, Object[]> stats = controller.getRatingStatsMap(stable.getId());
                horseModel.setRatingStats(stats);
            }
        });

        horseTable.getSelectionModel().addListSelectionListener(e -> {
            int stableRow = stableTable.getSelectedRow();
            int horseRow = horseTable.getSelectedRow();

            if (stableRow >= 0 && horseRow >= 0) {
                Horse h = horseModel.getHorseAt(horseRow);

                ratingModel.setRatings(controller.getRatingsForHorse(h.getId()));
            }
        });
    }

    private JPanel buildTopPanel() {
        JPanel managementPanel = new JPanel();
        JButton addStable = new JButton("Dodaj stadninę");
        JButton removeStable = new JButton("Usuń stadninę");
        JButton addHorse = new JButton("Dodaj konia");
        JButton removeHorse = new JButton("Usuń konia");
        JButton sortStable = new JButton("Sortuj stadniny wg liczby koni");
        JButton rateHorse = new JButton("Oceń konia");

        managementPanel.add(addStable); managementPanel.add(removeStable); managementPanel.add(addHorse); managementPanel.add(removeHorse); managementPanel.add(sortStable); managementPanel.add(rateHorse);

        JPanel filePanel = new JPanel();
        JButton saveToFile = new JButton("Zapisz do bin");
        JButton loadFromFile = new JButton("Odczytaj z bin");
        JButton exportCsv = new JButton("Eksportuj CSV");
        JButton importCsv = new JButton("Importuj CSV");

        filePanel.add(saveToFile); filePanel.add(loadFromFile); filePanel.add(exportCsv); filePanel.add(importCsv);

        JPanel resetTablesPanel = new JPanel();
        JButton refreshFromDB = new JButton("Wczytaj dane z bazy");

        resetTablesPanel.add(refreshFromDB);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(managementPanel);
        topPanel.add(filePanel);
        topPanel.add(resetTablesPanel);

        addStable.addActionListener(e -> {
            try {
                String name = JOptionPane.showInputDialog(this, "Nazwa stadniny:");
                String capS = JOptionPane.showInputDialog(this, "Pojemność:");
                int cap = Integer.parseInt(capS);
                Stable s = new Stable(name, cap);
                ValidatorUtil.validate(s);
                controller.addStable(s);
                stableModel.setStables(controller.getStables());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd dodawania stadniny" + ex.getMessage());
            }
        });

        removeStable.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            if (r >= 0) {
                Stable s = stableModel.getStableAt(r);
                controller.deleteStable(s.getId());
                stableModel.setStables(controller.getStables());
                horseModel.setHorses(List.of());
            } else JOptionPane.showMessageDialog(this, "Wybierz najpierw stadninę");
        });

        addHorse.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            if (r >= 0) {
                Stable s = stableModel.getStableAt(r);
                try {
                    String name = JOptionPane.showInputDialog(this, "Imię:");
                    String breed = JOptionPane.showInputDialog(this, "Rasa:");
                    Horse.HorseType type = (Horse.HorseType) JOptionPane.showInputDialog(this, "Typ:",
                            "Wybierz typ", JOptionPane.PLAIN_MESSAGE, null, Horse.HorseType.values(), Horse.HorseType.ZIMNOKRWISTY);
                    int age = Integer.parseInt(JOptionPane.showInputDialog(this, "Wiek:"));
                    double price = Double.parseDouble(JOptionPane.showInputDialog(this, "Cena:"));
                    double weight = Double.parseDouble(JOptionPane.showInputDialog(this, "Waga:"));
                    HorseCondition cond = (HorseCondition) JOptionPane.showInputDialog(this, "Stan:",
                            "Wybierz stan", JOptionPane.PLAIN_MESSAGE, null, HorseCondition.values(), HorseCondition.ZDROWY);

                    Horse h = new Horse(name, breed, type, Horse.HorseStatus.W_STADNINIE, age, price, weight, cond);
                    ValidatorUtil.validate(h);
                    controller.addHorseToStable(s.getId(), h);
                    Stable refreshed = controller.getStable(s.getId());
                    stableModel.setStables(controller.getStables());
                    horseModel.setHorses(refreshed.getHorseList());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Błąd dodawania konia: " + ex.getMessage());
                }
            } else JOptionPane.showMessageDialog(this, "Wybierz najpierw stadninę");
        });

        removeHorse.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            int hr = horseTable.getSelectedRow();
            if (r >= 0 && hr >= 0) {
                Stable s = stableModel.getStableAt(r);
                Horse h = horseModel.getHorseAt(hr);
                controller.removeHorse(h.getId());
                Stable refreshed = controller.getStable(s.getId());
                horseModel.setHorses(refreshed.getHorseList());
            } else JOptionPane.showMessageDialog(this, "Wybierz najpierw konia");
        });

        sortStable.addActionListener(e -> {
            stableModel.setStables(controller.sortStablesByHorseCountDesc());
        });

        saveToFile.addActionListener(e -> {
            try {
                SerializationUtil.saveStables(controller.getStables(), "stadniny.bin");
                JOptionPane.showMessageDialog(this, "Zapisano stan stadniny do pliku stadniny.bin");
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd zapisu: " + ex.getMessage());
            }
        });

        loadFromFile.addActionListener(e -> {
            try {
                List<Stable> stables = SerializationUtil.loadStables("stadniny.bin");
                stableModel.setStables(stables);
                horseModel.setHorses(List.of());
                JOptionPane.showMessageDialog(this, "Wczytano stan stadnin z pliku stadniny.bin");
            }
            catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd odczytu: " + ex.getMessage());
            }
        });

        refreshFromDB.addActionListener(e -> {
            try {
                List<Stable> stables = controller.getStables();
                stableModel.setStables(stables);
                horseModel.setHorses(List.of());
                JOptionPane.showMessageDialog(this, "Dane odświeżone z bazy");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd odświeżania danych: " + ex.getMessage());
            }
        });

        exportCsv.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            if (r >= 0) {
                Stable s = stableModel.getStableAt(r);
                try {
                    CsvUtil.exportStableToCsv(s.getId(), "stadnina.csv");
                    JOptionPane.showMessageDialog(this, "Eksport zakończony");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Błąd eksportu: " + ex.getMessage());
                }
            } else JOptionPane.showMessageDialog(this, "Wybierz najpierw stadninę");
        });

        importCsv.addActionListener(e -> {
            try {
                Stable s = CsvUtil.importStableFromCsv("stadnina.csv");
                controller.addStable(s);
                stableModel.setStables(controller.getStables());
                horseModel.setHorses(List.of());
                JOptionPane.showMessageDialog(this, "Import zakończony");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Błąd importu: " + ex.getMessage());
            }
        });

        rateHorse.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            int hr = horseTable.getSelectedRow();

            if (r >= 0 && hr >= 0) {
                Horse h = horseModel.getHorseAt(hr);

                try {
                    int value = Integer.parseInt(JOptionPane.showInputDialog(this, "Ocena 0–5:"));
                    if (value < 0 || value > 5) throw new Exception("Błędna ocena");

                    String desc = JOptionPane.showInputDialog(this, "Opis oceny:");

                    controller.addRatingToHorse(h.getId(), value, desc);

                    ratingModel.setRatings(controller.getRatingsForHorse(h.getId()));

                    int stableRow = stableTable.getSelectedRow();
                    if (stableRow >= 0) {
                        Stable stable = stableModel.getStableAt(stableRow);
                        Map<Long, Object[]> stats = controller.getRatingStatsMap(stable.getId());
                        horseModel.setRatingStats(stats);
                    }

                    JOptionPane.showMessageDialog(this, "Dodano ocenę");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Błąd: " + ex.getMessage());
                }
            } else {
                JOptionPane.showMessageDialog(this, "Najpierw wybierz konia");
            }
        });

        return topPanel;
    }
}
