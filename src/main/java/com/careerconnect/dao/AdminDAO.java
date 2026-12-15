package com.careerconnect.dao;

import com.careerconnect.model.AuditLog;
import com.careerconnect.model.ContactMessage;

import java.sql.*;
import java.util.*;

public class AdminDAO {

    private static final List<AuditLog> mockAuditLogs = new ArrayList<>();
    private static final List<ContactMessage> mockMessages = new ArrayList<>();
    private static final Map<String, String> mockSettings = new LinkedHashMap<>();

    static {
        AuditLog log = new AuditLog();
        log.setId(1);
        log.setUserId(1);
        log.setUserName("System Administrator");
        log.setAction("SYSTEM_INIT");
        log.setEntityType("SYSTEM");
        log.setEntityId(0);
        log.setDetails("CareerConnect AI security & analytics subsystem ready.");
        log.setIpAddress("127.0.0.1");
        log.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockAuditLogs.add(log);

        ContactMessage msg = new ContactMessage();
        msg.setId(1);
        msg.setUserId(4);
        msg.setName("Alex Johnson");
        msg.setEmail("alex.student@college.edu");
        msg.setSubject("Resume Analyzer Feedback");
        msg.setMessage("The skill gap analyzer helped me plan my Spring Boot learning roadmap before campus drives.");
        msg.setStatus("NEW");
        msg.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockMessages.add(msg);

        mockSettings.put("platform_name", "CareerConnect AI");
        mockSettings.put("auto_approve_recruiters", "false");
        mockSettings.put("max_resume_size_mb", "5");
        mockSettings.put("ai_provider_mode", "AUTO");
        mockSettings.put("maintenance_mode", "false");
    }

    /**
     * Returns the core 5 platform metric counts (from live DB when available, or live in-memory DAOs).
     */
    public Map<String, Integer> getPlatformStats() {
        Map<String, Integer> stats = new LinkedHashMap<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users WHERE role = 'JOB_SEEKER'");
                if (rs.next()) stats.put("totalUsers", rs.getInt(1));

                rs = stmt.executeQuery("SELECT COUNT(*) FROM recruiters");
                if (rs.next()) stats.put("totalRecruiters", rs.getInt(1));

                rs = stmt.executeQuery("SELECT COUNT(*) FROM jobs");
                if (rs.next()) stats.put("totalJobs", rs.getInt(1));

                rs = stmt.executeQuery("SELECT COUNT(*) FROM applications");
                if (rs.next()) stats.put("totalApplications", rs.getInt(1));

                rs = stmt.executeQuery("SELECT COUNT(*) FROM companies");
                if (rs.next()) stats.put("totalCompanies", rs.getInt(1));

                return stats;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        // Compute dynamically from active fallback DAOs instead of hardcoded fake numbers
        UserDAO userDAO = new UserDAO();
        RecruiterDAO recruiterDAO = new RecruiterDAO();
        JobDAO jobDAO = new JobDAO();
        ApplicationDAO applicationDAO = new ApplicationDAO();
        CompanyDAO companyDAO = new CompanyDAO();

        int seekers = (int) userDAO.getAllUsers().stream().filter(u -> "JOB_SEEKER".equals(u.getRole())).count();
        stats.put("totalUsers", seekers);
        stats.put("totalRecruiters", recruiterDAO.getAllRecruiters().size());
        stats.put("totalJobs", jobDAO.getAllJobsAdmin().size());
        stats.put("totalApplications", applicationDAO.getAllApplicationsAdmin().size());
        stats.put("totalCompanies", companyDAO.getAllCompanies().size());
        return stats;
    }

