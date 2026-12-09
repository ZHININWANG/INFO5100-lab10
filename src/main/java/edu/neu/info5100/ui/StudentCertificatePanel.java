package edu.neu.info5100.ui;

import edu.neu.info5100.dao.CertificateDAO;
import edu.neu.info5100.dao.CourseDAO;
import edu.neu.info5100.dao.UserDAO;
import edu.neu.info5100.model.Certificate;
import edu.neu.info5100.model.Course;
import edu.neu.info5100.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class StudentCertificatePanel extends JPanel {
    private final User user;
    private final CertificateDAO certificateDAO = new CertificateDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Certificate ID", "Course", "Issued By", "Issue Date"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public StudentCertificatePanel(User user) {
        this.user = user;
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
            Map<Integer, String> titles = new HashMap<>();
            for (Course c : courseDAO.listAll()) titles.put(c.getId(), c.getTitle());
            for (Certificate c : certificateDAO.listByStudent(user.getId())) {
                User issuer = userDAO.findById(c.getIssuedBy());
                model.addRow(new Object[]{c.getId(), titles.get(c.getCourseId()),
                        issuer == null ? "?" : issuer.getFullName(), c.getIssueDate()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load certificates: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
