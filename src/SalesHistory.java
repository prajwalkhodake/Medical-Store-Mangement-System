import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SalesHistory extends JFrame {

    JFrame mainFrame;
    JTable table;
    DefaultTableModel model;

    public SalesHistory(JFrame mainFrame) {
        this.mainFrame = mainFrame;

        setTitle("Sales History");
        setSize(950, 550);
        setMinimumSize(new Dimension(700, 400));
        getContentPane().setBackground(UITheme.SURFACE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Sales History"), BorderLayout.NORTH);

        // ── Table ──
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("Customer");
        model.addColumn("Medicine");
        model.addColumn("Quantity");
        model.addColumn("Total (Rs.)");
        model.addColumn("Sold By (Staff)");
        model.addColumn("Date & Time");

        JScrollPane sp = new JScrollPane(table);
        UITheme.styleTable(table, sp);
        sp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 25, 10, 25),
            BorderFactory.createLineBorder(UITheme.BORDER, 1)
        ));
        add(sp, BorderLayout.CENTER);

        // ── Bottom Bar ──
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomBar.setBackground(UITheme.SURFACE);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(0, 5, 8, 0));
        JButton backBtn = new JButton("Back");
        UITheme.styleSecondaryButton(backBtn);
        bottomBar.add(backBtn);
        add(bottomBar, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> { this.dispose(); mainFrame.setVisible(true); });

        loadSales();
        setVisible(true);
    }

    void loadSales() {
        try {
            Connection con = DBConnection.connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM sales ORDER BY sale_date DESC");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("customer_name"), rs.getString("med_name"),
                    rs.getInt("quantity"), String.format("%.2f", rs.getDouble("total_price")),
                    rs.getString("staff_username"), rs.getTimestamp("sale_date")
                });
            }
        } catch (Exception e) { System.out.println(e); }
    }
}