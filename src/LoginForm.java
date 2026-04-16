import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginForm extends JFrame {

    JTextField usernameField;
    JPasswordField passwordField;

    public LoginForm() {
        setTitle("Staff Login - Medical Store");
        setSize(500, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(400, 380));
        getContentPane().setBackground(UITheme.SURFACE);
        setLayout(new BorderLayout());

        // ── Header ──
        add(UITheme.createHeaderPanel("  Medical Store"), BorderLayout.NORTH);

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

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setBackground(UITheme.CARD);
        JButton loginBtn = new JButton("Login");
        UITheme.stylePrimaryButton(loginBtn);
        JButton registerBtn = new JButton("Register");
        UITheme.styleAccentButton(registerBtn);
        btnPanel.add(loginBtn);
        btnPanel.add(registerBtn);

        gc.gridy = 4; gc.insets = new Insets(20, 0, 0, 0);
        card.add(btnPanel, gc);

        GridBagConstraints wc = new GridBagConstraints();
        wc.fill = GridBagConstraints.HORIZONTAL;
        wc.weightx = 1.0;
        wc.anchor = GridBagConstraints.NORTH;
        wc.weighty = 1.0;
        formWrapper.add(card, wc);

        add(formWrapper, BorderLayout.CENTER);

        // ── Footer ──
        JLabel footer = new JLabel("Secure Staff Authentication System", SwingConstants.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_SECONDARY);
        footer.setBorder(BorderFactory.createEmptyBorder(8, 0, 12, 0));
        add(footer, BorderLayout.SOUTH);

        loginBtn.addActionListener(e -> login());
        registerBtn.addActionListener(e -> { this.dispose(); new RegisterForm(); });

        setVisible(true);
    }

    private void login() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password!");
            return;
        }

        try {
            Connection con = DBConnection.connect();
            PreparedStatement pst = con.prepareStatement("SELECT * FROM staff WHERE username=? AND password=?");
            pst.setString(1, user);
            pst.setString(2, pass);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Login Successful! Welcome " + user);
                this.dispose();
                Main.showDashboard(user);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid credentials. Please try again or register.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error logging in: " + e.getMessage());
        }
    }
}
