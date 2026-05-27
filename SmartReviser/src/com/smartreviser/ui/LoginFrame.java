package com.smartreviser.ui;

import com.smartreviser.model.User;
import com.smartreviser.service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login screen — first window shown when the app starts.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;

    private JTextField     usernameField;
    private JPasswordField passwordField;
    private JLabel         statusLabel;

    public LoginFrame(AuthService authService) {
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setTitle("SmartReviser — Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 350);
        setLocationRelativeTo(null);
        setResizable(false);

        // ── Root panel
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(new Color(30, 30, 46));
        setContentPane(root);

        // ── Header
        JLabel title = new JLabel("SmartReviser", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(new Color(137, 180, 250));
        title.setBorder(new EmptyBorder(28, 0, 4, 0));
        root.add(title, BorderLayout.NORTH);

        // ── Form panel
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(10, 50, 10, 50));
        root.add(form, BorderLayout.CENTER);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Username
        gbc.gridy = 0;
        form.add(styledLabel("Username"), gbc);
        gbc.gridy = 1;
        usernameField = styledField();
        form.add(usernameField, gbc);

        // Password
        gbc.gridy = 2;
        form.add(styledLabel("Password"), gbc);
        gbc.gridy = 3;
        passwordField = new JPasswordField();
        styleTextField(passwordField);
        form.add(passwordField, gbc);

        // Status
        gbc.gridy = 4;
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(243, 139, 168));
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        form.add(statusLabel, gbc);

        // ── Button row
        JPanel buttons = new JPanel(new GridLayout(1, 2, 12, 0));
        buttons.setOpaque(false);
        buttons.setBorder(new EmptyBorder(0, 50, 24, 50));

        JButton loginBtn  = primaryButton("Login");
        JButton signupBtn = ghostButton("Sign Up");

        buttons.add(loginBtn);
        buttons.add(signupBtn);
        root.add(buttons, BorderLayout.SOUTH);

        // ── Actions
        loginBtn.addActionListener(e -> handleLogin());
        signupBtn.addActionListener(e -> openSignup());
        passwordField.addActionListener(e -> handleLogin()); // Enter key
    }

    // ---------------------------------------------------------------- logic

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please fill in all fields.");
            return;
        }

        User user = authService.login(username, password);
        if (user == null) {
            statusLabel.setText("Invalid username or password.");
            passwordField.setText("");
            return;
        }

        dispose();
        new DashboardFrame(authService).setVisible(true);
    }

    private void openSignup() {
        dispose();
        new SignupFrame(authService).setVisible(true);
    }

    // ----------------------------------------------------------------- style

    private JLabel styledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(new Color(205, 214, 244));
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return l;
    }

    private JTextField styledField() {
        JTextField f = new JTextField();
        styleTextField(f);
        return f;
    }

    private void styleTextField(JTextField f) {
        f.setBackground(new Color(49, 50, 68));
        f.setForeground(new Color(205, 214, 244));
        f.setCaretColor(new Color(205, 214, 244));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(88, 91, 112), 1),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setFont(new Font("SansSerif", Font.PLAIN, 13));
        f.setPreferredSize(new Dimension(0, 34));
    }

    private JButton primaryButton(String text) {
        JButton b = new JButton(text);
        b.setBackground(new Color(137, 180, 250));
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
