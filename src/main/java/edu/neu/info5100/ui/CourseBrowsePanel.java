package edu.neu.info5100.ui;

import edu.neu.info5100.dao.CourseDAO;
import edu.neu.info5100.model.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public class CourseBrowsePanel extends JPanel {
    private final CourseDAO courseDAO = new CourseDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Description", "Credits"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public CourseBrowsePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            for (Course c : courseDAO.listAll()) {
                model.addRow(new Object[]{c.getId(), c.getTitle(),
                        c.getDescription(), c.getCredits()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load courses: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
