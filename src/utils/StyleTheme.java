package utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Utility class providing static styling constants and factory methods
 * for creating consistent UI components (Dark Mode Theme).
 */
public class StyleTheme {

    // --- Color Palette (Dark Mode) ---
    public static final Color BG_COLOR      = new Color(50, 50, 50);       // Main Window Background
    public static final Color COMPONENT_BG  = new Color(60, 60, 60);       // Inner Panels
    public static final Color INPUT_BG      = new Color(70, 70, 70);       // Text Field Background
    public static final Color PRIMARY_COLOR = new Color(100, 180, 255);    // Accent Color (Blue)
    public static final Color BORDER_COLOR  = new Color(100, 100, 100);
    public static final Color TEXT_MAIN     = new Color(230, 230, 230);
    public static final Color TEXT_SECONDARY= new Color(180, 180, 180);
    public static final Color COLOR_DANGER  = new Color(220, 80, 80);      // Red for delete/logout

    // --- Fonts ---
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_PLAIN = new Font("Segoe UI", Font.PLAIN, 16);
    public static final Font FONT_INPUT = new Font("Consolas", Font.PLAIN, 16); // Monospaced for inputs

    // --- Dimensions ---
    public static final Dimension BTN_SIZE      = new Dimension(200, 60);
    public static final Dimension INPUT_SIZE    = new Dimension(250, 40);

    // --- Component Factory Methods ---

    /**
     * Creates a standard styled button.
     */
    public static JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(BTN_SIZE);
        btn.setFont(FONT_BOLD);
        btn.setBackground(COMPONENT_BG);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(BORDER_COLOR, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Add Hover Effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(PRIMARY_COLOR.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(COMPONENT_BG);
            }
        });
        return btn;
    }

    /**
     * Creates a square tile button used in the Dashboard (e.g., Deposit, Withdraw).
     * Supports HTML text for icons.
     */
    public static JButton createActionTile(String text, String iconSymbol) {
        JButton btn = new JButton();

        btn.setLayout(new BoxLayout(btn, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(iconSymbol);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        iconLabel.setForeground(TEXT_MAIN);
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel textLabel = new JLabel(text);
        textLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        textLabel.setForeground(TEXT_SECONDARY);
        textLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        btn.add(Box.createVerticalGlue());

        btn.add(iconLabel);

        btn.add(Box.createRigidArea(new Dimension(0, 3)));

        btn.add(textLabel);

        btn.add(Box.createVerticalGlue());

        btn.setBackground(COMPONENT_BG);
        btn.setFocusPainted(false);
        btn.setBorder(new LineBorder(BORDER_COLOR, 1));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(PRIMARY_COLOR);
                    btn.setBorder(new LineBorder(PRIMARY_COLOR, 1));
                    iconLabel.setForeground(Color.WHITE);
                    textLabel.setForeground(Color.WHITE);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(COMPONENT_BG);
                    btn.setBorder(new LineBorder(BORDER_COLOR, 1));
                    iconLabel.setForeground(TEXT_MAIN);
                    textLabel.setForeground(TEXT_SECONDARY);
                }
            }
        });

        return btn;
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleInputCommon(field);
        return field;
    }

    public static JPasswordField createPasswordField() {
        JPasswordField field = new JPasswordField();
        styleInputCommon(field);
        return field;
    }

    /**
     * Applies common styles to input fields (border, colors, fonts).
     */
    private static void styleInputCommon(JTextField field) {
        field.setPreferredSize(INPUT_SIZE);
        field.setFont(FONT_INPUT);
        field.setBackground(INPUT_BG);
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        Border line = new LineBorder(BORDER_COLOR);
        Border margin = new EmptyBorder(5, 10, 5, 10);
        field.setBorder(new CompoundBorder(line, margin));
    }

    public static JLabel createTitleLabel(String text) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY_COLOR);
        return lbl;
    }

    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_PLAIN);
        lbl.setForeground(TEXT_MAIN);
        return lbl;
    }
}