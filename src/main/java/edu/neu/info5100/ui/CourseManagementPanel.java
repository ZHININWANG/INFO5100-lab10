package edu.neu.info5100.ui;

import edu.neu.info5100.dao.CourseDAO;
import edu.neu.info5100.model.Course;
import edu.neu.info5100.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class CourseManagementPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Title", "Description", "Credits"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    private final JTextField titleField = new JTextField(15);
    private final JTextField descField = new JTextField(20);
    private final JTextField creditsField = new JTextField(4);

    public CourseManagementPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Title:"));
        form.add(titleField);
        form.add(new JLabel("Description:"));
        form.add(descField);
        form.add(new JLabel("Credits:"));
        form.add(creditsField);

        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        form.add(addBtn);
        form.add(updateBtn);
        form.add(deleteBtn);
        add(form, BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillFormFromSelection();
        });
        addBtn.addActionListener(e -> addCourse());
        updateBtn.addActionListener(e -> updateCourse());
        deleteBtn.addActionListener(e -> deleteCourse());

        refresh();
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            List<Course> courses = courseDAO.listByEnterprise(user.getEnterpriseId());
            for (Course c : courses) {
                model.addRow(new Object[]{c.getId(), c.getTitle(),
                        c.getDescription(), c.getCredits()});
            }
        } catch (SQLException ex) {
            showError("Could not load courses: " + ex.getMessage());
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        titleField.setText(String.valueOf(model.getValueAt(row, 1)));
        descField.setText(String.valueOf(model.getValueAt(row, 2)));
        creditsField.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void addCourse() {
        String title = titleField.getText().trim();
        Integer credits = parseCredits();
        if (!validate(title, credits)) return;
        try {
            courseDAO.create(title, descField.getText().trim(), credits,
                    user.getEnterpriseId());
            clearForm();
            refresh();
        } catch (SQLException ex) {
            showError("Could not add course: " + ex.getMessage());
        }
    }

    private void updateCourse() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a course first."); return; }
        String title = titleField.getText().trim();
        Integer credits = parseCredits();
        if (!validate(title, credits)) return;
        try {
            int id = (int) model.getValueAt(row, 0);
            courseDAO.update(id, title, descField.getText().trim(), credits);
            refresh();
        } catch (SQLException ex) {
            showError("Could not update course: " + ex.getMessage());
        }
    }

    private void deleteCourse() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a course first."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;
        try {
            courseDAO.delete((int) model.getValueAt(row, 0));
            clearForm();
            refresh();
        } catch (SQLException ex) {
            showError("Could not delete course (it may be used by a request): "
                    + ex.getMessage());
        }
    }

    private Integer parseCredits() {
        try {
            return Integer.parseInt(creditsField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Credits must be a number.");
            return null;
        }
    }

    private void clearForm() {
        titleField.setText("");
        descField.setText("");
        creditsField.setText("");
    }

        private boolean validate(String title, Integer credits) {
        if (credits == null) return false; // parseCredits already showed the error
        if (title.isEmpty()) { showError("Title is required."); return false; }
        if (credits < 1 || credits > 12) {
            showError("Credits must be between 1 and 12.");
            return false;
        }
        return true;
    }


    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
