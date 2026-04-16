import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.print.*;
import java.sql.*;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BillingForm extends JFrame {

    JFrame mainFrame;
    JTextField customerField, qtyField, searchField;
    JComboBox<String> medBox;
    JTable table;
    DefaultTableModel model;
    ArrayList<CartItem> cart = new ArrayList<>();
    String staffUsername;

    public BillingForm(JFrame mainFrame, String staffUsername) {
        this.mainFrame = mainFrame;
        this.staffUsername = staffUsername;

        setTitle("Billing System");
        setSize(900, 650);
        setMinimumSize(new Dimension(700, 500));
        getContentPane().setBackground(UITheme.SURFACE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Billing System"), BorderLayout.NORTH);

        // ── Top Input Area ──
        JPanel topPanel = new JPanel(new BorderLayout(20, 0));
        topPanel.setBackground(UITheme.SURFACE);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 10, 25));

        // Input card
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(3, 0, 3, 0);
        gc.gridx = 0; gc.weightx = 1.0;

        gc.gridy = 0;
        card.add(UITheme.createLabel("Customer"), gc);
        gc.gridy = 1;
        customerField = new JTextField();
        UITheme.styleTextField(customerField);
        card.add(customerField, gc);

        gc.gridy = 2; gc.insets = new Insets(8, 0, 3, 0);
        card.add(UITheme.createLabel("Search Medicine"), gc);
        gc.gridy = 3; gc.insets = new Insets(3, 0, 3, 0);
        searchField = new JTextField();
        UITheme.styleTextField(searchField);
        card.add(searchField, gc);

        // Medicine + Qty row
        JPanel medQtyRow = new JPanel(new GridBagLayout());
        medQtyRow.setBackground(UITheme.CARD);
        GridBagConstraints rc = new GridBagConstraints();
        rc.fill = GridBagConstraints.HORIZONTAL;
        rc.insets = new Insets(0, 0, 0, 8);
        rc.gridy = 0;

        rc.gridx = 0; rc.weightx = 0.6;
        JPanel medPanel = new JPanel(new BorderLayout(0, 3));
        medPanel.setBackground(UITheme.CARD);
        medPanel.add(UITheme.createLabel("Medicine"), BorderLayout.NORTH);
        medBox = new JComboBox<>();
        UITheme.styleComboBox(medBox);
        medPanel.add(medBox, BorderLayout.CENTER);
        medQtyRow.add(medPanel, rc);

        rc.gridx = 1; rc.weightx = 0.4; rc.insets = new Insets(0, 0, 0, 0);
        JPanel qtyPanel = new JPanel(new BorderLayout(0, 3));
        qtyPanel.setBackground(UITheme.CARD);
        qtyPanel.add(UITheme.createLabel("Qty"), BorderLayout.NORTH);
        qtyField = new JTextField();
        UITheme.styleTextField(qtyField);
        qtyPanel.add(qtyField, BorderLayout.CENTER);
        medQtyRow.add(qtyPanel, rc);

        gc.gridy = 4; gc.insets = new Insets(8, 0, 0, 0);
        card.add(medQtyRow, gc);

        topPanel.add(card, BorderLayout.CENTER);

        // Action Buttons
        JPanel btnPanel = new JPanel();
        btnPanel.setLayout(new BoxLayout(btnPanel, BoxLayout.Y_AXIS));
        btnPanel.setBackground(UITheme.SURFACE);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        JButton addBtn = new JButton("Add to Cart");
        UITheme.styleAccentButton(addBtn);
        addBtn.setMaximumSize(new Dimension(180, 48));
        addBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton billBtn = new JButton("Generate Bill");
        UITheme.stylePrimaryButton(billBtn);
        billBtn.setMaximumSize(new Dimension(180, 48));
        billBtn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnPanel.add(addBtn);
        btnPanel.add(Box.createVerticalStrut(12));
        btnPanel.add(billBtn);

        topPanel.add(btnPanel, BorderLayout.EAST);

        // ── Center: Cart Table ──
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UITheme.SURFACE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 25, 10, 25));

        JLabel cartTitle = new JLabel("Cart Items");
        cartTitle.setFont(UITheme.FONT_SUBTITLE);
        cartTitle.setForeground(UITheme.TEXT_PRIMARY);
        cartTitle.setBorder(BorderFactory.createEmptyBorder(5, 0, 8, 0));
        centerPanel.add(cartTitle, BorderLayout.NORTH);

        model = new DefaultTableModel();
        table = new JTable(model);
        model.addColumn("Medicine");
        model.addColumn("Quantity");
        model.addColumn("Price");
        model.addColumn("Total");

        JScrollPane sp = new JScrollPane(table);
        UITheme.styleTable(table, sp);
        centerPanel.add(sp, BorderLayout.CENTER);

        // ── Main content (top + center stacked)
        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(UITheme.SURFACE);
        mainContent.add(topPanel, BorderLayout.NORTH);
        mainContent.add(centerPanel, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);

        // ── Bottom Bar ──
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomBar.setBackground(UITheme.SURFACE);
        bottomBar.setBorder(BorderFactory.createEmptyBorder(0, 5, 8, 0));
        JButton backBtn = new JButton("Back");
        UITheme.styleSecondaryButton(backBtn);
        bottomBar.add(backBtn);
        add(bottomBar, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> { this.dispose(); mainFrame.setVisible(true); });

        loadAllMedicines();

        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) { searchMedicine(); }
        });

        addBtn.addActionListener(e -> addToCart());
        billBtn.addActionListener(e -> generateBill());

        setVisible(true);
    }

    void loadAllMedicines() {
        try {
            medBox.removeAllItems();
            Connection con = DBConnection.connect();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT DISTINCT med_name FROM medicines");
            while (rs.next()) { medBox.addItem(rs.getString("med_name")); }
        } catch (Exception e) { System.out.println(e); }
    }

    void searchMedicine() {
        try {
            medBox.removeAllItems();
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement(
                "SELECT DISTINCT med_name FROM medicines WHERE med_name LIKE ?"
            );
            pst.setString(1, "%" + searchField.getText() + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) { medBox.addItem(rs.getString("med_name")); }
        } catch (Exception e) { System.out.println(e); }
    }

    void addToCart() {
        try {
            Connection con = DBConnection.connect();
            if (medBox.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "No medicine selected!");
                return;
            }
            String medicine = medBox.getSelectedItem().toString();

            PreparedStatement pst = con.prepareStatement(
                "SELECT * FROM medicines WHERE med_name=? AND expiry_date >= CURDATE() AND total_units > 0 ORDER BY expiry_date ASC"
            );
            pst.setString(1, medicine);
            ResultSet rs = pst.executeQuery();

            int totalStock = 0;
            double price = 0;
            boolean foundActive = false;
            while (rs.next()) {
                if (!foundActive) { price = rs.getDouble("price_per_unit"); foundActive = true; }
                totalStock += rs.getInt("total_units");
            }

            if (!foundActive) {
                JOptionPane.showMessageDialog(this, "Medicine not found or all batches have expired!");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(qtyField.getText());
                if (quantity <= 0) { JOptionPane.showMessageDialog(this, "Please enter a positive numeric quantity!"); return; }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid numeric quantity!");
                return;
            }

            if (quantity > totalStock) {
                JOptionPane.showMessageDialog(this, "Not enough non-expired stock! Only " + totalStock + " left.");
                return;
            }

            CartItem item = new CartItem(medicine, quantity, price);
            cart.add(item);
            model.addRow(new Object[]{ item.medName, item.quantity, String.format("%.2f", item.pricePerUnit), String.format("%.2f", item.total) });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString());
        }
    }

    void generateBill() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty! Add items first.");
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
        String dateTime = now.format(format);

        try {
            Connection con = DBConnection.connect();
            double grandTotal = 0;
            StringBuilder bill = new StringBuilder();

            bill.append("\n========================================\n");
            bill.append("         MEDICAL STORE BILL\n");
            bill.append("========================================\n");
            bill.append("Customer: ").append(customerField.getText()).append("\n");
            bill.append("Date: ").append(dateTime).append("\n");
            bill.append("Staff: ").append(staffUsername).append("\n");
            bill.append("----------------------------------------\n");
            bill.append(String.format("%-18s %-8s %-12s\n", "Medicine", "Qty", "Total"));
            bill.append("----------------------------------------\n");

            for (CartItem item : cart) {
                int remainingQty = item.quantity;
                PreparedStatement getBatches = con.prepareStatement(
                    "SELECT med_id, total_units FROM medicines WHERE med_name=? AND expiry_date >= CURDATE() AND total_units > 0 ORDER BY expiry_date ASC"
                );
                getBatches.setString(1, item.medName);
                ResultSet rsBatches = getBatches.executeQuery();

                while (rsBatches.next() && remainingQty > 0) {
                    int medId = rsBatches.getInt("med_id");
                    int batchTotal = rsBatches.getInt("total_units");
                    int deduct = Math.min(batchTotal, remainingQty);
                    PreparedStatement update = con.prepareStatement("UPDATE medicines SET total_units = total_units - ? WHERE med_id=?");
                    update.setInt(1, deduct);
                    update.setInt(2, medId);
                    update.executeUpdate();
                    remainingQty -= deduct;
                }

                PreparedStatement sale = con.prepareStatement(
                    "INSERT INTO sales(customer_name, med_name, quantity, total_price, staff_username) VALUES (?, ?, ?, ?, ?)"
                );
                sale.setString(1, customerField.getText());
                sale.setString(2, item.medName);
                sale.setInt(3, item.quantity);
                sale.setDouble(4, item.total);
                sale.setString(5, staffUsername);
                sale.executeUpdate();

                grandTotal += item.total;
                bill.append(String.format("%-18s %-8d Rs.%-8.2f\n", item.medName, item.quantity, item.total));
            }

            bill.append("----------------------------------------\n");
            bill.append(String.format("GRAND TOTAL:             Rs.%.2f\n", grandTotal));
            bill.append("========================================\n");
            bill.append("       Thank you for your purchase!\n");

            showBillDialog(bill.toString());
            cart.clear();
            model.setRowCount(0);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString());
        }
    }

    void showBillDialog(String billText) {
        JDialog dialog = new JDialog(this, "Generated Bill", true);
        dialog.setSize(500, 520);
        dialog.setMinimumSize(new Dimension(400, 400));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(UITheme.SURFACE);

        JTextArea billArea = new JTextArea(billText);
        billArea.setFont(new Font("Courier New", Font.PLAIN, 13));
        billArea.setEditable(false);
        billArea.setBackground(Color.WHITE);
        billArea.setForeground(UITheme.TEXT_PRIMARY);
        billArea.setMargin(new Insets(12, 12, 12, 12));

        JScrollPane sp = new JScrollPane(billArea);
        sp.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 15, 10, 15),
            BorderFactory.createLineBorder(UITheme.BORDER, 1)
        ));
        dialog.add(sp, BorderLayout.CENTER);

        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnBar.setBackground(UITheme.SURFACE);
        JButton okBtn = new JButton("OK");
        UITheme.stylePrimaryButton(okBtn);
        JButton printBtn = new JButton("Print / PDF");
        UITheme.styleAccentButton(printBtn);
        btnBar.add(okBtn);
        btnBar.add(printBtn);
        dialog.add(btnBar, BorderLayout.SOUTH);

        okBtn.addActionListener(e -> dialog.dispose());
        printBtn.addActionListener(e -> printBill(billText));

        dialog.setVisible(true);
    }

    void printBill(String billText) {
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        printerJob.setJobName("Medical Store Bill");

        printerJob.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics, PageFormat pageFormat, int pageIndex) throws PrinterException {
                if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                Graphics2D g2 = (Graphics2D) graphics;
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                g2.setFont(new Font("SansSerif", Font.BOLD, 16));
                g2.setColor(new Color(46, 125, 50));
                g2.drawString("MEDICAL STORE", 180, 30);

                g2.setFont(new Font("Courier New", Font.PLAIN, 11));
                g2.setColor(Color.BLACK);
                String[] lines = billText.split("\n");
                int y = 60;
                for (String line : lines) { g2.drawString(line, 30, y); y += 16; }

                return Printable.PAGE_EXISTS;
            }
        });

        if (printerJob.printDialog()) {
            try {
                printerJob.print();
                JOptionPane.showMessageDialog(this, "Bill printed / saved successfully!");
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "Print failed: " + ex.getMessage());
            }
        }
    }
}