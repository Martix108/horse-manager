package Stadnina.ui;

import Stadnina.controller.StableController;
import Stadnina.entity.Horse;
import Stadnina.entity.Stable;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class UserPanel extends JPanel {
    private StableController controller;
    private StableTableModel stableModel;
    private HorseTableModel horseModel;
    private RatingTableModel ratingModel;
    private JTable stableTable;
    private JTable horseTable;
    private JTable ratingTable;

    public UserPanel(StableController controller) {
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

        add(new HorseFilterPanel(stableTable, horseModel, controller), BorderLayout.SOUTH);

        //Listener do wyboru stadniny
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
}
