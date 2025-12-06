package view;

import service.BankService;
import utils.StyleTheme;
import javax.swing.*;
import java.awt.*;

/**
 * Handles user authentication.
 * Dynamically adjusts its UI for "Admin" or "Customer" mode.
 */
public class LoginPanel extends JPanel {
    private final BankApp mainApp;
    private final JTextField userField;
    private final JPasswordField passField;
    private final JLabel titleLabel;
    private final JButton registerBtn;
    private boolean isAdminMode = false;

    public LoginPanel(BankApp mainApp) {
        this.mainApp = mainApp;
        setLayout(new GridBagLayout());
        setBackground(StyleTheme.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        titleLabel = StyleTheme.createTitleLabel("LOGIN");
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(titleLabel, gbc);

        // Account ID
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        add(StyleTheme.createLabel("Account ID:"), gbc);
        gbc.gridx = 1;
        userField = StyleTheme.createTextField();
        add(userField, gbc);

        // Password
        gbc.gridy = 2; gbc.gridx = 0;
        add(StyleTheme.createLabel("Password:"), gbc);
        gbc.gridx = 1;
        passField = StyleTheme.createPasswordField();
        add(passField, gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        btnPanel.setBackground(StyleTheme.BG_COLOR);

        JButton actionBtn = StyleTheme.createButton("LOGIN");
        registerBtn = StyleTheme.createButton("CREATE ACCOUNT");
        JButton backBtn = StyleTheme.createButton("BACK");
        backBtn.setBackground(StyleTheme.COLOR_DANGER);

        btnPanel.add(actionBtn);
        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);

        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);
        add(btnPanel, gbc);

        // --- Event Listeners ---
        actionBtn.addActionListener(_ -> performLogin());

        registerBtn.addActionListener(_ -> {
            userField.setText("");
            passField.setText("");
            mainApp.showScreen("Register");
        });

        backBtn.addActionListener(_ -> {
            userField.setText("");
            passField.setText("");
            mainApp.showScreen("Selection");
        });
    }

    /**
     * Sets the state of the login panel based on the user type.
     * @param isAdmin If true, hides the register button and changes the title.
     */
    public void setMode(boolean isAdmin) {
        this.isAdminMode = isAdmin;
        userField.setText("");
        passField.setText("");

        if (isAdmin) {
            titleLabel.setText("ADMIN ACCESS");
            registerBtn.setVisible(false); // Admins cannot register via UI
        } else {
            titleLabel.setText("CUSTOMER ACCESS");
            registerBtn.setVisible(true);
        }
    }

    /**
     * Validates credentials against BankService.
     */
    private void performLogin() {
        String u = userField.getText();
        String p = new String(passField.getPassword());

        if (isAdminMode) {
            if (BankService.checkAdminLogin(u, p)) {
                mainApp.showScreen("Admin");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Credentials!");
            }
        } else {
            if (BankService.login(u, p)) {
                mainApp.showScreen("Dashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Account No or PIN!");
            }
        }
    }
}