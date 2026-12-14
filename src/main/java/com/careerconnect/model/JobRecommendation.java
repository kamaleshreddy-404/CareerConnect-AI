package com.careerconnect.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

public class JobRecommendation implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int userId;
    private int jobId;
    private int matchPercentage;
    private String matchedSkills;
    private String missingSkills;
    private String explanation;
    private Timestamp recommendedAt;
    private Job job;
    private List<String> matchedSkillList;
    private List<String> missingSkillList;

    public JobRecommendation() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }
    public int getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(int matchPercentage) { this.matchPercentage = matchPercentage; }
    public String getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(String matchedSkills) { this.matchedSkills = matchedSkills; }
    public String getMissingSkills() { return missingSkills; }
    public void setMissingSkills(String missingSkills) { this.missingSkills = missingSkills; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public Timestamp getRecommendedAt() { return recommendedAt; }
    public void setRecommendedAt(Timestamp recommendedAt) { this.recommendedAt = recommendedAt; }
    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }
    public List<String> getMatchedSkillList() { return matchedSkillList; }
    public void setMatchedSkillList(List<String> matchedSkillList) { this.matchedSkillList = matchedSkillList; }
    public List<String> getMissingSkillList() { return missingSkillList; }
    public void setMissingSkillList(List<String> missingSkillList) { this.missingSkillList = missingSkillList; }
}
