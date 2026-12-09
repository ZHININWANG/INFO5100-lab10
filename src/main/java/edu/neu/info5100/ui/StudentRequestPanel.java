package edu.neu.info5100.ui;

import edu.neu.info5100.dao.CourseDAO;
import edu.neu.info5100.dao.UserDAO;
import edu.neu.info5100.dao.WorkRequestDAO;
import edu.neu.info5100.model.Course;
import edu.neu.info5100.model.RequestStatus;
import edu.neu.info5100.model.RequestTypes;
import edu.neu.info5100.model.Role;
import edu.neu.info5100.model.User;
import edu.neu.info5100.model.WorkRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class StudentRequestPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final JComboBox<Course> courseBox = new JComboBox<>();
    private final JTextField messageField = new JTextField(25);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Course", "Status", "Message", "Created"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public StudentRequestPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Course:"));
        top.add(courseBox);
        top.add(new JLabel("Message:"));
        top.add(messageField);
        JButton applyBtn = new JButton("Apply for Certification");
        applyBtn.addActionListener(e -> apply());
        top.add(applyBtn);
        add(top, BorderLayout.NORTH);

        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);

        loadCourses();
        refresh();
    }

    private void loadCourses() {
        try {
            courseBox.removeAllItems();
            for (Course c : courseDAO.listAll()) courseBox.addItem(c);
        } catch (SQLException ex) {
            showError("Could not load courses: " + ex.getMessage());
        }
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            Map<Integer, String> titles = new HashMap<>();
            for (Course c : courseDAO.listAll()) titles.put(c.getId(), c.getTitle());
            for (WorkRequest r : requestDAO.listBySender(user.getId())) {
                model.addRow(new Object[]{r.getId(), r.getRequestType(),
                        titles.get(r.getCourseId()), r.getStatus(), r.getMessage(),
                        r.getCreatedAt() == null ? "" : r.getCreatedAt().toString().replace('T', ' ')});
            }
        } catch (SQLException ex) {
            showError("Could not load requests: " + ex.getMessage());
        }
    }

    private void apply() {
        Course course = (Course) courseBox.getSelectedItem();
        if (course == null) { showError("Select a course first."); return; }
        try {
            // Route the request to the school admin of the student's own school
            User admin = null;
            for (User u : userDAO.listByRole(Role.SCHOOL_ADMIN)) {
                if (u.getEnterpriseId() == user.getEnterpriseId()) { admin = u; break; }
            }
            if (admin == null) { showError("No school administrator found."); return; }

            // Prevent duplicate applications for the same course
            for (WorkRequest r : requestDAO.listBySender(user.getId())) {
                if (r.getCourseId() == course.getId()
                        && RequestTypes.CERTIFICATION_APPLICATION.equals(r.getRequestType())
                        && r.getStatus() != RequestStatus.REJECTED) {
                    showError("You have already applied for this course.");
                    return;
                }
            }

         requestDAO.create(RequestTypes.CERTIFICATION_APPLICATION, user.getId(),
            admin.getId(), course.getId(), user.getId(), messageField.getText().trim());

            messageField.setText("");
            refresh();
        } catch (SQLException ex) {
            showError("Could not submit request: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
