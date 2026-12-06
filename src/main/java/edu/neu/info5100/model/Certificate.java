package edu.neu.info5100.model;

import java.time.LocalDate;

public class Certificate {
    private final int id;
    private final int studentId;
    private final int courseId;
    private final int issuedBy;
    private final LocalDate issueDate;

    public Certificate(int id, int studentId, int courseId, int issuedBy, LocalDate issueDate) {
        this.id = id;
        this.studentId = studentId;
        this.courseId = courseId;
        this.issuedBy = issuedBy;
        this.issueDate = issueDate;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public int getCourseId() { return courseId; }
    public int getIssuedBy() { return issuedBy; }
    public LocalDate getIssueDate() { return issueDate; }
}
