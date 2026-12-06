package edu.neu.info5100.ui;

import edu.neu.info5100.dao.UserDAO;
import edu.neu.info5100.model.User;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel messageLabel = new JLabel(" ");
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        super("Course Certification Platform - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 320);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JLabel title = new JLabel("Course Certification Platform", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 5, 8, 5);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.gridy = 0;
        form.add(new JLabel("Username:"), gc);
        gc.gridx = 1;
        form.add(usernameField, gc);

        gc.gridx = 0; gc.gridy = 1;
        form.add(new JLabel("Password:"), gc);
        gc.gridx = 1;
        form.add(passwordField, gc);

        JButton loginBtn = new JButton("Login");
        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);
        gc.gridx = 1; gc.gridy = 2;
        form.add(loginBtn, gc);

        root.add(form, BorderLayout.CENTER);

        messageLabel.setForeground(Color.RED);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(messageLabel, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Please enter username and password.");
            return;
        }
        try {
            User user = userDAO.login(username, password);
            if (user == null) {
                messageLabel.setText("Invalid username or password.");
                return;
            }
            dispose();
            DashboardFactory.create(user).setVisible(true);
        } catch (SQLException ex) {
            messageLabel.setText("Database error. Is MySQL running?");
        }
    }
}
