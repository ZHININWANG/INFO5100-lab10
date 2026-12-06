package edu.neu.info5100.model;

public abstract class User {
    private final int id;
    private final String username;
    private String password;
    private String fullName;
    private String email;
    private final int enterpriseId;

    protected User(int id, String username, String password,
                   String fullName, String email, int enterpriseId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.enterpriseId = enterpriseId;
    }

    public abstract Role getRole();
    public abstract String getDashboardTitle();

    public boolean checkPassword(String input) { return password.equals(input); }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public void setPassword(String password) { this.password = password; }
    public int getEnterpriseId() { return enterpriseId; }

    @Override
    public String toString() { return fullName + " (" + getRole() + ")"; }
}
