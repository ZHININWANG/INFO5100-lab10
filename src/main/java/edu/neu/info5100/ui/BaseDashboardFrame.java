package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;
import java.awt.*;

public abstract class BaseDashboardFrame extends JFrame {
    protected final User user;

    protected BaseDashboardFrame(User user) {
        super(user.getDashboardTitle());
        this.user = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        JLabel title = new JLabel(user.getDashboardTitle()
                + "  |  Welcome, " + user.getFullName());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        header.add(title, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(createContentPanel(), BorderLayout.CENTER);
    }

    protected abstract JComponent createContentPanel();

    protected JPanel placeholder(String text) {
        JPanel p = new JPanel(new GridBagLayout());
        p.add(new JLabel(text));
        return p;
    }
}
