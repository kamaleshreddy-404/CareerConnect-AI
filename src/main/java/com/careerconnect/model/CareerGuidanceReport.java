package com.careerconnect.model;

import java.io.Serializable;
import java.util.List;

public class CareerGuidanceReport implements Serializable {
    private static final long serialVersionUID = 1L;
    private String primaryTrack;
    private int suitabilityScore;
    private String analysisSource;
    private List<String> recommendedRoles;
    private List<String> skillsToLearn;
    private List<String> recommendedCertifications;
    private List<String> roadmapSteps;
    private String summary;

    public CareerGuidanceReport() {}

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
