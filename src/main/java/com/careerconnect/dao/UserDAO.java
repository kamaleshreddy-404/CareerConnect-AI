package com.careerconnect.dao;

import com.careerconnect.model.*;
import com.careerconnect.util.DemoAccountInitializer;
import com.careerconnect.util.PasswordUtil;
import com.careerconnect.util.SecurityUtil;

import java.sql.*;
import java.util.*;

public class UserDAO {

    private static final List<User> mockUsers = new ArrayList<>();
    private static final List<Education> mockEducations = new ArrayList<>();
    private static final List<Experience> mockExperiences = new ArrayList<>();
    private static final List<Project> mockProjects = new ArrayList<>();
    private static final List<Certification> mockCertifications = new ArrayList<>();
    private static final Map<Integer, List<String>> mockUserSkills = new HashMap<>();
    private static final Map<String, ResetTokenRecord> mockResetTokens = new HashMap<>();

    private static class ResetTokenRecord {
        int userId;
        Timestamp expiresAt;
        boolean used;
    }

    static {
        // Initialize each fallback demo user with its own unique unguessable runtime BCrypt hash.
        // Local dev credentials are supplied exclusively via environment variables / DemoAccountInitializer.
        User u1 = new User(1, "System Administrator", "admin@careerconnect.ai",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543210", "ADMIN", "CareerConnect AI System Administrator", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u1.setHeadline("Platform Administrator");
        u1.setLocation("Bangalore, India");
        mockUsers.add(u1);

        User u2 = new User(2, "TechCorp Recruiter", "recruiter@techcorp.com",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543211", "RECRUITER", "Senior Technical Recruiter at TechCorp Innovations", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u2.setHeadline("Lead Technical Recruiter");
        u2.setLocation("Bangalore, India");
        mockUsers.add(u2);

        User u3 = new User(3, "GlobalSoft HR", "hr@globalsoft.com",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543212", "RECRUITER", "Campus Placement Manager at GlobalSoft", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u3.setHeadline("Campus Placement Manager");
        u3.setLocation("Hyderabad, India");
        mockUsers.add(u3);

        User u4 = new User(4, "Alex Johnson", "alex.student@college.edu",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543213", "JOB_SEEKER", "Final year Computer Science student specializing in Java & React Web Dev", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u4.setHeadline("Aspiring Java Full-Stack Developer");
        u4.setLocation("Bangalore, India");
        u4.setLinkedinUrl("https://linkedin.com/in/alexjohnson-dev");
        u4.setGithubUrl("https://github.com/alexjohnson-dev");
        mockUsers.add(u4);

        User u5 = new User(5, "Sarah Miller", "sarah.m@college.edu",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543214", "JOB_SEEKER", "Data Science & AI enthusiast looking for Entry-Level roles", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u5.setHeadline("B.Tech AI & Data Science Final Year");
        u5.setLocation("Pune, India");
        u5.setLinkedinUrl("https://linkedin.com/in/sarahmiller-ai");
        u5.setGithubUrl("https://github.com/sarahmiller-ai");
        mockUsers.add(u5);

        User u6 = new User(6, "Nexus Talent Lead", "talent@nexusai.com",
                PasswordUtil.hashPassword(PasswordUtil.generateStrongPassword(18)),
                "9876543215", "RECRUITER", "AI Research Hiring Manager at Nexus AI Labs", "default_avatar.png", new Timestamp(System.currentTimeMillis()));
        u6.setHeadline("AI Talent Acquisition Lead");
        u6.setLocation("Pune, India");
        mockUsers.add(u6);

        DemoAccountInitializer.applyMockConfiguredPasswords(mockUsers);

        Education edu4 = new Education();
        edu4.setId(1); edu4.setUserId(4); edu4.setDegree("B.Tech in Computer Science");
        edu4.setInstitution("State Institute of Technology"); edu4.setFieldOfStudy("Computer Science & Engineering");
        edu4.setStartYear(2022); edu4.setEndYear(2026); edu4.setGrade("8.9 CGPA");
        mockEducations.add(edu4);

        Education edu5 = new Education();
        edu5.setId(2); edu5.setUserId(5); edu5.setDegree("B.Tech in Data Science");
        edu5.setInstitution("National Institute of Technology"); edu5.setFieldOfStudy("Artificial Intelligence & Data");
        edu5.setStartYear(2022); edu5.setEndYear(2026); edu5.setGrade("9.2 CGPA");
        mockEducations.add(edu5);

        Experience exp4 = new Experience();
        exp4.setId(1); exp4.setUserId(4); exp4.setTitle("Software Engineer Intern");
        exp4.setCompanyName("DevSolutions Inc"); exp4.setLocation("Remote");
        exp4.setStartDate("2025-05"); exp4.setEndDate("2025-08");
        exp4.setDescription("Developed REST APIs using Java Servlets, React, and MySQL.");
        mockExperiences.add(exp4);

        Experience exp5 = new Experience();
        exp5.setId(2); exp5.setUserId(5); exp5.setTitle("Data Analytics Intern");
        exp5.setCompanyName("InsightMetrics"); exp5.setLocation("Pune, India");
        exp5.setStartDate("2025-05"); exp5.setEndDate("2025-08");
        exp5.setDescription("Built automated Python & SQL ETL pipelines and interactive Tableau dashboards.");
        mockExperiences.add(exp5);

        Project p1 = new Project();
        p1.setId(1); p1.setUserId(4); p1.setTitle("CareerConnect AI Portal");
        p1.setDescription("Full-stack Java MVC recruitment platform with AI ATS matching and MySQL persistence.");
        p1.setTechStack("Java, Servlets, JSP, JDBC, MySQL, React");
        p1.setGithubUrl("https://github.com/alexjohnson-dev/careerconnect");
        p1.setStartDate("2025-09"); p1.setEndDate("2026-02");
        mockProjects.add(p1);

        Project p2 = new Project();
        p2.setId(2); p2.setUserId(4); p2.setTitle("Distributed Task Queue Engine");
        p2.setDescription("Thread-safe job scheduler in Core Java with priority queues and retry policies.");
        p2.setTechStack("Java, Concurrency, JUnit 5, Maven");
        p2.setGithubUrl("https://github.com/alexjohnson-dev/task-queue");
        p2.setStartDate("2025-01"); p2.setEndDate("2025-04");
        mockProjects.add(p2);

        Project p3 = new Project();
        p3.setId(3); p3.setUserId(5); p3.setTitle("Customer Churn Predictor");
        p3.setDescription("ML pipeline predicting SaaS retention with 91% ROC-AUC using scikit-learn.");
        p3.setTechStack("Python, Scikit-Learn, Pandas, SQL");
        p3.setGithubUrl("https://github.com/sarahmiller-ai/churn-ml");
        p3.setStartDate("2025-06"); p3.setEndDate("2025-10");
        mockProjects.add(p3);

        Certification c1 = new Certification();
        c1.setId(1); c1.setUserId(4); c1.setName("Oracle Certified Associate, Java SE Programmer");
        c1.setIssuingOrg("Oracle"); c1.setIssueDate("2025-03"); c1.setExpiryDate("No Expiry");
        c1.setCredentialId("OCA-994821");
        mockCertifications.add(c1);

        Certification c2 = new Certification();
        c2.setId(2); c2.setUserId(4); c2.setName("AWS Certified Cloud Practitioner");
        c2.setIssuingOrg("Amazon Web Services"); c2.setIssueDate("2025-11"); c2.setExpiryDate("2028-11");
        c2.setCredentialId("AWS-CP-4421");
        mockCertifications.add(c2);

        Certification c3 = new Certification();
        c3.setId(3); c3.setUserId(5); c3.setName("Deep Learning Specialization");
        c3.setIssuingOrg("DeepLearning.AI"); c3.setIssueDate("2025-07"); c3.setExpiryDate("No Expiry");
        c3.setCredentialId("DL-AI-7712");
        mockCertifications.add(c3);

        mockUserSkills.put(4, new ArrayList<>(Arrays.asList("Java", "React", "MySQL", "HTML/CSS/JS", "Servlets & JSP", "Git")));
        mockUserSkills.put(5, new ArrayList<>(Arrays.asList("Python", "Machine Learning", "Data Analysis", "MySQL", "Tableau")));
    }

    public static void refreshConfiguredDemoPasswords() {
        DemoAccountInitializer.applyMockConfiguredPasswords(mockUsers);
    }

    public User authenticateUser(String email, String password) {
        if (email == null || password == null) return null;
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, email.trim());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    User u = mapUser(rs);
                    if (!u.isActive()) {
                        return null;
                    }
                    if (u.getLockedUntil() != null && u.getLockedUntil().after(new Timestamp(System.currentTimeMillis()))) {
                        return null;
                    }
                    if (PasswordUtil.verifyPassword(password, u.getPassword())) {
                        if (PasswordUtil.needsRehash(u.getPassword())) {
                            upgradePasswordHash(u.getId(), PasswordUtil.hashPassword(password));
                        }
                        if (u.getFailedLoginAttempts() > 0 || u.getLockedUntil() != null) {
                            clearLoginLock(conn, u.getId());
                            u.setFailedLoginAttempts(0);
                            u.setLockedUntil(null);
                        }
                        return u;
                    }
                    recordFailedDbLogin(conn, u.getId(), u.getFailedLoginAttempts() + 1);
                    return null;
                }
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        // Mock Fallback
        for (User u : mockUsers) {
            if (u.getEmail().equalsIgnoreCase(email.trim()) && u.isActive()
                    && (u.getLockedUntil() == null || !u.getLockedUntil().after(new Timestamp(System.currentTimeMillis())))
                    && PasswordUtil.verifyPassword(password, u.getPassword())) {
                return u;
            }
        }
        return null;
    }

    private void recordFailedDbLogin(Connection conn, int userId, int attempts) {
        String sql = attempts >= 5
                ? "UPDATE users SET failed_login_attempts = ?, locked_until = DATE_ADD(NOW(), INTERVAL 15 MINUTE) WHERE id = ?"
                : "UPDATE users SET failed_login_attempts = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, attempts);
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    private void clearLoginLock(Connection conn, int userId) {
        try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET failed_login_attempts = 0, locked_until = NULL WHERE id = ?")) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        } catch (SQLException ignored) {}
    }

    private void upgradePasswordHash(int userId, String newHash) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET password = ? WHERE id = ?")) {
                ps.setString(1, newHash);
                ps.setInt(2, userId);
                ps.executeUpdate();
            } catch (SQLException ignored) {
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
    }

    public boolean registerUser(User user) {
        if (user == null || user.getEmail() == null || user.getPassword() == null) return false;
        String hashed = PasswordUtil.needsRehash(user.getPassword())
                ? PasswordUtil.hashPassword(user.getPassword())
                : user.getPassword();
        user.setPassword(hashed);

        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO users (name, email, password, phone, role, bio, headline, location) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, user.getName());
                pstmt.setString(2, user.getEmail().trim().toLowerCase());
                pstmt.setString(3, hashed);
                pstmt.setString(4, user.getPhone());
                pstmt.setString(5, user.getRole() != null ? user.getRole() : "JOB_SEEKER");
                pstmt.setString(6, user.getBio());
                pstmt.setString(7, user.getHeadline());
                pstmt.setString(8, user.getLocation());
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        // Duplicate email check in mock
        for (User existing : mockUsers) {
            if (existing.getEmail().equalsIgnoreCase(user.getEmail().trim())) {
                return false;
            }
        }
        user.setId(mockUsers.size() + 1);
        user.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        user.setActive(true);
        mockUsers.add(user);
        return true;
    }

    public User getUserById(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM users WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return mapUser(rs);
                }
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (User u : mockUsers) {
            if (u.getId() == id) return u;
        }
        return null;
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, email.trim());
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return mapUser(rs);
                }
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (User u : mockUsers) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) return u;
        }
        return null;
    }

    public boolean updateUser(User user) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE users SET name = ?, phone = ?, bio = ?, headline = ?, location = ?, linkedin_url = ?, github_url = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, user.getName());
                pstmt.setString(2, user.getPhone());
                pstmt.setString(3, user.getBio());
                pstmt.setString(4, user.getHeadline());
                pstmt.setString(5, user.getLocation());
                pstmt.setString(6, user.getLinkedinUrl());
                pstmt.setString(7, user.getGithubUrl());
                pstmt.setInt(8, user.getId());
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (int i = 0; i < mockUsers.size(); i++) {
            if (mockUsers.get(i).getId() == user.getId()) {
                mockUsers.set(i, user);
                return true;
            }
        }
        return false;
    }

    public boolean setUserActiveStatus(int userId, boolean active) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("UPDATE users SET is_active = ? WHERE id = ?")) {
                ps.setBoolean(1, active);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (User u : mockUsers) {
            if (u.getId() == userId) {
                u.setActive(active);
                return true;
            }
        }
        return false;
    }

    public boolean verifyUserPassword(int userId, String plainPassword) {
        if (userId <= 0 || plainPassword == null || plainPassword.isEmpty()) return false;
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT password, is_active FROM users WHERE id = ?")) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return rs.getBoolean("is_active") && PasswordUtil.verifyPassword(plainPassword, rs.getString("password"));
                }
                return false;
            } catch (SQLException e) {
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (User u : mockUsers) {
            if (u.getId() == userId && u.isActive()) {
                return PasswordUtil.verifyPassword(plainPassword, u.getPassword());
            }
        }
        return false;
    }

    public boolean updateUserPassword(int userId, String newPlainPassword) {
        if (userId <= 0 || !SecurityUtil.isValidPassword(newPlainPassword)) return false;
        String hashed = PasswordUtil.hashPassword(newPlainPassword);
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE users SET password = ?, failed_login_attempts = 0, locked_until = NULL WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, hashed);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (User u : mockUsers) {
            if (u.getId() == userId) {
                u.setPassword(hashed);
                u.setFailedLoginAttempts(0);
                u.setLockedUntil(null);
                return true;
            }
        }
        return false;
    }

    public boolean resetPassword(String email, String newPassword) {
        if (email == null || !SecurityUtil.isValidPassword(newPassword)) return false;
        String hashed = PasswordUtil.hashPassword(newPassword);
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE users SET password = ?, failed_login_attempts = 0, locked_until = NULL WHERE LOWER(email) = LOWER(?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, hashed);
                pstmt.setString(2, email.trim());
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (User u : mockUsers) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                u.setPassword(hashed);
                u.setFailedLoginAttempts(0);
                u.setLockedUntil(null);
                return true;
            }
        }
        return false;
    }

    public boolean savePasswordResetToken(int userId, String tokenHash, Timestamp expiresAt) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO password_reset_tokens (user_id, token_hash, expires_at) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setString(2, tokenHash);
                ps.setTimestamp(3, expiresAt);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        ResetTokenRecord rec = new ResetTokenRecord();
        rec.userId = userId;
        rec.expiresAt = expiresAt;
        rec.used = false;
        mockResetTokens.put(tokenHash, rec);
        return true;
    }

    public Integer verifyAndConsumeResetToken(String tokenHash, String newPassword) {
        String hashedPwd = PasswordUtil.hashPassword(newPassword);
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String selectSql = "SELECT id, user_id, expires_at, used FROM password_reset_tokens WHERE token_hash = ?";
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement ps = conn.prepareStatement(selectSql)) {
                    ps.setString(1, tokenHash);
                    ResultSet rs = ps.executeQuery();
                    if (rs.next()) {
                        boolean used = rs.getBoolean("used");
                        Timestamp expiresAt = rs.getTimestamp("expires_at");
                        int tokenId = rs.getInt("id");
                        int userId = rs.getInt("user_id");
                        if (!used && expiresAt != null && expiresAt.after(new Timestamp(System.currentTimeMillis()))) {
                            try (PreparedStatement updUser = conn.prepareStatement("UPDATE users SET password = ?, failed_login_attempts = 0, locked_until = NULL WHERE id = ?");
                                 PreparedStatement updTok = conn.prepareStatement("UPDATE password_reset_tokens SET used = TRUE WHERE id = ?")) {
                                updUser.setString(1, hashedPwd);
                                updUser.setInt(2, userId);
                                updUser.executeUpdate();
                                updTok.setInt(1, tokenId);
                                updTok.executeUpdate();
                                conn.commit();
                                return userId;
                            }
                        }
                    }
                }
                conn.rollback();
                return null;
            } catch (SQLException e) {
                try { if (!conn.getAutoCommit()) conn.rollback(); } catch (SQLException ignored) {}
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        ResetTokenRecord rec = mockResetTokens.get(tokenHash);
        if (rec != null && !rec.used && rec.expiresAt.after(new Timestamp(System.currentTimeMillis()))) {
            rec.used = true;
            for (User u : mockUsers) {
                if (u.getId() == rec.userId) {
                    u.setPassword(hashedPwd);
                    u.setFailedLoginAttempts(0);
                    u.setLockedUntil(null);
                    return u.getId();
                }
            }
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM users ORDER BY created_at DESC";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) {
                    list.add(mapUser(rs));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new ArrayList<>(mockUsers);
    }

    // ==================== EDUCATION CRUD ====================
    public List<Education> getUserEducation(int userId) {
        List<Education> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM education WHERE user_id = ? ORDER BY end_year DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    Education edu = new Education();
                    edu.setId(rs.getInt("id"));
                    edu.setUserId(rs.getInt("user_id"));
                    edu.setDegree(rs.getString("degree"));
                    edu.setInstitution(rs.getString("institution"));
                    edu.setFieldOfStudy(rs.getString("field_of_study"));
                    edu.setStartYear(rs.getInt("start_year"));
                    edu.setEndYear(rs.getInt("end_year"));
                    edu.setGrade(rs.getString("grade"));
                    list.add(edu);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (Education e : mockEducations) {
            if (e.getUserId() == userId) list.add(e);
        }
        return list;
    }

    public boolean addEducation(Education edu) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO education (user_id, degree, institution, field_of_study, start_year, end_year, grade) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, edu.getUserId());
                ps.setString(2, edu.getDegree());
                ps.setString(3, edu.getInstitution());
                ps.setString(4, edu.getFieldOfStudy());
                ps.setInt(5, edu.getStartYear());
                ps.setInt(6, edu.getEndYear());
                ps.setString(7, edu.getGrade());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) edu.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        edu.setId(mockEducations.size() + 1);
        mockEducations.add(edu);
        return true;
    }

    public boolean deleteEducation(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM education WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockEducations.removeIf(e -> e.getId() == id && e.getUserId() == userId);
    }

    // ==================== EXPERIENCE CRUD ====================
    public List<Experience> getUserExperience(int userId) {
        List<Experience> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM experience WHERE user_id = ? ORDER BY id DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    Experience exp = new Experience();
                    exp.setId(rs.getInt("id"));
                    exp.setUserId(rs.getInt("user_id"));
                    exp.setTitle(rs.getString("title"));
                    exp.setCompanyName(rs.getString("company_name"));
                    exp.setLocation(rs.getString("location"));
                    exp.setStartDate(rs.getString("start_date"));
                    exp.setEndDate(rs.getString("end_date"));
                    exp.setDescription(rs.getString("description"));
                    list.add(exp);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (Experience ex : mockExperiences) {
            if (ex.getUserId() == userId) list.add(ex);
        }
        return list;
    }

    public boolean addExperience(Experience exp) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO experience (user_id, title, company_name, location, start_date, end_date, description) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, exp.getUserId());
                ps.setString(2, exp.getTitle());
                ps.setString(3, exp.getCompanyName());
                ps.setString(4, exp.getLocation());
                ps.setString(5, exp.getStartDate());
                ps.setString(6, exp.getEndDate());
                ps.setString(7, exp.getDescription());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) exp.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        exp.setId(mockExperiences.size() + 1);
        mockExperiences.add(exp);
        return true;
    }

    public boolean deleteExperience(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM experience WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockExperiences.removeIf(e -> e.getId() == id && e.getUserId() == userId);
    }

    // ==================== SKILLS CRUD ====================
    public List<String> getUserSkills(int userId) {
        List<String> skills = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT s.name FROM user_skills us JOIN skills s ON us.skill_id = s.id WHERE us.user_id = ? ORDER BY s.name ASC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    skills.add(rs.getString("name"));
                }
                return skills;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new ArrayList<>(mockUserSkills.getOrDefault(userId, Collections.emptyList()));
    }

    public boolean addUserSkill(int userId, String skillName) {
        if (skillName == null || skillName.trim().isEmpty()) return false;
        String clean = skillName.trim();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                int skillId = findOrCreateSkillId(conn, clean);
                if (skillId > 0) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT IGNORE INTO user_skills (user_id, skill_id) VALUES (?, ?)")) {
                        ps.setInt(1, userId);
                        ps.setInt(2, skillId);
                        ps.executeUpdate();
                        return true;
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        List<String> list = mockUserSkills.computeIfAbsent(userId, k -> new ArrayList<>());
        if (list.stream().noneMatch(s -> s.equalsIgnoreCase(clean))) {
            list.add(clean);
        }
        return true;
    }

    public boolean removeUserSkill(int userId, String skillName) {
        if (skillName == null) return false;
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "DELETE us FROM user_skills us JOIN skills s ON us.skill_id = s.id WHERE us.user_id = ? AND LOWER(s.name) = LOWER(?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setString(2, skillName.trim());
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        List<String> list = mockUserSkills.get(userId);
        return list != null && list.removeIf(s -> s.equalsIgnoreCase(skillName.trim()));
    }

    public static int findOrCreateSkillId(Connection conn, String skillName) throws SQLException {
        try (PreparedStatement sel = conn.prepareStatement("SELECT id FROM skills WHERE LOWER(name) = LOWER(?)")) {
            sel.setString(1, skillName.trim());
            ResultSet rs = sel.executeQuery();
            if (rs.next()) return rs.getInt(1);
        }
        try (PreparedStatement ins = conn.prepareStatement("INSERT INTO skills (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            ins.setString(1, skillName.trim());
            ins.executeUpdate();
            ResultSet rs = ins.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        }
        return -1;
    }

    // ==================== PROJECTS CRUD ====================
    public List<Project> getUserProjects(int userId) {
        List<Project> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM projects WHERE user_id = ? ORDER BY id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Project p = new Project();
                    p.setId(rs.getInt("id"));
                    p.setUserId(rs.getInt("user_id"));
                    p.setTitle(rs.getString("title"));
                    p.setDescription(rs.getString("description"));
                    p.setTechStack(rs.getString("tech_stack"));
                    p.setProjectUrl(rs.getString("project_url"));
                    p.setGithubUrl(rs.getString("github_url"));
                    p.setStartDate(rs.getString("start_date"));
                    p.setEndDate(rs.getString("end_date"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(p);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Project p : mockProjects) {
            if (p.getUserId() == userId) list.add(p);
        }
        return list;
    }

    public boolean addProject(Project p) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO projects (user_id, title, description, tech_stack, project_url, github_url, start_date, end_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getUserId());
                ps.setString(2, p.getTitle());
                ps.setString(3, p.getDescription());
                ps.setString(4, p.getTechStack());
                ps.setString(5, p.getProjectUrl());
                ps.setString(6, p.getGithubUrl());
                ps.setString(7, p.getStartDate());
                ps.setString(8, p.getEndDate());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) p.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        p.setId(mockProjects.size() + 1);
        mockProjects.add(p);
        return true;
    }

    public boolean deleteProject(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM projects WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockProjects.removeIf(p -> p.getId() == id && p.getUserId() == userId);
    }

    // ==================== CERTIFICATIONS CRUD ====================
    public List<Certification> getUserCertifications(int userId) {
        List<Certification> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM certifications WHERE user_id = ? ORDER BY id DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Certification c = new Certification();
                    c.setId(rs.getInt("id"));
                    c.setUserId(rs.getInt("user_id"));
                    c.setName(rs.getString("name"));
                    c.setIssuingOrg(rs.getString("issuing_org"));
                    c.setIssueDate(rs.getString("issue_date"));
                    c.setExpiryDate(rs.getString("expiry_date"));
                    c.setCredentialId(rs.getString("credential_id"));
                    c.setCredentialUrl(rs.getString("credential_url"));
                    c.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(c);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Certification c : mockCertifications) {
            if (c.getUserId() == userId) list.add(c);
        }
        return list;
    }

    public boolean addCertification(Certification c) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO certifications (user_id, name, issuing_org, issue_date, expiry_date, credential_id, credential_url) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, c.getUserId());
                ps.setString(2, c.getName());
                ps.setString(3, c.getIssuingOrg());
                ps.setString(4, c.getIssueDate());
                ps.setString(5, c.getExpiryDate());
                ps.setString(6, c.getCredentialId());
                ps.setString(7, c.getCredentialUrl());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) c.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        c.setId(mockCertifications.size() + 1);
        mockCertifications.add(c);
        return true;
    }

    public boolean deleteCertification(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM certifications WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockCertifications.removeIf(c -> c.getId() == id && c.getUserId() == userId);
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getInt("id"));
        u.setName(rs.getString("name"));
        u.setEmail(rs.getString("email"));
        u.setPassword(rs.getString("password"));
        u.setPhone(rs.getString("phone"));
        u.setRole(rs.getString("role"));
        u.setBio(rs.getString("bio"));
        u.setProfilePic(rs.getString("profile_pic"));
        u.setCreatedAt(rs.getTimestamp("created_at"));
        try { u.setHeadline(rs.getString("headline")); } catch (SQLException ignored) {}
        try { u.setLocation(rs.getString("location")); } catch (SQLException ignored) {}
        try { u.setLinkedinUrl(rs.getString("linkedin_url")); } catch (SQLException ignored) {}
        try { u.setGithubUrl(rs.getString("github_url")); } catch (SQLException ignored) {}
        try { u.setActive(rs.getBoolean("is_active")); } catch (SQLException ignored) { u.setActive(true); }
        try { u.setFailedLoginAttempts(rs.getInt("failed_login_attempts")); } catch (SQLException ignored) {}
        try { u.setLockedUntil(rs.getTimestamp("locked_until")); } catch (SQLException ignored) {}
        return u;
    }
}