    public Map<String, Object> getDetailedAnalytics() {
        Map<String, Object> analytics = new LinkedHashMap<>();
        analytics.put("stats", getPlatformStats());

        Map<String, Integer> appByStatus = new LinkedHashMap<>();
        Map<String, Integer> monthlyUsers = new LinkedHashMap<>();
        Map<String, Integer> monthlyJobs = new LinkedHashMap<>();
        int pendingRecruiters = 0;
        int flaggedJobs = 0;

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (Statement stmt = conn.createStatement()) {
                ResultSet rs = stmt.executeQuery("SELECT status, COUNT(*) as cnt FROM applications GROUP BY status");
                while (rs.next()) appByStatus.put(rs.getString("status"), rs.getInt("cnt"));

                rs = stmt.executeQuery("SELECT DATE_FORMAT(created_at, '%Y-%m') as ym, COUNT(*) as cnt FROM users GROUP BY ym ORDER BY ym ASC LIMIT 12");
                while (rs.next()) monthlyUsers.put(rs.getString("ym"), rs.getInt("cnt"));

                rs = stmt.executeQuery("SELECT DATE_FORMAT(created_at, '%Y-%m') as ym, COUNT(*) as cnt FROM jobs GROUP BY ym ORDER BY ym ASC LIMIT 12");
                while (rs.next()) monthlyJobs.put(rs.getString("ym"), rs.getInt("cnt"));

                rs = stmt.executeQuery("SELECT COUNT(*) FROM recruiters WHERE status = 'PENDING'");
                if (rs.next()) pendingRecruiters = rs.getInt(1);

                rs = stmt.executeQuery("SELECT COUNT(*) FROM jobs WHERE status = 'FLAGGED'");
                if (rs.next()) flaggedJobs = rs.getInt(1);

                analytics.put("applicationsByStatus", appByStatus);
                analytics.put("monthlyRegistrations", monthlyUsers);
                analytics.put("monthlyJobs", monthlyJobs);
                analytics.put("pendingRecruiters", pendingRecruiters);
                analytics.put("flaggedJobs", flaggedJobs);
                return analytics;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        // Dynamic aggregation from fallback DAOs
        ApplicationDAO appDAO = new ApplicationDAO();
        appDAO.getAllApplicationsAdmin().forEach(a ->
                appByStatus.merge(a.getStatus() != null ? a.getStatus() : "APPLIED", 1, Integer::sum));

        String currentMonth = java.time.YearMonth.now().toString();
        monthlyUsers.put(currentMonth, new UserDAO().getAllUsers().size());
        monthlyJobs.put(currentMonth, new JobDAO().getAllJobsAdmin().size());

        pendingRecruiters = (int) new RecruiterDAO().getAllRecruiters().stream().filter(r -> "PENDING".equals(r.getStatus())).count();
        flaggedJobs = (int) new JobDAO().getAllJobsAdmin().stream().filter(j -> "FLAGGED".equals(j.getStatus())).count();

        analytics.put("applicationsByStatus", appByStatus);
        analytics.put("monthlyRegistrations", monthlyUsers);
        analytics.put("monthlyJobs", monthlyJobs);
        analytics.put("pendingRecruiters", pendingRecruiters);
        analytics.put("flaggedJobs", flaggedJobs);
        return analytics;
    }

    public void logAudit(Integer userId, String action, String entityType, Integer entityId, String details, String ipAddress) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details, ip_address) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (userId != null) ps.setInt(1, userId); else ps.setNull(1, Types.INTEGER);
                ps.setString(2, action);
                ps.setString(3, entityType);
                if (entityId != null) ps.setInt(4, entityId); else ps.setNull(4, Types.INTEGER);
                ps.setString(5, details);
                ps.setString(6, ipAddress != null ? ipAddress : "127.0.0.1");
                ps.executeUpdate();
                return;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        AuditLog log = new AuditLog();
        log.setId(mockAuditLogs.size() + 1);
        log.setUserId(userId);
        log.setAction(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setDetails(details);
        log.setIpAddress(ipAddress);
        log.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockAuditLogs.add(0, log);
    }

