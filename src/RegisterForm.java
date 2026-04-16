import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterForm extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;
    JPasswordField confirmPasswordField;

    public RegisterForm() {
        setTitle("Staff Registration - Medical Store");
        setSize(500, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(400, 450));
        getContentPane().setBackground(UITheme.SURFACE);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Create Account"), BorderLayout.NORTH);

        // ── Center Form ──
        JPanel formWrapper = new JPanel(new GridBagLayout());
        formWrapper.setBackground(UITheme.SURFACE);
        formWrapper.setBorder(BorderFactory.createEmptyBorder(30, 50, 10, 50));

        JPanel card = new JPanel();
        card.setBackground(UITheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER, 1),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        card.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 0, 4, 0);
        gc.gridx = 0; gc.weightx = 1.0;

        gc.gridy = 0;
        card.add(UITheme.createLabel("Username"), gc);
        gc.gridy = 1;
        usernameField = new JTextField();
        UITheme.styleTextField(usernameField);
        card.add(usernameField, gc);

        gc.gridy = 2; gc.insets = new Insets(12, 0, 4, 0);
        card.add(UITheme.createLabel("Password"), gc);
        gc.gridy = 3; gc.insets = new Insets(4, 0, 4, 0);
        passwordField = new JPasswordField();
        UITheme.styleTextField(passwordField);
        card.add(passwordField, gc);

        gc.gridy = 4; gc.insets = new Insets(12, 0, 4, 0);
        card.add(UITheme.createLabel("Confirm Password"), gc);
        gc.gridy = 5; gc.insets = new Insets(4, 0, 4, 0);
        confirmPasswordField = new JPasswordField();
        UITheme.styleTextField(confirmPasswordField);
        card.add(confirmPasswordField, gc);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setBackground(UITheme.CARD);
        JButton registerBtn = new JButton("Register");
        UITheme.stylePrimaryButton(registerBtn);
        JButton backBtn = new JButton("Back to Login");
        UITheme.styleSecondaryButton(backBtn);
        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);

        gc.gridy = 6; gc.insets = new Insets(20, 0, 0, 0);
        card.add(btnPanel, gc);

        GridBagConstraints wc = new GridBagConstraints();
        wc.fill = GridBagConstraints.HORIZONTAL;
        wc.weightx = 1.0;
        wc.anchor = GridBagConstraints.NORTH;
        wc.weighty = 1.0;
        formWrapper.add(card, wc);

        add(formWrapper, BorderLayout.CENTER);

        // ── Footer ──
        JLabel footer = new JLabel("Passwords must match to register", SwingConstants.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_SECONDARY);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        add(footer, BorderLayout.SOUTH);

        registerBtn.addActionListener(e -> registerNewStaff());
        backBtn.addActionListener(e -> { this.dispose(); new LoginForm(); });

        setVisible(true);
    }

    private void registerNewStaff() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());
        String confirmPass = new String(confirmPasswordField.getPassword());

        if (user.isEmpty() || pass.isEmpty() || confirmPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }
        if (!pass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement("INSERT INTO staff (username, password) VALUES (?, ?)");
            pst.setString(1, user);
            pst.setString(2, pass);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration Successful! You can now log in.");
            this.dispose();
            new LoginForm();
        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this, "Username already exists. Please choose a different one.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error registering user: " + e.getMessage());
        }
    }
}
