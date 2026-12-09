package edu.neu.info5100.ui;

import edu.neu.info5100.dao.CertificateDAO;
import edu.neu.info5100.dao.CourseDAO;
import edu.neu.info5100.dao.UserDAO;
import edu.neu.info5100.dao.WorkRequestDAO;
import edu.neu.info5100.model.Course;
import edu.neu.info5100.model.RequestStatus;
import edu.neu.info5100.model.RequestTypes;
import edu.neu.info5100.model.User;
import edu.neu.info5100.model.WorkRequest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/** School admin: review results from the institute and issue certificates. */
public class SchoolResultPanel extends JPanel {
    private final User user;
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final CertificateDAO certificateDAO = new CertificateDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Student", "Course", "Status", "Result"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public SchoolResultPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton issueBtn = new JButton("Issue Certificate");
        JButton declineBtn = new JButton("Decline");
        JButton refreshBtn = new JButton("Refresh");
        issueBtn.addActionListener(e -> issue());
        declineBtn.addActionListener(e -> decline());
        refreshBtn.addActionListener(e -> refresh());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.add(issueBtn);
        bottom.add(declineBtn);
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
                if (!RequestTypes.RESULT_SUBMISSION.equals(r.getRequestType())) continue;
                User student = r.getStudentId() > 0 ? userDAO.findById(r.getStudentId()) : null;
                model.addRow(new Object[]{r.getId(),
                        student == null ? "?" : student.getFullName(),
                        titles.get(r.getCourseId()), r.getStatus(), r.getMessage()});
            }
        } catch (SQLException ex) {
            showError("Could not load results: " + ex.getMessage());
        }
    }

    private WorkRequest selectedPending() throws SQLException {
        int row = table.getSelectedRow();
        if (row < 0) { showError("Select a result first."); return null; }
        WorkRequest r = requestDAO.findById((int) model.getValueAt(row, 0));
        if (r == null || r.getStatus() != RequestStatus.PENDING) {
            showError("This result was already processed.");
            return null;
        }
        return r;
    }

    private void issue() {
        try {
            WorkRequest r = selectedPending();
            if (r == null) return;
            if (r.getMessage() == null || !r.getMessage().contains("PASS")) {
                showError("The student did not pass. You can only decline this result.");
                return;
            }
            if (certificateDAO.exists(r.getStudentId(), r.getCourseId())) {
                showError("A certificate was already issued for this student and course.");
                return;
            }
            certificateDAO.issue(r.getStudentId(), r.getCourseId(), user.getId());
            requestDAO.updateStatus(r.getId(), RequestStatus.COMPLETED);
            JOptionPane.showMessageDialog(this, "Certificate issued.");
            refresh();
        } catch (SQLException ex) {
            showError("Could not issue certificate: " + ex.getMessage());
        }
    }

    private void decline() {
        try {
            WorkRequest r = selectedPending();
            if (r == null) return;
            requestDAO.updateStatus(r.getId(), RequestStatus.REJECTED);
            refresh();
        } catch (SQLException ex) {
            showError("Could not decline result: " + ex.getMessage());
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
