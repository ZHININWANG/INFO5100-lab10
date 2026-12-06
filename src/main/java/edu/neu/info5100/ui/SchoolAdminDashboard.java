package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;

public class SchoolAdminDashboard extends BaseDashboardFrame {
    public SchoolAdminDashboard(User user) { super(user); }

    @Override
    protected JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Students", placeholder("Student accounts"));
        tabs.addTab("Student Requests", placeholder("Certification requests from students"));
        tabs.addTab("Institute Requests", placeholder("Requests sent to the institute"));
        tabs.addTab("Issue Certificates", placeholder("Approve results and issue certificates"));
        return tabs;
    }
}
