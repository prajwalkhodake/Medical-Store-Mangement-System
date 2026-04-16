import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StockView extends JFrame {

    JFrame mainFrame;
    JTable table;
    DefaultTableModel model;

    public StockView(JFrame mainFrame) {
        this.mainFrame = mainFrame;

        setTitle("Medicine Stock");
        setSize(950, 550);
        setMinimumSize(new Dimension(700, 400));
        getContentPane().setBackground(UITheme.SURFACE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Medicine Stock"), BorderLayout.NORTH);

        // ── Table ──
        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("ID");
        model.addColumn("Medicine");
        model.addColumn("Company");
        model.addColumn("Price/Pack");
        model.addColumn("Price/Unit");
        model.addColumn("Packs");
        model.addColumn("Loose Units");
        model.addColumn("Expiry Date");

        JScrollPane sp = new JScrollPane(table);
        UITheme.styleTable(table, sp);
        sp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 25, 10, 25),
            BorderFactory.createLineBorder(UITheme.BORDER, 1)
        ));
        add(sp, BorderLayout.CENTER);

        // ── Bottom Bar ──
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(UITheme.SURFACE);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(5, 20, 12, 20));

        JButton backBtn = new JButton("Back");
        UITheme.styleSecondaryButton(backBtn);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftPanel.setBackground(UITheme.SURFACE);
        leftPanel.add(backBtn);
        bottomBar.add(leftPanel, BorderLayout.WEST);

        JButton deleteBtn = new JButton("Delete Medicine");
        UITheme.styleDangerButton(deleteBtn);
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setBackground(UITheme.SURFACE);
        rightPanel.add(deleteBtn);
        bottomBar.add(rightPanel, BorderLayout.EAST);

        add(bottomBar, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> { this.dispose(); mainFrame.setVisible(true); });
        deleteBtn.addActionListener(e -> deleteMedicine());

        loadData();
        setVisible(true);
    }

    void loadData() {
        try {
            Connection con = DBConnection.connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM medicines");
            while (rs.next()) {
                int total = rs.getInt("total_units");
                int packSize = rs.getInt("pack_size");
                double pricePerUnit = rs.getDouble("price_per_unit");
                model.addRow(new Object[]{
                    rs.getInt("med_id"), rs.getString("med_name"), rs.getString("company"),
                    String.format("%.2f", pricePerUnit * packSize), String.format("%.2f", pricePerUnit),
                    total / packSize, total % packSize, rs.getDate("expiry_date")
                });
            }
        } catch (Exception e) { System.out.println(e); }
    }

    void deleteMedicine() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a medicine first!"); return; }
        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement("DELETE FROM medicines WHERE med_id=?");
            pst.setInt(1, id);
            pst.executeUpdate();
            model.removeRow(row);
            JOptionPane.showMessageDialog(this, "Medicine Deleted!");
        } catch (Exception e) { JOptionPane.showMessageDialog(this, e.toString()); }
    }
}