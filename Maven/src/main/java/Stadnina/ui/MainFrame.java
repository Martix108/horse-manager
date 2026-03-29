package Stadnina.ui;

import Stadnina.UserManager;
import Stadnina.controller.StableController;

import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame(StableController controller, boolean isAdmin) {
        super(isAdmin ? "Panel Admina" : "Panel Użytkownika");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 700);
        setLocationRelativeTo(null);

        if (isAdmin) {
            getContentPane().add(new AdminPanel(controller));
        }
        else {
            getContentPane().add(new UserPanel(controller));
        }
    }
}
