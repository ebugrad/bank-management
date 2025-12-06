package view;

import model.User;
import service.BankService;
import utils.StyleTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Main interface for the authenticated customer.
 * Displays balance, account info, and action buttons.
 * Updated to use SwingWorker for background processing.
 */
public class DashboardPanel extends JPanel {
    private final JLabel balanceLabel;
    private final JLabel welcomeLabel;
    private final JLabel accLabel;
    private final JButton btnDeposit;
    private final JButton btnWithdraw;
    private final JButton btnTransfer;
    private final JButton btnHistory;

    public DashboardPanel(BankApp app) {
        setLayout(new BorderLayout());
        setBackground(StyleTheme.BG_COLOR);

        // --- Header Section ---
        JPanel headerPanel = new JPanel(new GridLayout(2, 1));
        headerPanel.setBackground(StyleTheme.BG_COLOR);
        headerPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        welcomeLabel = new JLabel("Welcome");
        welcomeLabel.setFont(StyleTheme.FONT_TITLE);
        welcomeLabel.setForeground(StyleTheme.PRIMARY_COLOR);

        accLabel = new JLabel("Account No: ");
        accLabel.setFont(StyleTheme.FONT_PLAIN);
        accLabel.setForeground(StyleTheme.TEXT_SECONDARY);

        headerPanel.add(welcomeLabel);
        headerPanel.add(accLabel);

        // --- Balance Display Section ---
        JPanel balancePanel = new JPanel();
        balancePanel.setBackground(StyleTheme.BG_COLOR);
        balancePanel.setBorder(new EmptyBorder(10, 0, 30, 0));

        JLabel balanceTitle = new JLabel("CURRENT BALANCE");
        balanceTitle.setFont(StyleTheme.FONT_BOLD);
        balanceTitle.setForeground(StyleTheme.TEXT_SECONDARY);
        balanceTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        balanceLabel = new JLabel("0.00 $");
        balanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 40));
        balanceLabel.setForeground(Color.WHITE);
        balanceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel balanceContainer = new JPanel();
        balanceContainer.setLayout(new BoxLayout(balanceContainer, BoxLayout.Y_AXIS));
        balanceContainer.setBackground(StyleTheme.COMPONENT_BG);
        balanceContainer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleTheme.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(20, 80, 20, 80)
        ));
        balanceContainer.add(balanceTitle);
        balanceContainer.add(Box.createVerticalStrut(10));
        balanceContainer.add(balanceLabel);
        balancePanel.add(balanceContainer);

        // --- Action Buttons (Grid) ---
        JPanel actionsPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        actionsPanel.setBorder(new EmptyBorder(10, 60, 20, 60));
        actionsPanel.setBackground(StyleTheme.BG_COLOR);

        btnDeposit = StyleTheme.createActionTile("Deposit", "➕");
        btnWithdraw = StyleTheme.createActionTile("Withdraw", "➖");
        btnTransfer = StyleTheme.createActionTile("Transfer", "➡");
        btnHistory = StyleTheme.createActionTile("History", "📄");

        actionsPanel.add(btnDeposit);
        actionsPanel.add(btnWithdraw);
        actionsPanel.add(btnTransfer);
        actionsPanel.add(btnHistory);

        // --- Bottom Section ---
        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(StyleTheme.BG_COLOR);
        bottomPanel.setBorder(new EmptyBorder(10, 0, 30, 0));
        JButton btnLogout = StyleTheme.createButton("Logout");
        btnLogout.setBackground(StyleTheme.COLOR_DANGER);
        bottomPanel.add(btnLogout);

        JPanel centerContainer = new JPanel(new BorderLayout());
        centerContainer.setBackground(StyleTheme.BG_COLOR);
        centerContainer.add(balancePanel, BorderLayout.NORTH);
        centerContainer.add(actionsPanel, BorderLayout.CENTER);

        add(headerPanel, BorderLayout.NORTH);
        add(centerContainer, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // --- Event Listeners with SwingWorker ---

        btnDeposit.addActionListener(_ -> initiateSimpleTransaction("Deposit"));
        btnWithdraw.addActionListener(_ -> initiateSimpleTransaction("Withdraw"));

        btnTransfer.addActionListener(_ -> {
            String targetAcc = JOptionPane.showInputDialog(this, "Recipient Account No:");
            if (targetAcc != null && !targetAcc.isEmpty()) {
                String val = JOptionPane.showInputDialog(this, "Amount to transfer:");
                if (val != null) {
                    try {
                        BigDecimal amt = new BigDecimal(val);
                        // Run Transfer in Background
                        handleAsyncTransaction(() -> BankService.processTransfer(targetAcc, amt), "Transfer Successful!");
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Invalid Amount!", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        });

        btnHistory.addActionListener(_ -> showHistory(app));

        btnLogout.addActionListener(_ -> {
            BankService.logout();
            app.showScreen("Selection");
        });
    }

    /**
     * Prepares input for simple Deposit/Withdraw and calls the async handler.
     */
    private void initiateSimpleTransaction(String type) {
        String val = JOptionPane.showInputDialog(this, "Amount to " + type + ":");
        if (val != null) {
            try {
                BigDecimal amt = new BigDecimal(val);
                // Define the task based on type
                Runnable task = type.equals("Deposit") ?
                        () -> BankService.processDeposit(amt) :
                        () -> BankService.processWithdraw(amt);

                handleAsyncTransaction(task, type + " Successful!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Amount!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Executes a banking task in a background thread using SwingWorker.
     * Handles UI locking/unlocking and error reporting.
     * @param task The BankService method to run (wrapped in a Runnable).
     * @param successMsg Message to show upon success.
     */
    private void handleAsyncTransaction(Runnable task, String successMsg) {
        // Disable buttons to prevent double-click
        setButtonsEnabled(false);

        // Create the worker
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                Thread.sleep(750); // Simulate network delay (remove in production)
                task.run(); // Execute the actual service logic
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // Check for exceptions thrown during doInBackground
                    refresh(); // Update UI
                    JOptionPane.showMessageDialog(DashboardPanel.this, successMsg);
                } catch (InterruptedException | ExecutionException ex) {
                    // Extract the actual error message
                    Throwable cause = ex.getCause();
                    String msg = (cause != null) ? cause.getMessage() : ex.getMessage();
                    JOptionPane.showMessageDialog(DashboardPanel.this, msg, "Transaction Failed", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setButtonsEnabled(true); // Re-enable buttons
                }
            }
        };

        worker.execute();
    }

    private void setButtonsEnabled(boolean enabled) {
        btnDeposit.setEnabled(enabled);
        btnWithdraw.setEnabled(enabled);
        btnTransfer.setEnabled(enabled);
        btnHistory.setEnabled(enabled);
    }

    private void showHistory(JFrame parent) {
        JDialog d = new JDialog(parent, "Transaction History", true);
        d.setSize(500, 400);
        d.setLocationRelativeTo(this);
        String[] cols = {"Details"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);

        List<String> transactions = BankService.getCurrentUser().getTransactions();
        for(String s : transactions) model.addRow(new Object[]{s});

        JTable table = new JTable(model);
        table.setRowHeight(25);
        d.add(new JScrollPane(table));
        d.setVisible(true);
    }

    public void refresh() {
        User u = BankService.getCurrentUser();
        if (u != null) {
            welcomeLabel.setText("Welcome, " + u.getName());
            accLabel.setText("Account No: " + u.getAccountNumber());
            balanceLabel.setText(String.format("%.2f $", u.getBalance()));
        }
    }
}