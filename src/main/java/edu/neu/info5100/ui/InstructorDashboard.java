package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.*;

public class InstructorDashboard extends BaseDashboardFrame {
    public InstructorDashboard(User user) { super(user); }

    @Override
    protected JComponent createContentPanel() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Assigned Classes", placeholder("Classes assigned to me"));
        tabs.addTab("Submit Results", placeholder("Submit student assessment results"));
        return tabs;
    }
}
