package com.careerconnect.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

public class CareerGuidanceReport implements Serializable {
    private static final long serialVersionUID = 1L;
    private int id;
    private int userId;
    private String education;
    private String skillsCsv;
    private String experienceLevel;
    private String preferredLocation;
    private String primaryTrack;
    private int suitabilityScore;
    private int progressPercentage;
    private String analysisSource;
    private List<String> recommendedRoles;
    private List<String> skillsToLearn;
    private List<String> recommendedCertifications;
    private List<String> learningResources;
    private List<String> roadmapSteps;
    private String summary;
    private Timestamp createdAt;

    public CareerGuidanceReport() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public String getSkillsCsv() { return skillsCsv; }
    public void setSkillsCsv(String skillsCsv) { this.skillsCsv = skillsCsv; }
    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }
    public String getPreferredLocation() { return preferredLocation; }
    public void setPreferredLocation(String preferredLocation) { this.preferredLocation = preferredLocation; }
    public int getProgressPercentage() { return progressPercentage; }
    public void setProgressPercentage(int progressPercentage) { this.progressPercentage = progressPercentage; }
    public List<String> getLearningResources() { return learningResources; }
    public void setLearningResources(List<String> learningResources) { this.learningResources = learningResources; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public String getPrimaryTrack() { return primaryTrack; }
    public void setPrimaryTrack(String primaryTrack) { this.primaryTrack = primaryTrack; }
    public int getSuitabilityScore() { return suitabilityScore; }
    public void setSuitabilityScore(int suitabilityScore) { this.suitabilityScore = suitabilityScore; }
    public String getAnalysisSource() { return analysisSource; }
    public void setAnalysisSource(String analysisSource) { this.analysisSource = analysisSource; }
    public List<String> getRecommendedRoles() { return recommendedRoles; }
    public void setRecommendedRoles(List<String> recommendedRoles) { this.recommendedRoles = recommendedRoles; }
    public List<String> getSkillsToLearn() { return skillsToLearn; }
    public void setSkillsToLearn(List<String> skillsToLearn) { this.skillsToLearn = skillsToLearn; }
    public List<String> getRecommendedCertifications() { return recommendedCertifications; }
    public void setRecommendedCertifications(List<String> recommendedCertifications) { this.recommendedCertifications = recommendedCertifications; }
    public List<String> getRoadmapSteps() { return roadmapSteps; }
    public void setRoadmapSteps(List<String> roadmapSteps) { this.roadmapSteps = roadmapSteps; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
