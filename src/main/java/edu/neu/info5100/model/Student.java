package edu.neu.info5100.model;

public class Student extends User {
    public Student(int id, String username, String password,
                   String fullName, String email, int enterpriseId) {
        super(id, username, password, fullName, email, enterpriseId);
    }
    @Override public Role getRole() { return Role.STUDENT; }
    @Override public String getDashboardTitle() { return "Student Portal"; }
}