    public List<AuditLog> getAuditLogs(int limit) {
        List<AuditLog> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT a.*, u.name as user_name FROM audit_logs a LEFT JOIN users u ON a.user_id = u.id ORDER BY a.created_at DESC LIMIT ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, limit);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getInt("id"));
                    int uid = rs.getInt("user_id");
                    log.setUserId(rs.wasNull() ? null : uid);
                    log.setUserName(rs.getString("user_name"));
                    log.setAction(rs.getString("action"));
                    log.setEntityType(rs.getString("entity_type"));
                    int eid = rs.getInt("entity_id");
                    log.setEntityId(rs.wasNull() ? null : eid);
                    log.setDetails(rs.getString("details"));
                    log.setIpAddress(rs.getString("ip_address"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(log);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new ArrayList<>(mockAuditLogs.subList(0, Math.min(limit, mockAuditLogs.size())));
    }

    public boolean createContactMessage(ContactMessage msg) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO contact_messages (user_id, name, email, subject, message, status) VALUES (?, ?, ?, ?, ?, 'NEW')";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                if (msg.getUserId() != null) ps.setInt(1, msg.getUserId()); else ps.setNull(1, Types.INTEGER);
                ps.setString(2, msg.getName());
                ps.setString(3, msg.getEmail());
                ps.setString(4, msg.getSubject());
                ps.setString(5, msg.getMessage());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) msg.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        msg.setId(mockMessages.size() + 1);
        msg.setStatus("NEW");
        msg.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockMessages.add(0, msg);
        return true;
    }

    public List<ContactMessage> getContactMessages() {
        List<ContactMessage> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM contact_messages ORDER BY created_at DESC";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    ContactMessage m = new ContactMessage();
                    m.setId(rs.getInt("id"));
                    int uid = rs.getInt("user_id");
                    m.setUserId(rs.wasNull() ? null : uid);
                    m.setName(rs.getString("name"));
                    m.setEmail(rs.getString("email"));
                    m.setSubject(rs.getString("subject"));
                    m.setMessage(rs.getString("message"));
                    m.setStatus(rs.getString("status"));
                    m.setAdminReply(rs.getString("admin_reply"));
                    m.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(m);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new ArrayList<>(mockMessages);
    }

    public boolean replyContactMessage(int id, String status, String adminReply) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE contact_messages SET status = ?, admin_reply = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setString(2, adminReply);
                ps.setInt(3, id);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (ContactMessage m : mockMessages) {
            if (m.getId() == id) {
                m.setStatus(status);
                m.setAdminReply(adminReply);
                return true;
            }
        }
        return false;
    }

    public List<AuditLog> getAuditLogsByActionPrefix(String prefix, int limit) {
        List<AuditLog> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT a.*, u.name as user_name FROM audit_logs a LEFT JOIN users u ON a.user_id = u.id WHERE a.action LIKE ? ORDER BY a.created_at DESC LIMIT ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, prefix + "%");
                ps.setInt(2, limit);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getInt("id"));
                    int uid = rs.getInt("user_id");
                    log.setUserId(rs.wasNull() ? null : uid);
                    log.setUserName(rs.getString("user_name"));
                    log.setAction(rs.getString("action"));
                    log.setEntityType(rs.getString("entity_type"));
                    int eid = rs.getInt("entity_id");
                    log.setEntityId(rs.wasNull() ? null : eid);
                    log.setDetails(rs.getString("details"));
                    log.setIpAddress(rs.getString("ip_address"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(log);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
                return list;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (AuditLog log : mockAuditLogs) {
            if (log.getAction() != null && log.getAction().startsWith(prefix)) {
                list.add(log);
                if (list.size() >= limit) break;
            }
        }
        return list;
    }

    public ContactMessage getContactMessageById(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM contact_messages WHERE id = ?")) {
                ps.setInt(1, id);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    ContactMessage m = new ContactMessage();
                    m.setId(rs.getInt("id"));
                    int uid = rs.getInt("user_id");
                    m.setUserId(rs.wasNull() ? null : uid);
                    m.setName(rs.getString("name"));
                    m.setEmail(rs.getString("email"));
                    m.setSubject(rs.getString("subject"));
                    m.setMessage(rs.getString("message"));
                    m.setStatus(rs.getString("status"));
                    m.setAdminReply(rs.getString("admin_reply"));
                    m.setCreatedAt(rs.getTimestamp("created_at"));
                    return m;
                }
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (ContactMessage m : mockMessages) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    public Map<String, String> getSystemSettings() {
        Map<String, String> settings = new LinkedHashMap<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT setting_key, setting_value FROM system_settings ORDER BY setting_key ASC")) {
                while (rs.next()) {
                    settings.put(rs.getString("setting_key"), rs.getString("setting_value"));
                }
                return settings;
            } catch (SQLException e) {
                e.printStackTrace();
                return new LinkedHashMap<>(mockSettings);
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new LinkedHashMap<>(mockSettings);
    }

    public boolean updateSystemSetting(String key, String value) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO system_settings (setting_key, setting_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, key);
                ps.setString(2, value);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        mockSettings.put(key, value);
        return true;
    }
}
