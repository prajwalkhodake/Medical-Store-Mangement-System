import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddMedicineForm extends JFrame {

    JFrame mainFrame;
    JTextField nameField, companyField, priceField, packsField, packSizeField, expiryField;
    JComboBox<String> typeBox;

    public AddMedicineForm(JFrame mainFrame) {
        this.mainFrame = mainFrame;

        setTitle("Add Medicine");
        setSize(800, 620);
        setMinimumSize(new Dimension(600, 500));
        getContentPane().setBackground(UITheme.SURFACE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Add New Medicine"), BorderLayout.NORTH);

        // ── Form Card ──
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UITheme.SURFACE);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(25, 50, 15, 50));

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(25, 35, 25, 35)
        ));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 5, 6, 5);
        gc.anchor = GridBagConstraints.WEST;

        String[] labels = {"Medicine Name", "Company", "Type", "Price / Pack",
                           "No. of Packs", "Pack Size", "Expiry (YYYY-MM-DD)"};

        nameField = new JTextField(); UITheme.styleTextField(nameField);
        companyField = new JTextField(); UITheme.styleTextField(companyField);
        typeBox = new JComboBox<>(new String[]{"Tablet", "Capsule", "Syrup", "Injection"});
        UITheme.styleComboBox(typeBox);
        priceField = new JTextField(); UITheme.styleTextField(priceField);
        packsField = new JTextField(); UITheme.styleTextField(packsField);
        packSizeField = new JTextField(); UITheme.styleTextField(packSizeField);
        expiryField = new JTextField(); UITheme.styleTextField(expiryField);

        JComponent[] fields = {nameField, companyField, typeBox, priceField, packsField, packSizeField, expiryField};

        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i;
            gc.weightx = 0; gc.fill = GridBagConstraints.NONE;
            JLabel lbl = UITheme.createLabel(labels[i]);
            lbl.setPreferredSize(new Dimension(160, 30));
            card.add(lbl, gc);

            gc.gridx = 1;
            gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;
            card.add(fields[i], gc);
        }

        // Add button
        JButton addBtn = new JButton("Add Medicine");
        UITheme.stylePrimaryButton(addBtn);
        gc.gridx = 1; gc.gridy = labels.length;
        gc.insets = new Insets(20, 5, 5, 5);
        gc.fill = GridBagConstraints.NONE;
        gc.anchor = GridBagConstraints.WEST;
        card.add(addBtn, gc);

        GridBagConstraints wc = new GridBagConstraints();
        wc.fill = GridBagConstraints.BOTH;
        wc.weightx = 1.0; wc.weighty = 1.0;
        formWrapper.add(card, wc);

        add(formWrapper, BorderLayout.CENTER);

        // ── Bottom Bar ──
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        bottomBar.setBackground(UITheme.SURFACE);
        JButton backBtn = new JButton("Back");
        UITheme.styleSecondaryButton(backBtn);
        bottomBar.add(backBtn);
        add(bottomBar, BorderLayout.SOUTH);

        backBtn.addActionListener(e -> { this.dispose(); mainFrame.setVisible(true); });
        addBtn.addActionListener(e -> addMedicine());

        setVisible(true);
    }

    void addMedicine() {
        try {
            Connection con = DBConnection.connect();
            double pricePerPack = Double.parseDouble(priceField.getText());
            int packs = Integer.parseInt(packsField.getText());
            int packSize = Integer.parseInt(packSizeField.getText());
            double pricePerUnit = pricePerPack / packSize;
            int totalUnits = packs * packSize;

            PreparedStatement pst = con.prepareStatement(
                "INSERT INTO medicines(med_name, company, type, price_per_unit, total_units, pack_size, expiry_date) VALUES (?, ?, ?, ?, ?, ?, ?)"
            );
            pst.setString(1, nameField.getText());
            pst.setString(2, companyField.getText());
            pst.setString(3, typeBox.getSelectedItem().toString());
            pst.setDouble(4, pricePerUnit);
            pst.setInt(5, totalUnits);
            pst.setInt(6, packSize);
            pst.setDate(7, Date.valueOf(expiryField.getText()));
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Medicine Added!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.toString());
        }
    }
}