package view;

import javax.swing.*;
import java.awt.*;

/**
 * Main application entry point.
 * Acts as the Frame container and manages navigation between different panels using CardLayout.
 */
public class BankApp extends JFrame {
    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    private final LoginPanel loginPanel;
    private final DashboardPanel dashboardPanel;
    private final AdminPanel adminPanel;

    public BankApp() {
        setTitle("Bank Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Center screen

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Initialize Panels
        // View Panels
        LoginSelectionPanel selectionPanel = new LoginSelectionPanel(this);
        loginPanel = new LoginPanel(this);
        RegisterPanel registerPanel = new RegisterPanel(this);
        dashboardPanel = new DashboardPanel(this);
        adminPanel = new AdminPanel(this);

        // Add panels to CardLayout with unique string identifiers
        mainPanel.add(selectionPanel, "Selection");
        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registerPanel, "Register");
        mainPanel.add(dashboardPanel, "Dashboard");
        mainPanel.add(adminPanel, "Admin");

        add(mainPanel);
        showScreen("Selection"); // Initial screen
    }

    /**
     * Switches the view to the specified screen.
     * Also triggers data refresh for Dashboard or Admin panels.
     */
    public void showScreen(String screenName) {
        if ("Admin".equals(screenName)) adminPanel.loadUsers();
        if ("Dashboard".equals(screenName)) dashboardPanel.refresh();

        cardLayout.show(mainPanel, screenName);
    }

    /**
     * Configures the LoginPanel based on whether the user is an Admin or a Customer.
     */
    public void prepareLoginScreen(boolean isAdmin) {
        loginPanel.setMode(isAdmin);
        cardLayout.show(mainPanel, "Login");
    }

    public static void main(String[] args) {
        // Set LookAndFeel to Nimbus for a modern look (optional)
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new BankApp().setVisible(true));
    }
}