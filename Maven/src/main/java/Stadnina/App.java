package Stadnina;

import Stadnina.controller.StableController;
import Stadnina.ui.LoginFrame;

import javax.swing.*;

public class App {
    public static void main(String[] args) throws Exception {
        StableController controller = new StableController();
        UserManager userManager = new UserManager();

        SwingUtilities.invokeLater(() -> {
            new LoginFrame(controller, userManager).setVisible(true);
        });
    }
}