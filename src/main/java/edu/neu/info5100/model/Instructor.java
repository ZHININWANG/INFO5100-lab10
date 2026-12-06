package edu.neu.info5100.model;

public class Instructor extends User {
    public Instructor(int id, String username, String password,
                      String fullName, String email, int enterpriseId) {
        super(id, username, password, fullName, email, enterpriseId);
    }
    @Override public Role getRole() { return Role.INSTRUCTOR; }
    @Override public String getDashboardTitle() { return "Instructor Workspace"; }
}
