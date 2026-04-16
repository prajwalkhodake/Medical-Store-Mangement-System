import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class UITheme {

    // ── Darker Colour Palette ─────────────────────────────────
    public static final Color PRIMARY        = new Color(46, 125, 50);    // #2E7D32 — Medium-Dark Green
    public static final Color PRIMARY_LIGHT  = new Color(67, 160, 71);   // #43A047 — Medium Green
    public static final Color PRIMARY_PALE   = new Color(165, 214, 167); // #A5D6A7 — Muted Pale Green
    public static final Color ACCENT         = new Color(0, 121, 107);   // #00796B — Dark Teal
    public static final Color ACCENT_LIGHT   = new Color(0, 150, 136);   // #009688 — Teal

    public static final Color SURFACE        = new Color(232, 234, 237); // #E8EAED — Warm Gray
    public static final Color CARD           = new Color(250, 250, 250); // #FAFAFA — Off-White
    public static final Color CARD_HOVER     = new Color(200, 230, 201); // #C8E6C9 — Soft Green Tint

    public static final Color TEXT_PRIMARY   = new Color(33, 33, 33);    // #212121 — Near Black
    public static final Color TEXT_SECONDARY = new Color(97, 97, 97);    // #616161 — Dark Gray
    public static final Color TEXT_WHITE     = new Color(255, 255, 255);

    public static final Color DANGER         = new Color(211, 47, 47);   // #D32F2F — Strong Red
    public static final Color DANGER_HOVER   = new Color(183, 28, 28);   // #B71C1C — Dark Red
    public static final Color SECONDARY_BTN  = new Color(117, 117, 117); // #757575 — Medium Gray
    public static final Color SEC_BTN_HOVER  = new Color(97, 97, 97);    // #616161 — Dark Gray

    public static final Color BORDER         = new Color(189, 189, 189); // #BDBDBD — Gray Border
    public static final Color BORDER_FOCUS   = new Color(46, 125, 50);   // Same as PRIMARY

    public static final Color TABLE_HEADER_BG = new Color(46, 125, 50);
    public static final Color TABLE_HEADER_FG = new Color(255, 255, 255);
    public static final Color TABLE_ALT_ROW   = new Color(238, 243, 238);
    public static final Color TABLE_GRID      = new Color(224, 224, 224);

    // ── Fonts ────────────────────────────────────────────────
    public static final Font FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE  = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY      = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL     = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BUTTON    = new Font("Segoe UI", Font.BOLD, 13);

    // ── Apply Global Nimbus Overrides ────────────────────────
    public static void applyGlobalDefaults() {
        UIManager.put("control", SURFACE);
        UIManager.put("nimbusBase", PRIMARY);
        UIManager.put("nimbusBlueGrey", new Color(160, 170, 175));
        UIManager.put("nimbusFocus", PRIMARY_LIGHT);
        UIManager.put("nimbusSelectionBackground", PRIMARY_PALE);
        UIManager.put("nimbusSelectedText", TEXT_PRIMARY);
        UIManager.put("text", TEXT_PRIMARY);
        UIManager.put("nimbusLightBackground", CARD);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BUTTON);
    }

    // ── Style a JButton ──────────────────────────────────────
    public static void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(darken(bg, 0.15f), 1, true),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        Color hoverBg = darken(bg, 0.15f);
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
    }

    public static void stylePrimaryButton(JButton btn) { styleButton(btn, PRIMARY, TEXT_WHITE); }
    public static void styleDangerButton(JButton btn) { styleButton(btn, DANGER, TEXT_WHITE); }
    public static void styleSecondaryButton(JButton btn) { styleButton(btn, SECONDARY_BTN, TEXT_WHITE); }
    public static void styleAccentButton(JButton btn) { styleButton(btn, ACCENT, TEXT_WHITE); }

    // ── Style a JTextField / JPasswordField ──────────────────
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(Color.WHITE);
        field.setPreferredSize(new Dimension(0, 38));
        field.setMinimumSize(new Dimension(100, 38));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        field.setCaretColor(PRIMARY);

        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_FOCUS, 2, true),
                    BorderFactory.createEmptyBorder(3, 9, 3, 9)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1, true),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)
                ));
            }
        });
    }

    // ── Style a JComboBox ────────────────────────────────────
    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(0, 38));
    }

    // ── Style a JLabel ───────────────────────────────────────
    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BODY_BOLD);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    // ── Style a JTable + JScrollPane ─────────────────────────
    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(34);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(TABLE_GRID);
        table.setSelectionBackground(PRIMARY_PALE);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 40));

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setBackground(TABLE_HEADER_BG);
                lbl.setForeground(TABLE_HEADER_FG);
                lbl.setFont(FONT_BODY_BOLD);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 1, darken(PRIMARY, 0.1f)),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        });

        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(Color.WHITE);
    }

    // ── Gradient Header Panel (dynamic width) ────────────────
    public static JPanel createHeaderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, getWidth(), 0, darken(PRIMARY, 0.2f));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        panel.setPreferredSize(new Dimension(0, 60));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(TEXT_WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 25, 0, 0));
        panel.add(titleLabel, BorderLayout.CENTER);

        return panel;
    }

    // ── Utility: Darken a colour ─────────────────────────────
    public static Color darken(Color c, float fraction) {
        int r = Math.max(0, (int)(c.getRed() * (1 - fraction)));
        int g = Math.max(0, (int)(c.getGreen() * (1 - fraction)));
        int b = Math.max(0, (int)(c.getBlue() * (1 - fraction)));
        return new Color(r, g, b);
    }
}
