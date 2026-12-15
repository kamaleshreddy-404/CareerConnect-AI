package com.careerconnect.service;

import com.careerconnect.dao.*;
import com.careerconnect.model.*;
import com.careerconnect.util.SecurityUtil;

import java.sql.Timestamp;
import java.util.*;

public class RecruiterService {
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final InterviewDAO interviewDAO = new InterviewDAO();
    private final UserDAO userDAO = new UserDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public static final List<String> WORKFLOW_STATUSES = Arrays.asList(
            "APPLIED", "UNDER_REVIEW", "SHORTLISTED", "INTERVIEW_SCHEDULED", "SELECTED", "ACCEPTED", "REJECTED", "OFFER_RELEASED"
    );

    public Company getCompany(int companyId) {
        return companyDAO.getCompanyById(companyId);
    }

    public boolean updateCompany(Company company, int actorUserId, String clientIp) {
        boolean ok = companyDAO.updateCompany(company);
        if (ok) {
            adminDAO.logAudit(actorUserId, "COMPANY_UPDATED", "COMPANY", company.getId(), "Updated company: " + company.getName(), clientIp);
        }
        return ok;
    }

    public List<Application> getApplicants(int recruiterId) {
        return applicationDAO.getApplicationsByRecruiter(recruiterId);
    }

    public List<Job> getMyJobs(int recruiterId) {
        return jobDAO.getJobsByRecruiter(recruiterId);
    }

    public List<Interview> getMyInterviews(int recruiterId) {
        return interviewDAO.getInterviewsByRecruiter(recruiterId);
    }

    public boolean updateApplicationStatus(int applicationId, String status, String notes, int actorUserId, String clientIp) {
        return updateApplicationStatusForRecruiter(0, applicationId, status, notes, actorUserId, clientIp);
    }

    public boolean updateApplicationStatusForRecruiter(int recruiterId, int applicationId, String status, String notes, int actorUserId, String clientIp) {
        if (!WORKFLOW_STATUSES.contains(status)) {
            return false;
        }
        Application app = applicationDAO.getApplicationById(applicationId);
        if (app == null) return false;
        if (recruiterId > 0) {
            Job job = jobDAO.getJobById(app.getJobId());
            if (job == null || job.getRecruiterId() != recruiterId) return false;
        }

        boolean ok = applicationDAO.updateApplicationStatusWithNotes(applicationId, status, notes);
        if (ok) {
            String jobTitle = app.getJobTitle() != null ? app.getJobTitle() : "Job #" + app.getJobId();
            String msg = "Your application for '" + jobTitle + "' has moved to: " + status.replace("_", " ");
            if (notes != null && !notes.isBlank()) {
                msg += " — Note: " + notes;
            }
            notificationDAO.createNotification(app.getUserId(), "Application Update: " + status.replace("_", " "), msg);
            adminDAO.logAudit(actorUserId, "APPLICATION_STATUS_UPDATED", "APPLICATION", applicationId,
                    "Updated status to " + status + " for user #" + app.getUserId(), clientIp);
        }
        return ok;
    }

    public boolean scheduleInterview(Interview interview, int actorUserId, String clientIp) {
        Application app = applicationDAO.getApplicationById(interview.getApplicationId());
        if (app == null) return false;
        if (interview.getRecruiterId() > 0) {
            Job job = jobDAO.getJobById(app.getJobId());
            if (job == null || job.getRecruiterId() != interview.getRecruiterId()) return false;
        }

        interview.setJobId(app.getJobId());
        interview.setCandidateId(app.getUserId());
        boolean ok = interviewDAO.scheduleInterview(interview);
        if (ok) {
            applicationDAO.updateApplicationStatus(app.getId(), "INTERVIEW_SCHEDULED");
            String jobTitle = app.getJobTitle() != null ? app.getJobTitle() : "Opening #" + app.getJobId();
            notificationDAO.createNotification(app.getUserId(), "Interview Scheduled",
                    "An interview (" + interview.getMode() + ") has been scheduled for " + jobTitle + " on " + interview.getScheduledAt());
            adminDAO.logAudit(actorUserId, "INTERVIEW_SCHEDULED", "INTERVIEW", interview.getId(),
                    "Scheduled interview for application #" + app.getId(), clientIp);
        }
        return ok;
    }

    public boolean updateInterviewStatusOrReschedule(int interviewId, int recruiterId, Timestamp scheduledAt, String mode, String meetingLink, String location, String status, String notes, int actorUserId, String clientIp) {
        Interview existing = interviewDAO.getInterviewById(interviewId);
        if (existing == null || existing.getRecruiterId() != recruiterId) return false;
        Timestamp targetTs = scheduledAt != null ? scheduledAt : existing.getScheduledAt();
        String targetMode = (mode != null && !mode.isBlank()) ? mode : existing.getMode();
        String targetLink = meetingLink != null ? meetingLink : existing.getMeetingLink();
        String targetLoc = location != null ? location : existing.getLocation();
        String targetStatus = (status != null && !status.isBlank()) ? status : existing.getStatus();
        String targetNotes = notes != null ? notes : existing.getNotes();

        boolean ok = interviewDAO.updateInterview(interviewId, targetTs, targetMode, targetLink, targetLoc, targetStatus, targetNotes);
        if (ok) {
            notificationDAO.createNotification(existing.getCandidateId(), "Interview Update: " + targetStatus,
                    "Your interview status is now " + targetStatus + " (" + targetTs + ").");
            adminDAO.logAudit(actorUserId, "INTERVIEW_" + targetStatus, "INTERVIEW", interviewId,
                    "Recruiter updated interview #" + interviewId + " -> " + targetStatus, clientIp);
        }
        return ok;
    }

