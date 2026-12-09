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

/** Institute admin: handle seat requests from the school and assign an instructor. */
public class InstituteRequestPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final JComboBox<User> instructorBox = new JComboBox<>();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Student", "Course", "Status", "Message"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public InstituteRequestPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton assignBtn = new JButton("Approve & Assign Instructor");
        JButton rejectBtn = new JButton("Reject");
        JButton refreshBtn = new JButton("Refresh");
        assignBtn.addActionListener(e -> assign());
        rejectBtn.addActionListener(e -> reject());
        refreshBtn.addActionListener(e -> refresh());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(new JLabel("Instructor:"));
        bottom.add(instructorBox);
        bottom.add(assignBtn);
        bottom.add(rejectBtn);
        bottom.add(refreshBtn);
        add(bottom, BorderLayout.SOUTH);

        loadInstructors();
        refresh();
    }

    private void loadInstructors() {
        try {
            instructorBox.removeAllItems();
            for (User u : userDAO.listByRole(Role.INSTRUCTOR)) {
                if (u.getEnterpriseId() == user.getEnterpriseId()) instructorBox.addItem(u);
            }
        } catch (SQLException ex) {
            showError("Could not load instructors: " + ex.getMessage());
        }
    }

    private void refresh() {
        try {
            model.setRowCount(0);
            Map<Integer, String> titles = new HashMap<>();
            for (Course c : courseDAO.listAll()) titles.put(c.getId(), c.getTitle());
            for (WorkRequest r : requestDAO.listByReceiver(user.getId())) {
                if (!RequestTypes.SEAT_REQUEST.equals(r.getRequestType())) continue;
                User student = r.getStudentId() > 0 ? userDAO.findById(r.getStudentId()) : null;
                model.addRow(new Object[]{r.getId(), r.getRequestType(),
                        student == null ? "?" : student.getFullName(),
                        titles.get(r.getCourseId()), r.getStatus(), r.getMessage()});
            }
        } catch (SQLException ex) {
            showError("Could not load requests: " + ex.getMessage());
        }
    }

    private WorkRequest selectedPending() throws SQLException {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a request first."); return null; }
        WorkRequest r = requestDAO.findById((int) model.getValueAt(row, 0));
        if (r == null || r.getStatus() != RequestStatus.PENDING) {
            showError("Only pending requests can be processed.");
            return null;
        }
        return r;
    }

    private void assign() {
        try {
            WorkRequest r = selectedPending();
            if (r == null) return;
            User instructor = (User) instructorBox.getSelectedItem();
            if (instructor == null) { showError("Select an instructor first."); return; }

            requestDAO.updateStatus(r.getId(), RequestStatus.APPROVED);
            requestDAO.create(RequestTypes.CLASS_ASSIGNMENT, user.getId(),
                    instructor.getId(), r.getCourseId(), r.getStudentId(),
                    "Please run the class for seat request #" + r.getId());
            JOptionPane.showMessageDialog(this,
                    "Approved. Class assigned to " + instructor.getFullName() + ".");
            refresh();
        } catch (SQLException ex) {
            showError("Could not assign instructor: " + ex.getMessage());
        }
    }

    private void reject() {
        try {
            WorkRequest r = selectedPending();
            if (r == null) return;
            requestDAO.updateStatus(r.getId(), RequestStatus.REJECTED);
            refresh();
        } catch (SQLException ex) {
            showError("Could not reject request: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
