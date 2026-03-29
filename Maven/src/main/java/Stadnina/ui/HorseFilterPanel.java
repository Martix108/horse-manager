package Stadnina.ui;

import Stadnina.HorseCondition;
import Stadnina.controller.StableController;
import Stadnina.entity.Horse;
import Stadnina.entity.Stable;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class HorseFilterPanel extends JPanel {
    private final StableController controller;

    public HorseFilterPanel(JTable stableTable, HorseTableModel horseModel, StableController controller) {
        this.controller = controller;

        setLayout(new FlowLayout(FlowLayout.LEFT));

        JTextField filter = new JTextField(15);
        JComboBox<HorseCondition> condBox = new JComboBox<>(HorseCondition.values());
        condBox.insertItemAt(null, 0);
        condBox.setSelectedIndex(0);

        JButton applyFilter = new JButton("Filtruj");

        add(new JLabel("Szukaj imię / rasa:"));
        add(filter);
        add(new JLabel("Stan"));
        add(condBox);
        add(applyFilter);

        applyFilter.addActionListener(e -> {
            int r = stableTable.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(this, "Wybierz stadninę");
                return;
            }

            StableTableModel stableModel = (StableTableModel) stableTable.getModel();
            Stable stable = stableModel.getStableAt(r);
            String txt = filter.getText().trim().toLowerCase();
            HorseCondition cond = (HorseCondition) condBox.getSelectedItem();

            List<Horse> result = controller.searchHorses(stable.getId(), txt, cond);

            horseModel.setHorses(result);
        });
    }
}
