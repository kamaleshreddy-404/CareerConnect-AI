package com.careerconnect.service;

import com.careerconnect.dao.*;
import com.careerconnect.model.*;
import com.careerconnect.util.LoginRateLimiter;
import com.careerconnect.util.PasswordUtil;
import com.careerconnect.util.SecurityUtil;

import java.sql.Timestamp;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();
    private final RecruiterDAO recruiterDAO = new RecruiterDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final AdminDAO adminDAO = new AdminDAO();

    public static class LoginResult {
        public final User user;
        public final String error;
        public LoginResult(User user, String error) {
            this.user = user;
            this.error = error;
        }
    }

    public LoginResult login(String email, String password, String clientIp) {
        if (email == null || password == null || email.trim().isEmpty() || password.trim().isEmpty()) {
            return new LoginResult(null, "Please provide both email and password.");
        }
        String cleanEmail = email.trim().toLowerCase();
        String rateKey = clientIp + ":" + cleanEmail;

        if (LoginRateLimiter.isBlocked(rateKey)) {
            long mins = Math.max(1, LoginRateLimiter.getRemainingLockSeconds(rateKey) / 60);
            return new LoginResult(null, "Too many failed login attempts. Account locked for " + mins + " minute(s).");
        }

        User user = userDAO.authenticateUser(cleanEmail, password.trim());
        if (user == null) {
            LoginRateLimiter.recordFailure(rateKey);
            adminDAO.logAudit(null, "LOGIN_FAILED", "USER", null, "Failed login attempt for " + cleanEmail, clientIp);
            return new LoginResult(null, "Invalid email or password, or account inactive.");
        }

        LoginRateLimiter.recordSuccess(rateKey);
        adminDAO.logAudit(user.getId(), "LOGIN_SUCCESS", "USER", user.getId(), "User signed in as " + user.getRole(), clientIp);
        return new LoginResult(user, null);
    }

    public Recruiter getRecruiterProfile(int userId) {
        return recruiterDAO.getRecruiterByUserId(userId);
    }

    public boolean registerCandidate(User user, String clientIp) {
        if (!SecurityUtil.isValidEmail(user.getEmail()) || !SecurityUtil.isValidPassword(user.getPassword())) {
            return false;
        }
        user.setRole("JOB_SEEKER");
        boolean ok = userDAO.registerUser(user);
        if (ok) {
            adminDAO.logAudit(user.getId(), "REGISTER_CANDIDATE", "USER", user.getId(), "New candidate registered: " + user.getEmail(), clientIp);
        }
        return ok;
    }

    public boolean registerRecruiter(User user, Company company, String position, String clientIp) {
        if (!SecurityUtil.isValidEmail(user.getEmail()) || !SecurityUtil.isValidPassword(user.getPassword())) {
            return false;
        }
        user.setRole("RECRUITER");
        if (!userDAO.registerUser(user)) {
            return false;
        }
        int companyId = companyDAO.addCompany(company);
        String autoApprove = adminDAO.getSystemSettings().getOrDefault("auto_approve_recruiters", "false");

        Recruiter recruiter = new Recruiter();
        recruiter.setUserId(user.getId());
        recruiter.setCompanyId(companyId);
        recruiter.setPosition(position);
        recruiter.setStatus("true".equalsIgnoreCase(autoApprove) ? "APPROVED" : "PENDING");
        recruiterDAO.registerRecruiter(recruiter);

        adminDAO.logAudit(user.getId(), "REGISTER_RECRUITER", "RECRUITER", recruiter.getId(),
                "New recruiter registered for " + company.getName() + " (status=" + recruiter.getStatus() + ")", clientIp);
        return true;
    }

    /**
     * Generates a secure reset token hashed with SHA-256 and stored in password_reset_tokens.
     * Returns raw token (for local demo banner display when SMTP is absent), or null if email unknown.
     */
    public String requestPasswordReset(String email, String clientIp) {
        if (!SecurityUtil.isValidEmail(email)) return null;
        User user = userDAO.getUserByEmail(email.trim());
        if (user == null) return null;

        String rawToken = PasswordUtil.generateSecureToken();
        String tokenHash = PasswordUtil.sha256(rawToken);
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 30L * 60L * 1000L);
        if (userDAO.savePasswordResetToken(user.getId(), tokenHash, expiresAt)) {
            adminDAO.logAudit(user.getId(), "PASSWORD_RESET_REQUESTED", "USER", user.getId(), "Reset token issued for " + user.getEmail(), clientIp);
            return rawToken;
        }
        return null;
    }

    public boolean resetPasswordWithToken(String rawToken, String newPassword, String clientIp) {
        if (rawToken == null || rawToken.trim().isEmpty() || !SecurityUtil.isValidPassword(newPassword)) {
            return false;
        }
        String tokenHash = PasswordUtil.sha256(rawToken.trim());
        Integer userId = userDAO.verifyAndConsumeResetToken(tokenHash, newPassword);
        if (userId != null) {
            adminDAO.logAudit(userId, "PASSWORD_RESET_COMPLETED", "USER", userId, "Password reset completed via secure token", clientIp);
            return true;
        }
        return false;
    }

    public String changePassword(int userId, String currentPassword, String newPassword, String clientIp) {
        if (userId <= 0 || currentPassword == null || currentPassword.isEmpty()) {
            return "invalid_current_password";
        }
        if (SecurityUtil.getPasswordPolicyError(newPassword) != null) {
            return "weak_password";
        }
        if (newPassword.equals(currentPassword)) {
            return "password_reuse";
        }
        if (!userDAO.verifyUserPassword(userId, currentPassword)) {
            adminDAO.logAudit(userId, "PASSWORD_CHANGE_FAILED", "USER", userId, "Failed current password verification", clientIp);
            return "invalid_current_password";
        }
        if (userDAO.updateUserPassword(userId, newPassword)) {
            adminDAO.logAudit(userId, "PASSWORD_CHANGED", "USER", userId, "Account password updated securely", clientIp);
            return "ok";
        }
        return "error";
    }

    /**
     * Returns a shallow copy of User with the password hash cleared for safe HttpSession storage.
     */
    public User sanitizeForSession(User src) {
        if (src == null) return null;
        User copy = new User();
        copy.setId(src.getId());
        copy.setName(src.getName());
        copy.setEmail(src.getEmail());
        copy.setPassword("");
        copy.setPhone(src.getPhone());
        copy.setRole(src.getRole());
        copy.setBio(src.getBio());
        copy.setProfilePic(src.getProfilePic());
        copy.setCreatedAt(src.getCreatedAt());
        copy.setHeadline(src.getHeadline());
        copy.setLocation(src.getLocation());
        copy.setLinkedinUrl(src.getLinkedinUrl());
        copy.setGithubUrl(src.getGithubUrl());
        copy.setActive(src.isActive());
        return copy;
    }
}
