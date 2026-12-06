package edu.neu.info5100.ui;

import edu.neu.info5100.model.User;

import javax.swing.JFrame;

public class DashboardFactory {
    public static JFrame create(User user) {
        switch (user.getRole()) {
            case STUDENT:
                return new StudentDashboard(user);
            case SCHOOL_ADMIN:
                return new SchoolAdminDashboard(user);
            case INSTRUCTOR:
                return new InstructorDashboard(user);
            case INSTITUTE_ADMIN:
                return new InstituteAdminDashboard(user);
            default:
                throw new IllegalArgumentException("Unknown role: " + user.getRole());
        }
    }
}
