package edu.neu.info5100.model;

public class InstituteAdmin extends User implements Administrator {
    public InstituteAdmin(int id, String username, String password,
                          String fullName, String email, int enterpriseId) {
        super(id, username, password, fullName, email, enterpriseId);
    }
    @Override public Role getRole() { return Role.INSTITUTE_ADMIN; }
    @Override public String getDashboardTitle() { return "Institute Admin Console"; }
    @Override public boolean canManageUsers() { return true; }
}
