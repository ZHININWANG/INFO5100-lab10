package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;

public class SchoolAdminDashboard extends BaseDashboardFrame {
    public SchoolAdminDashboard(User user) { super(user); }

    @Override
    protected JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Student Requests", new SchoolRequestPanel(user));
        tabs.addTab("Results & Certificates", new SchoolResultPanel(user));
        return tabs;
    }
}
