package edu.neu.info5100.model;

public class SchoolAdmin extends User implements Administrator {
    public SchoolAdmin(int id, String username, String password,
                       String fullName, String email, int enterpriseId) {
        super(id, username, password, fullName, email, enterpriseId);
    }
    @Override public Role getRole() { return Role.SCHOOL_ADMIN; }
    @Override public String getDashboardTitle() { return "School Admin Console"; }
    @Override public boolean canManageUsers() { return true; }
}
