package com.careerconnect.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class ContactMessage implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private Integer userId;
    private String name;
    private String email;
    private String subject;
    private String message;
    private String status; // NEW, IN_PROGRESS, RESOLVED
    private String adminReply;
    private Timestamp createdAt;

    public ContactMessage() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getAdminReply() { return adminReply; }
    public void setAdminReply(String adminReply) { this.adminReply = adminReply; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
