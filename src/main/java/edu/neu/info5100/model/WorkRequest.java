package edu.neu.info5100.model;

import java.time.LocalDateTime;

public class WorkRequest {
    private final int id;
    private final String requestType;
    private final int senderId;
    private final int receiverId;
    private final int courseId;
    private int studentId;
    private RequestStatus status;
    private String message;
    private LocalDateTime createdAt;

    public WorkRequest(int id, String requestType, int senderId, int receiverId,
                       int courseId, RequestStatus status, String message,
                       LocalDateTime createdAt) {
        this.id = id;
        this.requestType = requestType;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.courseId = courseId;
        this.status = status;
        this.message = message;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public String getRequestType() { return requestType; }
    public int getSenderId() { return senderId; }
    public int getReceiverId() { return receiverId; }
    public int getCourseId() { return courseId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
