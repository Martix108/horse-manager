package Stadnina.ui;

import Stadnina.UserManager;
import Stadnina.controller.StableController;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    public LoginFrame(StableController controller, UserManager userManager) {
        super("Logowanie");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 180);
        setLocationRelativeTo(null);

        // --- Główny panel w GridBagLayout ---
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel loginLabel = new JLabel("Login:");
        JTextField loginField = new JTextField(15);

        JLabel passLabel = new JLabel("Hasło:");
        JPasswordField passField = new JPasswordField(15);

        JButton loginButton = new JButton("Zaloguj");

        // --- Wiersz 0: login ---
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(loginLabel, gbc);

        gbc.gridx = 1;
        panel.add(loginField, gbc);

        // --- Wiersz 1: hasło ---
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(passLabel, gbc);

        gbc.gridx = 1;
        panel.add(passField, gbc);

        // --- Wiersz 2: przycisk ---
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(loginButton, gbc);

        add(panel);

        // --- Logowanie po kliknięciu ---
        loginButton.addActionListener(e -> {
            String login = loginField.getText();
            String password = new String(passField.getPassword());

            UserManager.UserRole role = userManager.authenticate(login, password);

            if (role == UserManager.UserRole.NONE) {
                JOptionPane.showMessageDialog(
                        this,
                        "Niepoprawny login lub hasło.",
                        "Błąd logowania",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            boolean isAdmin = role == UserManager.UserRole.ADMIN;
            new MainFrame(controller, isAdmin).setVisible(true);
            dispose();
        });
    }
}
