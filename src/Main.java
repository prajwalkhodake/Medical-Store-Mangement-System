import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {}

        UITheme.applyGlobalDefaults();

        try { DBConnection.connect(); } catch (Exception e) {}

        new LoginForm();
    }

    public static void showDashboard(String staffUsername) {
        JFrame f = new JFrame("Medical Store Management");
        f.setSize(900, 600);
        f.setMinimumSize(new Dimension(700, 480));
        f.getContentPane().setBackground(UITheme.SURFACE);
        f.setLayout(new BorderLayout());
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);

        // ── Header ──
        f.add(UITheme.createHeaderPanel("  Welcome, " + staffUsername), BorderLayout.NORTH);

        // ── Dashboard Cards (2x2 grid) ──
        JPanel cardGrid = new JPanel(new GridLayout(2, 2, 25, 25));
        cardGrid.setBackground(UITheme.SURFACE);
        cardGrid.setBorder(BorderFactory.createEmptyBorder(25, 40, 15, 40));

        String[] titles = {"Add Medicine", "View Stock", "Billing", "Sales History"};
        String[] descriptions = {
            "Add new medicines to inventory",
            "View current stock and manage",
            "Create bills for customers",
            "View past sales records"
        };

        for (int i = 0; i < 4; i++) {
            JPanel card = new JPanel(new BorderLayout());
            card.setBackground(UITheme.CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
            ));
            card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
            textPanel.setBackground(UITheme.CARD);

            JLabel titleLabel = new JLabel(titles[i]);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(UITheme.TEXT_PRIMARY);
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel descLabel = new JLabel(descriptions[i]);
            descLabel.setFont(UITheme.FONT_BODY);
            descLabel.setForeground(UITheme.TEXT_SECONDARY);
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            descLabel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

            textPanel.add(titleLabel);
            textPanel.add(descLabel);
            card.add(textPanel, BorderLayout.CENTER);

            JLabel arrow = new JLabel(">");
            arrow.setFont(new Font("Segoe UI", Font.BOLD, 24));
            arrow.setForeground(UITheme.PRIMARY);
            arrow.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
            card.add(arrow, BorderLayout.EAST);

            final int idx = i;
            Color normalBg = UITheme.CARD;
            Color hoverBg = UITheme.CARD_HOVER;

            card.addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) {
                    card.setBackground(hoverBg);
                    for (Component c : card.getComponents())
                        if (c instanceof JPanel) c.setBackground(hoverBg);
                    card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.PRIMARY, 1),
                        BorderFactory.createEmptyBorder(25, 30, 25, 30)
                    ));
                }
                @Override public void mouseExited(MouseEvent e) {
                    card.setBackground(normalBg);
                    for (Component c : card.getComponents())
                        if (c instanceof JPanel) c.setBackground(normalBg);
                    card.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UITheme.BORDER, 1),
                        BorderFactory.createEmptyBorder(25, 30, 25, 30)
                    ));
                }
                @Override public void mouseClicked(MouseEvent e) {
                    switch (idx) {
                        case 0: f.setVisible(false); new AddMedicineForm(f); break;
                        case 1: f.setVisible(false); new StockView(f); break;
                        case 2: f.setVisible(false); new BillingForm(f, staffUsername); break;
                        case 3: f.setVisible(false); new SalesHistory(f); break;
                    }
                }
            });

            cardGrid.add(card);
        }

        f.add(cardGrid, BorderLayout.CENTER);

        // ── Bottom Bar ──
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        bottomBar.setBackground(UITheme.SURFACE);
        JButton logoutBtn = new JButton("Logout");
        UITheme.styleDangerButton(logoutBtn);
        bottomBar.add(logoutBtn);
        f.add(bottomBar, BorderLayout.SOUTH);

        logoutBtn.addActionListener(e -> { f.dispose(); new LoginForm(); });

        f.setVisible(true);
    }
}