package view;

import model.User;
import service.BankService;
import utils.StyleTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


/**
 * Interface for Administrators to manage users.
 * Implements SwingWorker for user deletion tasks.
 */
public class AdminPanel extends JPanel {
    private final JTable userTable;
    private final DefaultTableModel tableModel;
    private final JButton btnDelete;
    private final JButton btnRefresh;

    public AdminPanel(BankApp app) {
        setLayout(new BorderLayout());
        setBackground(StyleTheme.BG_COLOR);

        // Header
        JLabel titleLabel = new JLabel("ADMIN CONTROL PANEL");
        titleLabel.setFont(StyleTheme.FONT_TITLE);
        titleLabel.setForeground(StyleTheme.PRIMARY_COLOR);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(new EmptyBorder(20, 0, 20, 0));
        add(titleLabel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Account No", "Name", "Balance ($)", "Password"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        userTable = new JTable(tableModel);
        userTable.setRowHeight(30);
        userTable.setFont(StyleTheme.FONT_PLAIN);
        userTable.getTableHeader().setFont(StyleTheme.FONT_BOLD);
        userTable.setBackground(StyleTheme.INPUT_BG);
        userTable.setForeground(Color.WHITE);
        userTable.setSelectionBackground(StyleTheme.PRIMARY_COLOR);

        JScrollPane scrollPane = new JScrollPane(userTable);
        scrollPane.setBorder(new EmptyBorder(10, 20, 10, 20));
        scrollPane.getViewport().setBackground(StyleTheme.BG_COLOR);
        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(StyleTheme.BG_COLOR);
        buttonPanel.setBorder(new EmptyBorder(20, 0, 20, 0));

        btnRefresh = StyleTheme.createButton("Refresh List");
        btnDelete = StyleTheme.createButton("Delete User");
        btnDelete.setBackground(StyleTheme.COLOR_DANGER);
        JButton btnLogout = StyleTheme.createButton("Logout");

        buttonPanel.add(btnRefresh);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnLogout);

        add(buttonPanel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        btnRefresh.addActionListener(_ -> loadUsers());

        btnDelete.addActionListener(_ -> {
            int selectedRow = userTable.getSelectedRow();
            if (selectedRow != -1) {
                String accNo = (String) tableModel.getValueAt(selectedRow, 0);
                String name = (String) tableModel.getValueAt(selectedRow, 1);

                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete user: " + name + "?", "Confirm", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    performDeleteAsync(accNo);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a user first.");
            }
        });

        btnLogout.addActionListener(_ -> app.showScreen("Selection"));
    }

    /**
     * Deletes user in background thread.
     */
    private void performDeleteAsync(String accNo) {
        btnDelete.setEnabled(false);
        btnRefresh.setEnabled(false);
        btnDelete.setText("Deleting...");

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                Thread.sleep(800); // Simulate processing
                BankService.deleteUser(accNo);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get(); // Check for errors
                    loadUsers(); // Refresh table
                    JOptionPane.showMessageDialog(AdminPanel.this, "User Deleted.");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(AdminPanel.this, "Error deleting user.");
                } finally {
                    btnDelete.setText("Delete User");
                    btnDelete.setEnabled(true);
                    btnRefresh.setEnabled(true);
                }
            }
        }.execute();
    }

    public void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = BankService.getAllUsers();
        for (User u : users) {
            tableModel.addRow(new Object[]{
                    u.getAccountNumber(),
                    u.getName(),
                    String.format("%.2f", u.getBalance()),
                    "****"
            });
        }
    }
}