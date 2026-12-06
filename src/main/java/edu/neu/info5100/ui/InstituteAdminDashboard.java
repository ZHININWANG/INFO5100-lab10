package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;

public class InstituteAdminDashboard extends BaseDashboardFrame {
    public InstituteAdminDashboard(User user) { super(user); }

    @Override
    protected JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Courses", new CourseManagementPanel(user));
        tabs.addTab("Manage Instructors", placeholder("Instructor accounts"));
        tabs.addTab("School Requests", placeholder("Seat requests from the school"));
        return tabs;
    }
}
