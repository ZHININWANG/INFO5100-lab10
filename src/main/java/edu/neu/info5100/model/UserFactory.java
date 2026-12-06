package edu.neu.info5100.model;

public class UserFactory {
    public static User create(int id, String username, String password,
                              String fullName, String email,
                              Role role, int enterpriseId) {
        switch (role) {
            case STUDENT:
                return new Student(id, username, password, fullName, email, enterpriseId);
            case SCHOOL_ADMIN:
                return new SchoolAdmin(id, username, password, fullName, email, enterpriseId);
            case INSTRUCTOR:
                return new Instructor(id, username, password, fullName, email, enterpriseId);
            case INSTITUTE_ADMIN:
                return new InstituteAdmin(id, username, password, fullName, email, enterpriseId);
            default:
                throw new IllegalArgumentException("Unknown role: " + role);
        }
    }
}
