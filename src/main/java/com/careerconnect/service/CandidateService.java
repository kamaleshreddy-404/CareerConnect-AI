package com.careerconnect.service;

import com.careerconnect.dao.*;
import com.careerconnect.model.*;

import java.util.List;

public class CandidateService {
    private final UserDAO userDAO = new UserDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final SavedJobDAO savedJobDAO = new SavedJobDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final ResumeDAO resumeDAO = new ResumeDAO();
    private final InterviewDAO interviewDAO = new InterviewDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public User getProfile(int userId) {
        return userDAO.getUserById(userId);
    }

    public boolean updatePersonalProfile(User user, String clientIp) {
        boolean ok = userDAO.updateUser(user);
        if (ok) {
            adminDAO.logAudit(user.getId(), "PROFILE_UPDATED", "USER", user.getId(), "Updated candidate personal profile", clientIp);
        }
        return ok;
    }

    public List<Education> getEducation(int userId) { return userDAO.getUserEducation(userId); }
    public boolean addEducation(Education edu) { return userDAO.addEducation(edu); }
    public boolean deleteEducation(int id, int userId) { return userDAO.deleteEducation(id, userId); }

    public List<Experience> getExperience(int userId) { return userDAO.getUserExperience(userId); }
    public boolean addExperience(Experience exp) { return userDAO.addExperience(exp); }
    public boolean deleteExperience(int id, int userId) { return userDAO.deleteExperience(id, userId); }

    public List<String> getSkills(int userId) { return userDAO.getUserSkills(userId); }
    public boolean addSkill(int userId, String skillName) { return userDAO.addUserSkill(userId, skillName); }
    public boolean removeSkill(int userId, String skillName) { return userDAO.removeUserSkill(userId, skillName); }

    public List<Project> getProjects(int userId) { return userDAO.getUserProjects(userId); }
    public boolean addProject(Project p) { return userDAO.addProject(p); }
    public boolean deleteProject(int id, int userId) { return userDAO.deleteProject(id, userId); }

    public List<Certification> getCertifications(int userId) { return userDAO.getUserCertifications(userId); }
    public boolean addCertification(Certification c) { return userDAO.addCertification(c); }
    public boolean deleteCertification(int id, int userId) { return userDAO.deleteCertification(id, userId); }

    public List<Resume> getResumes(int userId) { return resumeDAO.getResumesByUser(userId); }
    public Resume getPrimaryResume(int userId) { return resumeDAO.getPrimaryResume(userId); }
    public boolean saveResume(Resume r) { return resumeDAO.saveResume(r); }
    public boolean setPrimaryResume(int resumeId, int userId) { return resumeDAO.setPrimaryResume(resumeId, userId); }
    public boolean deleteResume(int id, int userId) { return resumeDAO.deleteResume(id, userId); }

    public List<Application> getApplications(int userId) { return applicationDAO.getApplicationsByUser(userId); }
    public boolean hasApplied(int userId, int jobId) { return applicationDAO.hasUserApplied(userId, jobId); }

    public boolean withdrawApplication(int applicationId, int userId, String clientIp) {
        boolean ok = applicationDAO.withdrawApplication(applicationId, userId);
        if (ok) {
            adminDAO.logAudit(userId, "APPLICATION_WITHDRAWN", "APPLICATION", applicationId,
                    "Candidate withdrew application #" + applicationId, clientIp);
        }
        return ok;
    }

    public List<SavedJob> getSavedJobs(int userId) { return savedJobDAO.getSavedJobsByUser(userId); }
    public boolean isJobSaved(int userId, int jobId) { return savedJobDAO.isJobSaved(userId, jobId); }
    public boolean saveJob(int userId, int jobId) { return savedJobDAO.saveJob(userId, jobId); }
    public boolean removeSavedJob(int userId, int jobId) { return savedJobDAO.removeSavedJob(userId, jobId); }

    public List<Notification> getNotifications(int userId) { return notificationDAO.getNotificationsByUser(userId); }
    public int getUnreadNotificationCount(int userId) { return notificationDAO.getUnreadCount(userId); }
    public boolean markNotificationRead(int id) { return notificationDAO.markAsRead(id); }
    public boolean markNotificationRead(int id, int userId) { return notificationDAO.markAsRead(id, userId); }
    public boolean markAllNotificationsRead(int userId) { return notificationDAO.markAllAsRead(userId); }

    public List<Interview> getInterviews(int userId) { return interviewDAO.getInterviewsByCandidate(userId); }

    public String applyForJob(User user, int jobId, String coverLetter, String resumePath, String clientIp) {
        Job job = jobDAO.getJobById(jobId);
        if (job == null || !"ACTIVE".equalsIgnoreCase(job.getStatus())) {
            return "job_closed";
        }
        if (applicationDAO.hasUserApplied(user.getId(), jobId)) {
            return "already_applied";
        }

        if (resumePath == null || resumePath.trim().isEmpty()) {
            Resume primary = resumeDAO.getPrimaryResume(user.getId());
            if (primary != null && primary.getFileName() != null) {
                resumePath = primary.getFileName();
            } else {
                resumePath = user.getName().toLowerCase().replace(" ", "_") + "_resume.pdf";
            }
        }

        // Calculate genuine ATS match score from candidate skills + resume text vs job requirements
        AiCareerService aiService = new AiCareerService();
        int matchScore = aiService.calculateJobMatchScore(user.getId(), job);

        Application app = new Application();
        app.setJobId(jobId);
        app.setUserId(user.getId());
        app.setResumePath(resumePath);
        app.setCoverLetter(coverLetter);
        app.setStatus("APPLIED");
        app.setAiScore(matchScore);

        if (applicationDAO.applyForJob(app)) {
            notificationDAO.createNotification(user.getId(), "Application Submitted",
                    "Your application for " + job.getTitle() + " at " + job.getCompanyName() + " (Match: " + matchScore + "%) was submitted.");
            adminDAO.logAudit(user.getId(), "JOB_APPLIED", "APPLICATION", app.getId(),
                    "Applied to job #" + jobId + " (" + job.getTitle() + ")", clientIp);
            return "applied_success";
        }
        return "apply_error";
    }

    public int calculateProfileCompletion(int userId) {
        User u = userDAO.getUserById(userId);
        if (u == null) return 0;
        int score = 0;
        if (u.getName() != null && !u.getName().isBlank()) score += 10;
        if (u.getPhone() != null && !u.getPhone().isBlank()) score += 5;
        if (u.getBio() != null && !u.getBio().isBlank()) score += 10;
        if (u.getHeadline() != null && !u.getHeadline().isBlank()) score += 5;
        if (u.getLinkedinUrl() != null && !u.getLinkedinUrl().isBlank()) score += 5;
        if (u.getGithubUrl() != null && !u.getGithubUrl().isBlank()) score += 5;
        if (!userDAO.getUserEducation(userId).isEmpty()) score += 15;
        if (!userDAO.getUserSkills(userId).isEmpty()) score += 15;
        if (!userDAO.getUserProjects(userId).isEmpty()) score += 10;
        if (!userDAO.getUserExperience(userId).isEmpty()) score += 10;
        if (!userDAO.getUserCertifications(userId).isEmpty()) score += 5;
        if (!resumeDAO.getResumesByUser(userId).isEmpty()) score += 5;
        return Math.min(100, score);
    }
}
