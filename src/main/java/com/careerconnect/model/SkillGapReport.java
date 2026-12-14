package com.careerconnect.model;

import java.io.Serializable;
import java.sql.Timestamp;

public class SkillGapReport implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int userId;
    private String targetRole;
    private String existingSkills;
    private String matchedSkills;
    private String missingSkills;
    private int progressPercentage;
    private String roadmapJson;
    private Timestamp analyzedAt;

    public SkillGapReport() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getTargetRole() { return targetRole; }
    public void setTargetRole(String targetRole) { this.targetRole = targetRole; }
    public String getExistingSkills() { return existingSkills; }
    public void setExistingSkills(String existingSkills) { this.existingSkills = existingSkills; }
    public String getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(String matchedSkills) { this.matchedSkills = matchedSkills; }
    public String getMissingSkills() { return missingSkills; }
    public void setMissingSkills(String missingSkills) { this.missingSkills = missingSkills; }
    public int getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }
    public String getRoadmapJson() { return roadmapJson; }
    public void setRoadmapJson(String roadmapJson) { this.roadmapJson = roadmapJson; }
    public Timestamp getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(Timestamp analyzedAt) { this.analyzedAt = analyzedAt; }
}
