package com.careerconnect.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class InterviewFeedback implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int interviewId;
    private int recruiterId;
    private int rating;
    private int technicalScore;
    private int communicationScore;
    private String feedbackText;
    private String recommendation; // STRONG_HIRE, HIRE, HOLD, NO_HIRE
    private Timestamp createdAt;

    public InterviewFeedback() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getInterviewId() { return interviewId; }
    public void setInterviewId(int interviewId) { this.interviewId = interviewId; }
    public int getRecruiterId() { return recruiterId; }
    public void setRecruiterId(int recruiterId) { this.recruiterId = recruiterId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public int getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(int technicalScore) { this.technicalScore = technicalScore; }
    public int getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(int communicationScore) { this.communicationScore = communicationScore; }
    public String getFeedbackText() { return feedbackText; }
    public void setFeedbackText(String feedbackText) { this.feedbackText = feedbackText; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
