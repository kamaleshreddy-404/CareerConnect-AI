package com.careerconnect.service;

import com.careerconnect.dao.*;
import com.careerconnect.model.*;
import com.careerconnect.util.SecurityUtil;

import java.util.*;

public class AdminService {
    private final AdminDAO adminDAO = new AdminDAO();
    private final UserDAO userDAO = new UserDAO();
    private final RecruiterDAO recruiterDAO = new RecruiterDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    public Map<String, Integer> getPlatformStats() {
        return adminDAO.getPlatformStats();
    }

    public Map<String, Object> getDetailedAnalytics() {
        return adminDAO.getDetailedAnalytics();
    }

    public List<User> getAllUsers() { return userDAO.getAllUsers(); }
    public List<User> searchUsers(String keyword, String roleFilter) {
        List<User> all = userDAO.getAllUsers();
        String kw = keyword != null ? keyword.trim().toLowerCase() : "";
        String role = roleFilter != null ? roleFilter.trim().toUpperCase() : "ALL";
        List<User> filtered = new ArrayList<>();
        for (User u : all) {
            boolean matchesKw = kw.isEmpty()
                    || (u.getName() != null && u.getName().toLowerCase().contains(kw))
                    || (u.getEmail() != null && u.getEmail().toLowerCase().contains(kw));
            boolean matchesRole = "ALL".equals(role) || role.isEmpty() || role.equalsIgnoreCase(u.getRole());
            if (matchesKw && matchesRole) {
                filtered.add(u);
            }
        }
        return filtered;
    }
    public List<Recruiter> getAllRecruiters() { return recruiterDAO.getAllRecruiters(); }
    public List<AuditLog> getRecruiterVerificationHistory(int limit) { return adminDAO.getAuditLogsByActionPrefix("RECRUITER_", limit); }
    public List<Job> getAllJobs() { return jobDAO.getAllJobsAdmin(); }
    public List<Category> getAllCategories() { return categoryDAO.getAllCategories(); }
    public List<AuditLog> getAuditLogs(int limit) { return adminDAO.getAuditLogs(limit); }
    public List<ContactMessage> getContactMessages() { return adminDAO.getContactMessages(); }
    public Map<String, String> getSystemSettings() { return adminDAO.getSystemSettings(); }

    public boolean updateRecruiterStatus(int recruiterId, String status, int adminUserId, String ip) {
        boolean ok = recruiterDAO.updateRecruiterStatus(recruiterId, status);
        if (ok) {
            adminDAO.logAudit(adminUserId, "RECRUITER_" + status, "RECRUITER", recruiterId, "Updated recruiter verification to " + status, ip);
            for (Recruiter r : recruiterDAO.getAllRecruiters()) {
                if (r.getId() == recruiterId) {
                    notificationDAO.createNotification(r.getUserId(), "Recruiter Verification Update",
                            "Your recruiter account verification status is now: " + status);
                    break;
                }
            }
        }
        return ok;
    }

    public boolean updateJobStatus(int jobId, String status, int adminUserId, String ip) {
        boolean ok = jobDAO.updateJobStatus(jobId, status);
        if (ok) {
            adminDAO.logAudit(adminUserId, "JOB_MODERATED_" + status, "JOB", jobId, "Admin changed job status to " + status, ip);
        }
        return ok;
    }

    public List<String> getSuspiciousJobReasons(Job job) {
        List<String> reasons = new ArrayList<>();
        if (job == null) return reasons;
        String combined = ((job.getTitle() != null ? job.getTitle() : "") + " " +
                (job.getDescription() != null ? job.getDescription() : "") + " " +
                (job.getRequirements() != null ? job.getRequirements() : "") + " " +
                (job.getSalaryRange() != null ? job.getSalaryRange() : "")).toLowerCase();
        if (combined.contains("pay fee") || combined.contains("registration fee") || combined.contains("security deposit") || combined.contains("processing fee")) {
            reasons.add("Requests upfront fee/deposit");
        }
        if (combined.contains("telegram") || combined.contains("whatsapp only") || combined.contains("dm on whatsapp")) {
            reasons.add("External messaging-only contact");
        }
        if (combined.contains("crypto") || combined.contains("bitcoin") || combined.contains("earn daily") || combined.contains("guaranteed 100%")) {
            reasons.add("Unrealistic earnings or crypto lure");
        }
        if (combined.contains("bit.ly") || combined.contains("tinyurl")) {
            reasons.add("Obfuscated external URL");
        }
        return reasons;
    }

    public boolean isSuspiciousJob(Job job) {
        return !getSuspiciousJobReasons(job).isEmpty();
    }

