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

/** Instructor: see assigned classes and submit assessment results to the student's school. */
public class InstructorRequestPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final JComboBox<String> resultBox = new JComboBox<>(new String[]{"PASS", "FAIL"});
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Student", "Course", "Status", "Message"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public InstructorRequestPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton submitBtn = new JButton("Submit Result to School");
        JButton refreshBtn = new JButton("Refresh");
        submitBtn.addActionListener(e -> submitResult());
        refreshBtn.addActionListener(e -> refresh());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Result:"));
        bottom.add(resultBox);
        bottom.add(submitBtn);
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            Map<Integer, String> titles = new HashMap<>();
            for (Course c : courseDAO.listAll()) titles.put(c.getId(), c.getTitle());
            for (WorkRequest r : requestDAO.listByReceiver(user.getId())) {
                if (!RequestTypes.CLASS_ASSIGNMENT.equals(r.getRequestType())) continue;
                User student = r.getStudentId() > 0 ? userDAO.findById(r.getStudentId()) : null;
                model.addRow(new Object[]{r.getId(), r.getRequestType(),
                        student == null ? "?" : student.getFullName(),
                        titles.get(r.getCourseId()), r.getStatus(), r.getMessage()});
            }
        } catch (SQLException ex) {
            showError("Could not load assignments: " + ex.getMessage());
        }
    }

    private void submitResult() {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a class assignment first."); return; }
        try {
            WorkRequest r = requestDAO.findById((int) model.getValueAt(row, 0));
            if (r == null || r.getStatus() != RequestStatus.PENDING) {
                showError("Results were already submitted for this assignment.");
                return;
            }
            User student = userDAO.findById(r.getStudentId());
            if (student == null) { showError("Student not found."); return; }

            // Cross-enterprise: result goes to the admin of the student's school
            User schoolAdmin = null;
            for (User u : userDAO.listByRole(Role.SCHOOL_ADMIN)) {
                if (u.getEnterpriseId() == student.getEnterpriseId()) { schoolAdmin = u; break; }
            }
            if (schoolAdmin == null) { showError("No school administrator found."); return; }

            String result = (String) resultBox.getSelectedItem();
            requestDAO.updateStatus(r.getId(), RequestStatus.COMPLETED);
            requestDAO.create(RequestTypes.RESULT_SUBMISSION, user.getId(),
                    schoolAdmin.getId(), r.getCourseId(), r.getStudentId(),
                    "Result: " + result + " (class assignment #" + r.getId() + ")");
            JOptionPane.showMessageDialog(this,
                    "Result submitted to " + schoolAdmin.getFullName() + ".");
            refresh();
        } catch (SQLException ex) {
            showError("Could not submit result: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
