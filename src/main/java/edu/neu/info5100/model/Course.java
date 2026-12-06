package edu.neu.info5100.model;

public class Course {
    private final int id;
    private String title;
    private String description;
    private int credits;
    private final int enterpriseId;

    public Course(int id, String title, String description, int credits, int enterpriseId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.credits = credits;
        this.enterpriseId = enterpriseId;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public int getEnterpriseId() { return enterpriseId; }

    @Override
    public String toString() { return title; }
}
