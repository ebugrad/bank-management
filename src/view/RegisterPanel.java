package view;

import service.BankService;
import utils.StyleTheme;
import javax.swing.*;
import java.awt.*;

/**
 * Panel for creating a new bank account.
 * Uses SwingWorker to prevent UI freezing during registration.
 */
public class RegisterPanel extends JPanel {

    private final JButton submitButton;
    private final JButton backButton;
    private final JTextField nameField;
    private final JPasswordField pinField;

    public RegisterPanel(BankApp app) {
        setLayout(new GridBagLayout());
        setBackground(StyleTheme.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        add(StyleTheme.createTitleLabel("NEW ACCOUNT"), gbc);

        // Name
        gbc.gridwidth = 1; gbc.gridy = 1; gbc.gridx = 0;
        add(StyleTheme.createLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        nameField = StyleTheme.createTextField();
        add(nameField, gbc);

        // PIN
        gbc.gridy = 2; gbc.gridx = 0;
        add(StyleTheme.createLabel("Set PIN:"), gbc);
        gbc.gridx = 1;
        pinField = StyleTheme.createPasswordField();
        add(pinField, gbc);

        // Buttons
        gbc.gridy = 3; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 10, 10, 10);

        submitButton = StyleTheme.createButton("Create Account");
        submitButton.setBackground(StyleTheme.PRIMARY_COLOR);
        add(submitButton, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(5, 10, 10, 10);
        backButton = StyleTheme.createButton("Cancel");
        backButton.setBackground(StyleTheme.COLOR_DANGER);
        add(backButton, gbc);

        // --- Actions ---
        submitButton.addActionListener(_ -> {
            String name = nameField.getText();
            String pin = new String(pinField.getPassword());

            if (name.isEmpty() || pin.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.");
                return;
            }

            // Disable UI while working
            submitButton.setEnabled(false);
            submitButton.setText("Creating...");
            backButton.setEnabled(false);

            // SwingWorker for Registration
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    Thread.sleep(1000); // Simulated delay
                    BankService.register(name, pin);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get(); // Check for errors
                        // Cleanup fields
                        nameField.setText("");
                        pinField.setText("");
                        app.prepareLoginScreen(false);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(RegisterPanel.this, "Error: " + ex.getMessage());
                    } finally {
                        // Restore UI state
                        submitButton.setText("Create Account");
                        submitButton.setEnabled(true);
                        backButton.setEnabled(true);
                    }
                }
            }.execute();
        });

        backButton.addActionListener(_ -> app.prepareLoginScreen(false));
    }
}