    public boolean submitInterviewFeedback(InterviewFeedback fb, int actorUserId, String clientIp) {
        Interview existing = interviewDAO.getInterviewById(fb.getInterviewId());
        if (existing != null && fb.getRecruiterId() > 0 && existing.getRecruiterId() != fb.getRecruiterId()) {
            return false;
        }
        boolean ok = interviewDAO.addInterviewFeedback(fb);
        if (ok) {
            adminDAO.logAudit(actorUserId, "INTERVIEW_FEEDBACK_SUBMITTED", "INTERVIEW", fb.getInterviewId(),
                    "Feedback recommendation=" + fb.getRecommendation() + ", rating=" + fb.getRating(), clientIp);
        }
        return ok;
    }

    public boolean canViewCandidate(int recruiterId, int candidateUserId) {
        for (Application a : applicationDAO.getApplicationsByRecruiter(recruiterId)) {
            if (a.getUserId() == candidateUserId) return true;
        }
        return false;
    }

    public Map<String, Object> getCandidateFullView(int candidateUserId) {
        Map<String, Object> profile = new LinkedHashMap<>();
        User raw = userDAO.getUserById(candidateUserId);
        if (raw != null) {
            User safeUser = new User();
            safeUser.setId(raw.getId());
            safeUser.setName(raw.getName());
            safeUser.setEmail(raw.getEmail());
            safeUser.setPhone(raw.getPhone());
            safeUser.setRole(raw.getRole());
            safeUser.setBio(raw.getBio());
            safeUser.setHeadline(raw.getHeadline());
            safeUser.setLocation(raw.getLocation());
            safeUser.setLinkedinUrl(raw.getLinkedinUrl());
            safeUser.setGithubUrl(raw.getGithubUrl());
            safeUser.setProfilePic(raw.getProfilePic());
            profile.put("user", safeUser);
        } else {
            profile.put("user", null);
        }
        profile.put("skills", userDAO.getUserSkills(candidateUserId));
        profile.put("education", userDAO.getUserEducation(candidateUserId));
        profile.put("experience", userDAO.getUserExperience(candidateUserId));
        profile.put("projects", userDAO.getUserProjects(candidateUserId));
        profile.put("certifications", userDAO.getUserCertifications(candidateUserId));
        return profile;
    }

    public Map<String, Object> getRecruiterAnalytics(int recruiterId) {
        List<Job> jobs = jobDAO.getJobsByRecruiter(recruiterId);
        List<Application> apps = applicationDAO.getApplicationsByRecruiter(recruiterId);

        int activeJobs = 0;
        int closedJobs = 0;
        for (Job j : jobs) {
            if ("ACTIVE".equalsIgnoreCase(j.getStatus())) activeJobs++;
            else if ("CLOSED".equalsIgnoreCase(j.getStatus())) closedJobs++;
        }

        int totalScore = 0;
        Map<String, Integer> statusBreakdown = new LinkedHashMap<>();
        for (Application a : apps) {
            totalScore += a.getAiScore();
            statusBreakdown.merge(a.getStatus() != null ? a.getStatus() : "APPLIED", 1, Integer::sum);
        }
        int avgScore = apps.isEmpty() ? 0 : Math.round((float) totalScore / apps.size());

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalJobs", jobs.size());
        stats.put("activeJobs", activeJobs);
        stats.put("closedJobs", closedJobs);
        stats.put("totalApplicants", apps.size());
        stats.put("avgAtsScore", avgScore);
        stats.put("statusBreakdown", statusBreakdown);
        return stats;
    }

    public String exportApplicantsCsv(int recruiterId) {
        List<Application> apps = applicationDAO.getApplicationsByRecruiter(recruiterId);
        StringBuilder sb = new StringBuilder();
        sb.append("ApplicationID,CandidateName,Email,Phone,JobTitle,ATS_Score,Status,ResumeFile,AppliedAt\n");
        for (Application a : apps) {
            sb.append(a.getId()).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getApplicantName())).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getApplicantEmail())).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getApplicantPhone())).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getJobTitle())).append(',')
              .append(a.getAiScore()).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getStatus())).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getResumePath())).append(',')
              .append(SecurityUtil.sanitizeCsvCell(a.getAppliedAt() != null ? a.getAppliedAt().toString() : ""))
              .append('\n');
        }
        return sb.toString();
    }
}
