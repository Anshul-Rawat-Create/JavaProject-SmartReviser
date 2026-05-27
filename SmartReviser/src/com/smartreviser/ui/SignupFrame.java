package com.smartreviser.ui;

import com.smartreviser.model.User;
import com.smartreviser.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Registration screen.
 */
public class SignupFrame extends JFrame {

    private final AuthService authService;

    private JTextField     fullNameField;
    private JTextField     usernameField;
    private JTextField     emailField;
    private JPasswordField passwordField;
    private JPasswordField confirmField;
    private JLabel         statusLabel;

    public SignupFrame(AuthService authService) {
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setTitle("SmartReviser — Sign Up");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(30, 30, 46));
        setContentPane(root);

        // Header
        JLabel title = new JLabel("Create Account", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(new Color(166, 227, 161));
        title.setBorder(new EmptyBorder(24, 0, 4, 0));
        root.add(title, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(8, 48, 8, 48));
        root.add(form, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.weightx = 1.0;

        fullNameField  = addRow(form, gbc, 0, "Full Name");
        usernameField  = addRow(form, gbc, 2, "Username");
        emailField     = addRow(form, gbc, 4, "Email");
        passwordField  = addPasswordRow(form, gbc, 6, "Password");
        confirmField   = addPasswordRow(form, gbc, 8, "Confirm Password");

        gbc.gridy = 10;
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(243, 139, 168));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        form.add(statusLabel, gbc);

        // Buttons
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(0, 48, 20, 48));

        JButton registerBtn = primaryButton("Register");
        JButton backBtn     = ghostButton("Back to Login");

        buttons.add(registerBtn);
        buttons.add(backBtn);
        root.add(buttons, BorderLayout.SOUTH);

        registerBtn.addActionListener(e -> handleSignup());
        backBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(authService).setVisible(true);
        });
    }

    // ---------------------------------------------------------------- logic

    private void handleSignup() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email    = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm  = new String(confirmField.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }
        if (!email.contains("@")) {
            statusLabel.setText("Please enter a valid email address.");
            return;
        }
        if (password.length() < 6) {
            statusLabel.setText("Password must be at least 6 characters.");
            return;
        }
        if (!password.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            confirmField.setText("");
            return;
        }

        User user = authService.signup(username, password, fullName, email);
        if (user == null) {
            statusLabel.setText("Username already taken. Choose another.");
            return;
        }

        dispose();
        new DashboardFrame(authService).setVisible(true);
    }

    // ----------------------------------------------------------------- style

    private JTextField addRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridy = row;
        panel.add(styledLabel(label), gbc);
        gbc.gridy = row + 1;
        JTextField field = new JTextField();
        styleTextField(field);
        panel.add(field, gbc);
        return field;
    }

    private JPasswordField addPasswordRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridy = row;
        panel.add(styledLabel(label), gbc);
        gbc.gridy = row + 1;
        JPasswordField field = new JPasswordField();
        styleTextField(field);
        panel.add(field, gbc);
        return field;
    }

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(205, 214, 244));
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        return l;
    }

    private void styleTextField(JTextField f) {
        f.setBackground(new Color(49, 50, 68));
        f.setForeground(new Color(205, 214, 244));
        f.setCaretColor(new Color(205, 214, 244));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(88, 91, 112), 1),
            new EmptyBorder(5, 10, 5, 10)
        ));
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(0, 32));
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(166, 227, 161));
        b.setForeground(new Color(30, 30, 46));
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 36));
        return b;
    }

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(49, 50, 68));
        b.setForeground(new Color(137, 180, 250));
        b.setFont(new Font("SansSerif", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(new Color(137, 180, 250), 1));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(0, 36));
        return b;
    }
}
