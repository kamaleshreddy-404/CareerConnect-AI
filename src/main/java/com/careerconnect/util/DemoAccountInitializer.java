package com.careerconnect.util;

import com.careerconnect.dao.DBConnection;
import com.careerconnect.model.User;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Initializes local demo account BCrypt hashes from environment variables or JVM system properties
 * without storing plain-text or compromised shared passwords in source control.
 *
 * Supported configuration variables:
 *   CAREERCONNECT_DEMO_CANDIDATE_PASSWORD  -> alex.student@college.edu
 *   CAREERCONNECT_DEMO_RECRUITER_PASSWORD  -> recruiter@techcorp.com
 *   CAREERCONNECT_DEMO_ADMIN_PASSWORD      -> admin@careerconnect.ai
 */
@WebListener
public class DemoAccountInitializer implements ServletContextListener {

    public static final String ENV_CANDIDATE = "CAREERCONNECT_DEMO_CANDIDATE_PASSWORD";
    public static final String ENV_RECRUITER = "CAREERCONNECT_DEMO_RECRUITER_PASSWORD";
    public static final String ENV_ADMIN = "CAREERCONNECT_DEMO_ADMIN_PASSWORD";

    public static final String PROP_CANDIDATE = "careerconnect.demo.candidate.password";
    public static final String PROP_RECRUITER = "careerconnect.demo.recruiter.password";
    public static final String PROP_ADMIN = "careerconnect.demo.admin.password";

    public static final String EMAIL_CANDIDATE = "alex.student@college.edu";
    public static final String EMAIL_RECRUITER = "recruiter@techcorp.com";
    public static final String EMAIL_ADMIN = "admin@careerconnect.ai";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        initializeConfiguredDemoAccountsInDatabase();
    }

    /**
     * CLI entrypoint for explicit local demo setup against MySQL 8.
     */
    public static void main(String[] args) {
        int updated = initializeConfiguredDemoAccountsInDatabase();
        if (updated > 0) {
            System.out.println("[DemoAccountInitializer] Updated BCrypt hashes in MySQL for " + updated + " demo account(s).");
        } else {
            System.out.println("[DemoAccountInitializer] No accounts updated. Ensure the 3 unique strong password env vars are set and MySQL is reachable.");
        }
    }

    /**
     * Reads locally configured demo passwords from environment variables / system properties,
     * verifies strong policy and cross-account uniqueness, and updates DB rows via PreparedStatement.
     * Raw passwords are never printed or logged.
     */
    public static int initializeConfiguredDemoAccountsInDatabase() {
        Map<String, String> configured = readAndValidateConfiguredPasswords();
        if (configured.isEmpty()) {
            return 0;
        }
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            return 0;
        }
        int updated = 0;
        String sql = "UPDATE users SET password = ?, failed_login_attempts = 0, locked_until = NULL WHERE LOWER(email) = LOWER(?)";
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Map.Entry<String, String> entry : configured.entrySet()) {
                    ps.setString(1, PasswordUtil.hashPassword(entry.getValue()));
                    ps.setString(2, entry.getKey());
                    updated += ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            try { if (!conn.getAutoCommit()) conn.rollback(); } catch (SQLException ignored) {}
            System.err.println("[DemoAccountInitializer] Database update skipped: " + e.getMessage());
            return 0;
        } finally {
            DBConnection.closeConnection(conn);
        }
        return updated;
    }

    /**
     * Applies any locally configured, strong, non-reused demo passwords to the in-memory fallback list.
     */
    public static void applyMockConfiguredPasswords(List<User> mockUsers) {
        if (mockUsers == null || mockUsers.isEmpty()) return;
        Map<String, String> configured = readAndValidateConfiguredPasswords();
        if (configured.isEmpty()) return;
        for (User u : mockUsers) {
            String pwd = configured.get(u.getEmail().toLowerCase());
            if (pwd != null) {
                u.setPassword(PasswordUtil.hashPassword(pwd));
                u.setFailedLoginAttempts(0);
                u.setLockedUntil(null);
            }
        }
    }

    static Map<String, String> readAndValidateConfiguredPasswords() {
        Map<String, String> raw = new HashMap<>();
        putIfPresent(raw, EMAIL_CANDIDATE, resolveConfig(ENV_CANDIDATE, PROP_CANDIDATE));
        putIfPresent(raw, EMAIL_RECRUITER, resolveConfig(ENV_RECRUITER, PROP_RECRUITER));
        putIfPresent(raw, EMAIL_ADMIN, resolveConfig(ENV_ADMIN, PROP_ADMIN));

        if (raw.isEmpty()) {
            return Map.of();
        }

        // Reject shared passwords across roles and reject weak/compromised passwords
        Set<String> distinct = new HashSet<>(raw.values());
        if (distinct.size() != raw.size()) {
            System.err.println("[DemoAccountInitializer] Rejected configuration: Candidate, Recruiter, and Admin demo passwords must be strictly unique.");
            return Map.of();
        }

        Map<String, String> validated = new HashMap<>();
        for (Map.Entry<String, String> entry : raw.entrySet()) {
            String err = SecurityUtil.getPasswordPolicyError(entry.getValue());
            if (err != null) {
                System.err.println("[DemoAccountInitializer] Skipped " + entry.getKey() + ": " + err);
            } else {
                validated.put(entry.getKey(), entry.getValue());
            }
        }
        return validated;
    }

    private static void putIfPresent(Map<String, String> map, String email, String value) {
        if (value != null && !value.trim().isEmpty()) {
            map.put(email, value.trim());
        }
    }

    private static String resolveConfig(String envKey, String propKey) {
        String sys = System.getProperty(propKey);
        if (sys != null && !sys.trim().isEmpty()) return sys.trim();
        String env = System.getenv(envKey);
        return (env != null && !env.trim().isEmpty()) ? env.trim() : null;
    }
}
