package view;

import utils.StyleTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * The initial screen allowing the user to choose between Customer or Admin login.
 */
public class LoginSelectionPanel extends JPanel {

    public LoginSelectionPanel(BankApp app) {
        setLayout(new GridLayout(1, 2, 20, 0)); // Split screen vertically
        setBackground(StyleTheme.BG_COLOR);
        setBorder(new EmptyBorder(50, 50, 50, 50));

        // Customer Button
        JButton btnUser = createSelectionButton("CUSTOMER LOGIN", "Hesabım");
        btnUser.setBackground(StyleTheme.PRIMARY_COLOR);
        btnUser.addActionListener(_ -> app.prepareLoginScreen(false)); // Set mode to Customer

        // Admin Button
        JButton btnAdmin = createSelectionButton("ADMIN LOGIN", "Yönetici Paneli");
        btnAdmin.setBackground(StyleTheme.COMPONENT_BG);
        btnAdmin.addActionListener(_ -> app.prepareLoginScreen(true)); // Set mode to Admin

        add(btnUser);
        add(btnAdmin);
    }

    /**
     * Helper to create large selection buttons with HTML formatting.
     */
    private JButton createSelectionButton(String title, String subTitle) {
        JButton btn = new JButton("<html><center><h2>" + title + "</h2>" + subTitle + "</center></html>");
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}