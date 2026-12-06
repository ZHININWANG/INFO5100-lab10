package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;

public class StudentDashboard extends BaseDashboardFrame {
    public StudentDashboard(User user) { super(user); }

    @Override
    protected JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Browse Courses", placeholder("Courses offered by the institute"));
        tabs.addTab("My Requests", placeholder("My certification requests"));
        tabs.addTab("My Certificates", placeholder("Certificates I have earned"));
        return tabs;
    }
}
