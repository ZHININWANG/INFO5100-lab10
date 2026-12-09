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

/** School admin: review student applications and send seat requests to the institute. */
public class SchoolRequestPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Type", "Student", "Course", "Status", "Message"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public SchoolRequestPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton approveBtn = new JButton("Approve & Request Seat");
        JButton rejectBtn = new JButton("Reject");
        JButton refreshBtn = new JButton("Refresh");
        approveBtn.addActionListener(e -> approve());
        rejectBtn.addActionListener(e -> reject());
        refreshBtn.addActionListener(e -> refresh());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(approveBtn);
        bottom.add(rejectBtn);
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
                if (!RequestTypes.CERTIFICATION_APPLICATION.equals(r.getRequestType())) continue;
                User student = userDAO.findById(r.getSenderId());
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

    private void approve() {
        try {
            WorkRequest r = selectedPending();
            if (r == null) return;

            Course course = null;
            for (Course c : courseDAO.listAll()) {
                if (c.getId() == r.getCourseId()) { course = c; break; }
            }
            if (course == null) { showError("Course not found."); return; }

            // Cross-enterprise: the seat request goes to the institute that offers the course
            User instituteAdmin = null;
            for (User u : userDAO.listByRole(Role.INSTITUTE_ADMIN)) {
                if (u.getEnterpriseId() == course.getEnterpriseId()) { instituteAdmin = u; break; }
            }
            if (instituteAdmin == null) { showError("No institute administrator found."); return; }

            requestDAO.updateStatus(r.getId(), RequestStatus.APPROVED);
            requestDAO.create(RequestTypes.SEAT_REQUEST, user.getId(),
                    instituteAdmin.getId(), course.getId(), r.getStudentId(),
                    "Seat needed for student request #" + r.getId());
            JOptionPane.showMessageDialog(this,
                    "Approved. A seat request was sent to " + instituteAdmin.getFullName() + ".");
            refresh();
        } catch (SQLException ex) {
            showError("Could not approve request: " + ex.getMessage());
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

    