    public boolean toggleUserActive(int targetUserId, boolean active, int adminUserId, String ip) {
        if (targetUserId == adminUserId && !active) return false;
        boolean ok = userDAO.setUserActiveStatus(targetUserId, active);
        if (ok) {
            adminDAO.logAudit(adminUserId, active ? "USER_ACTIVATED" : "USER_DEACTIVATED", "USER", targetUserId,
                    "Admin set active=" + active + " for user #" + targetUserId, ip);
        }
        return ok;
    }

    public boolean addCategory(Category cat, int adminUserId, String ip) {
        boolean ok = categoryDAO.addCategory(cat);
        if (ok) {
            adminDAO.logAudit(adminUserId, "CATEGORY_ADDED", "CATEGORY", cat.getId(), "Added category: " + cat.getName(), ip);
        }
        return ok;
    }

    public boolean updateCategory(Category cat, int adminUserId, String ip) {
        boolean ok = categoryDAO.updateCategory(cat);
        if (ok) {
            adminDAO.logAudit(adminUserId, "CATEGORY_UPDATED", "CATEGORY", cat.getId(), "Updated category: " + cat.getName(), ip);
        }
        return ok;
    }

    public int countJobsInCategory(int catId) {
        return categoryDAO.countJobsInCategory(catId);
    }

    public boolean deleteCategory(int catId, int adminUserId, String ip) {
        if (categoryDAO.countJobsInCategory(catId) > 0) {
            return false;
        }
        boolean ok = categoryDAO.deleteCategory(catId);
        if (ok) {
            adminDAO.logAudit(adminUserId, "CATEGORY_DELETED", "CATEGORY", catId, "Deleted category #" + catId, ip);
        }
        return ok;
    }

    public boolean submitContactMessage(ContactMessage msg, String ip) {
        boolean ok = adminDAO.createContactMessage(msg);
        if (ok) {
            adminDAO.logAudit(msg.getUserId(), "CONTACT_SUBMITTED", "CONTACT", msg.getId(), "Feedback submitted: " + msg.getSubject(), ip);
        }
        return ok;
    }

    public boolean replyContactMessage(int msgId, String status, String reply, int adminUserId, String ip) {
        ContactMessage existing = adminDAO.getContactMessageById(msgId);
        boolean ok = adminDAO.replyContactMessage(msgId, status, reply);
        if (ok) {
            if (existing != null && existing.getUserId() != null) {
                notificationDAO.createNotification(existing.getUserId(),
                        "Support Reply: " + existing.getSubject(),
                        "Admin response (" + status + "): " + reply);
            }
            adminDAO.logAudit(adminUserId, "CONTACT_REPLIED", "CONTACT", msgId, "Admin marked feedback #" + msgId + " as " + status, ip);
        }
        return ok;
    }

    public boolean updateSetting(String key, String value, int adminUserId, String ip) {
        boolean ok = adminDAO.updateSystemSetting(key, value);
        if (ok) {
            adminDAO.logAudit(adminUserId, "SETTING_UPDATED", "SYSTEM_SETTING", null, key + " = " + value, ip);
        }
        return ok;
    }

    public String exportPlatformReportCsv(String reportType) {
        StringBuilder sb = new StringBuilder();
        if ("users".equalsIgnoreCase(reportType)) {
            sb.append("ID,Name,Email,Role,Phone,Active,CreatedAt\n");
            for (User u : userDAO.getAllUsers()) {
                sb.append(u.getId()).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(u.getName())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(u.getEmail())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(u.getRole())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(u.getPhone())).append(',')
                  .append(u.isActive()).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(u.getCreatedAt() != null ? u.getCreatedAt().toString() : ""))
                  .append('\n');
            }
        } else if ("jobs".equalsIgnoreCase(reportType)) {
            sb.append("ID,Title,Company,Category,Location,Type,Salary,Status,Applicants\n");
            for (Job j : jobDAO.getAllJobsAdmin()) {
                sb.append(j.getId()).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getTitle())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getCompanyName())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getCategoryName())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getLocation())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getJobType())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getSalaryRange())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(j.getStatus())).append(',')
                  .append(j.getApplicantCount())
                  .append('\n');
            }
        } else {
            sb.append("ApplicationID,JobTitle,Company,Candidate,Email,AI_Score,Status,AppliedAt\n");
            for (Application a : applicationDAO.getAllApplicationsAdmin()) {
                sb.append(a.getId()).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getJobTitle())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getCompanyName())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getApplicantName())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getApplicantEmail())).append(',')
                  .append(a.getAiScore()).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getStatus())).append(',')
                  .append(SecurityUtil.sanitizeCsvCell(a.getAppliedAt() != null ? a.getAppliedAt().toString() : ""))
                  .append('\n');
            }
        }
        return sb.toString();
    }
}
