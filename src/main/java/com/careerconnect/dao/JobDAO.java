package com.careerconnect.dao;

import com.careerconnect.model.Job;

import java.sql.*;
import java.util.*;

public class JobDAO {

    private static final List<Job> mockJobs = new ArrayList<>();

    static {
        Job j1 = new Job();
        j1.setId(1); j1.setCompanyId(1); j1.setRecruiterId(1); j1.setCategoryId(1);
        j1.setTitle("Graduate Software Engineer (Java & React)");
        j1.setDescription("We are looking for passionate graduate engineers to join our flagship cloud products team. You will build high performance web applications using Java Servlets/Spring and React.");
        j1.setRequirements("B.Tech CS/IT graduate. Strong fundamentals in Java, Data Structures, OOPs, MySQL, REST API, React, and Git.");
        j1.setLocation("Bangalore, India"); j1.setJobType("FULL_TIME");
        j1.setSalaryRange("₹8,00,000 - ₹12,00,000 LPA"); j1.setExperienceLevel("Entry Level (Freshers)");
        j1.setStatus("ACTIVE"); j1.setFeatured(true);
        j1.setDeadline("2026-12-31");
        j1.setSkillsCsv("Java, Spring Boot, React, MySQL, REST API, Git, Data Structures");
        j1.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j1.setCompanyName("TechCorp Innovations"); j1.setCompanyLogo("techcorp_logo.png");
        j1.setCategoryName("Software Engineering"); j1.setApplicantCount(12);
        mockJobs.add(j1);

        Job j2 = new Job();
        j2.setId(2); j2.setCompanyId(1); j2.setRecruiterId(1); j2.setCategoryId(6);
        j2.setTitle("Frontend Web Developer Intern");
        j2.setDescription("Exciting 6-month internship opportunity for students skilled in React, HTML5, CSS3, and JavaScript. High conversion possibility to full-time.");
        j2.setRequirements("Hands-on experience with modern React, HTML/CSS/JS, REST API, responsive design, and Git.");
        j2.setLocation("Hybrid - Bangalore"); j2.setJobType("INTERNSHIP");
        j2.setSalaryRange("₹25,000 / month Stipend"); j2.setExperienceLevel("Internship");
        j2.setStatus("ACTIVE"); j2.setFeatured(true);
        j2.setSkillsCsv("React, HTML/CSS/JS, REST API, Git");
        j2.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j2.setCompanyName("TechCorp Innovations"); j2.setCompanyLogo("techcorp_logo.png");
        j2.setCategoryName("Web Development"); j2.setApplicantCount(8);
        mockJobs.add(j2);

        Job j3 = new Job();
        j3.setId(3); j3.setCompanyId(2); j3.setRecruiterId(2); j3.setCategoryId(2);
        j3.setTitle("Junior Data Analyst");
        j3.setDescription("Join GlobalSoft AI analytics group to extract business insights from complex big data streams using SQL and Python.");
        j3.setRequirements("Proficiency in MySQL, Python, Pandas, Tableau/PowerBI, and statistical modeling.");
        j3.setLocation("Hyderabad, India"); j3.setJobType("FULL_TIME");
        j3.setSalaryRange("₹7,50,000 - ₹10,00,000 LPA"); j3.setExperienceLevel("Entry Level");
        j3.setStatus("ACTIVE"); j3.setFeatured(true);
        j3.setSkillsCsv("Python, MySQL, Data Analysis, Tableau");
        j3.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j3.setCompanyName("GlobalSoft Solutions"); j3.setCompanyLogo("globalsoft_logo.png");
        j3.setCategoryName("Data Science"); j3.setApplicantCount(15);
        mockJobs.add(j3);

        Job j4 = new Job();
        j4.setId(4); j4.setCompanyId(3); j4.setRecruiterId(1); j4.setCategoryId(3);
        j4.setTitle("AI Systems Developer Trainee");
        j4.setDescription("Build next-gen Generative AI and NLP workflows. Excellent opportunity for college graduates with strong algorithmic background.");
        j4.setRequirements("Strong mathematical background, Python, Machine Learning, REST API, and Git.");
        j4.setLocation("Pune, India"); j4.setJobType("REMOTE");
        j4.setSalaryRange("₹10,00,000 - ₹15,00,000 LPA"); j4.setExperienceLevel("Entry Level");
        j4.setStatus("ACTIVE"); j4.setFeatured(true);
        j4.setSkillsCsv("Python, Machine Learning, REST API, Git");
        j4.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j4.setCompanyName("Nexus AI Labs"); j4.setCompanyLogo("nexus_logo.png");
        j4.setCategoryName("AI / Machine Learning"); j4.setApplicantCount(24);
        mockJobs.add(j4);

        Job j5 = new Job();
        j5.setId(5); j5.setCompanyId(1); j5.setRecruiterId(1); j5.setCategoryId(4);
        j5.setTitle("Cloud DevOps Associate Engineer");
        j5.setDescription("Automate cloud deployments, manage Docker containers, and monitor production workloads on AWS.");
        j5.setRequirements("Knowledge of AWS, Docker, Linux, Git, MySQL, and CI/CD pipelines.");
        j5.setLocation("Bangalore, India"); j5.setJobType("FULL_TIME");
        j5.setSalaryRange("₹9,00,000 - ₹13,00,000 LPA"); j5.setExperienceLevel("0-1 Years");
        j5.setStatus("ACTIVE"); j5.setFeatured(false);
        j5.setSkillsCsv("AWS, Docker, MySQL, Git");
        j5.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j5.setCompanyName("TechCorp Innovations"); j5.setCompanyLogo("techcorp_logo.png");
        j5.setCategoryName("Cloud Computing"); j5.setApplicantCount(6);
        mockJobs.add(j5);

        Job j6 = new Job();
        j6.setId(6); j6.setCompanyId(2); j6.setRecruiterId(2); j6.setCategoryId(5);
        j6.setTitle("Cyber Security Analyst Intern");
        j6.setDescription("Perform OWASP security audits, vulnerability scanning, and SOC monitoring with enterprise security leads.");
        j6.setRequirements("Understanding of OWASP Top 10, network security, Linux, Python, and security auditing.");
        j6.setLocation("Chennai, India"); j6.setJobType("INTERNSHIP");
        j6.setSalaryRange("₹30,000 / month Stipend"); j6.setExperienceLevel("Internship");
        j6.setStatus("ACTIVE"); j6.setFeatured(false);
        j6.setSkillsCsv("Cyber Security, Python, Linux, REST API");
        j6.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j6.setCompanyName("GlobalSoft Solutions"); j6.setCompanyLogo("globalsoft_logo.png");
        j6.setCategoryName("Cyber Security"); j6.setApplicantCount(9);
        mockJobs.add(j6);

        Job j7 = new Job();
        j7.setId(7); j7.setCompanyId(3); j7.setRecruiterId(1); j7.setCategoryId(7);
        j7.setTitle("Flutter & Android Mobile Developer");
        j7.setDescription("Design and ship cross-platform Flutter and native Android mobile apps integrated with AI REST APIs.");
        j7.setRequirements("Experience in Flutter/Dart or Kotlin Android SDK, REST APIs, and Firebase.");
        j7.setLocation("Pune, India"); j7.setJobType("FULL_TIME");
        j7.setSalaryRange("₹7,00,000 - ₹11,00,000 LPA"); j7.setExperienceLevel("Entry Level");
        j7.setStatus("ACTIVE"); j7.setFeatured(false);
        j7.setSkillsCsv("Flutter, Kotlin, REST API, Git");
        j7.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j7.setCompanyName("Nexus AI Labs"); j7.setCompanyLogo("nexus_logo.png");
        j7.setCategoryName("Mobile Development"); j7.setApplicantCount(11);
        mockJobs.add(j7);

        Job j8 = new Job();
        j8.setId(8); j8.setCompanyId(1); j8.setRecruiterId(1); j8.setCategoryId(8);
        j8.setTitle("UI / UX Product Designer");
        j8.setDescription("Craft intuitive SaaS user journeys, interactive Figma prototypes, and responsive dark/light design systems.");
        j8.setRequirements("Proficiency in Figma, wireframing, prototyping, user research, and HTML/CSS/JS fundamentals.");
        j8.setLocation("Bangalore, India"); j8.setJobType("CONTRACT");
        j8.setSalaryRange("₹55,000 / month Contract"); j8.setExperienceLevel("0-2 Years");
        j8.setStatus("ACTIVE"); j8.setFeatured(false);
        j8.setSkillsCsv("HTML/CSS/JS, React");
        j8.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j8.setCompanyName("TechCorp Innovations"); j8.setCompanyLogo("techcorp_logo.png");
        j8.setCategoryName("UI UX Design"); j8.setApplicantCount(5);
        mockJobs.add(j8);

        Job j9 = new Job();
        j9.setId(9); j9.setCompanyId(2); j9.setRecruiterId(2); j9.setCategoryId(1);
        j9.setTitle("Java Backend Developer (Servlets & Spring)");
        j9.setDescription("Architect scalable REST APIs, JDBC database services, and secure BCrypt authentication backends.");
        j9.setRequirements("Core Java, Servlets & JSP, Spring Boot, MySQL, JDBC, and JUnit testing.");
        j9.setLocation("Hyderabad, India"); j9.setJobType("CONTRACT");
        j9.setSalaryRange("₹60,000 / month Contract"); j9.setExperienceLevel("Entry Level");
        j9.setStatus("ACTIVE"); j9.setFeatured(false);
        j9.setSkillsCsv("Java, Servlets & JSP, Spring Boot, MySQL, REST API");
        j9.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j9.setCompanyName("GlobalSoft Solutions"); j9.setCompanyLogo("globalsoft_logo.png");
        j9.setCategoryName("Software Engineering"); j9.setApplicantCount(14);
        mockJobs.add(j9);

        Job j10 = new Job();
        j10.setId(10); j10.setCompanyId(3); j10.setRecruiterId(1); j10.setCategoryId(6);
        j10.setTitle("Campus Technical Support & Web Associate");
        j10.setDescription("Flexible part-time role supporting web portal deployments, SQL reporting, and campus student onboarding.");
        j10.setRequirements("HTML/CSS/JS, MySQL basics, and clear communication skills.");
        j10.setLocation("Pune, India"); j10.setJobType("PART_TIME");
        j10.setSalaryRange("₹20,000 / month Part-Time"); j10.setExperienceLevel("Student / Part-Time");
        j10.setStatus("ACTIVE"); j10.setFeatured(false);
        j10.setSkillsCsv("HTML/CSS/JS, MySQL");
        j10.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        j10.setCompanyName("Nexus AI Labs"); j10.setCompanyLogo("nexus_logo.png");
        j10.setCategoryName("Web Development"); j10.setApplicantCount(4);
        mockJobs.add(j10);
    }

    public List<Job> getAllJobs() {
        return searchJobs(null, 0, null, null);
    }

    public List<Job> getAllJobsAdmin() {
        List<Job> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name, " +
                    "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.id) as app_count, " +
                    "(SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') FROM job_skills js JOIN skills s ON js.skill_id = s.id WHERE js.job_id = j.id) as skills_csv " +
                    "FROM jobs j " +
                    "JOIN companies c ON j.company_id = c.id " +
                    "JOIN job_categories cat ON j.category_id = cat.id " +
                    "ORDER BY j.created_at DESC";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {
                while (rs.next()) list.add(mapJob(rs));
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new ArrayList<>(mockJobs);
    }

    public List<Job> getFeaturedJobs(int limit) {
        List<Job> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name, " +
                    "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.id) as app_count, " +
                    "(SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') FROM job_skills js JOIN skills s ON js.skill_id = s.id WHERE js.job_id = j.id) as skills_csv " +
                    "FROM jobs j " +
                    "JOIN companies c ON j.company_id = c.id " +
                    "JOIN job_categories cat ON j.category_id = cat.id " +
                    "WHERE j.status = 'ACTIVE' AND j.is_featured = TRUE " +
                    "ORDER BY j.created_at DESC LIMIT ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, limit);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) list.add(mapJob(rs));
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Job j : mockJobs) {
            if ("ACTIVE".equals(j.getStatus()) && j.isFeatured()) {
                list.add(j);
                if (list.size() >= limit) break;
            }
        }
        return list.isEmpty() ? getRecentJobs(limit) : list;
    }

    public List<Job> searchJobs(String keyword, int categoryId, String location, String jobType) {
        return searchJobsAdvanced(keyword, categoryId, location, jobType, false);
    }

    public List<Job> searchJobsAdvanced(String keyword, int categoryId, String location, String jobType, boolean featuredOnly) {
        List<Job> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            StringBuilder sql = new StringBuilder(
                "SELECT j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name, " +
                "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.id) as app_count, " +
                "(SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') FROM job_skills js JOIN skills s ON js.skill_id = s.id WHERE js.job_id = j.id) as skills_csv " +
                "FROM jobs j " +
                "JOIN companies c ON j.company_id = c.id " +
                "JOIN job_categories cat ON j.category_id = cat.id " +
                "WHERE j.status = 'ACTIVE' "
            );

            List<Object> params = new ArrayList<>();
            if (keyword != null && !keyword.trim().isEmpty()) {
                sql.append("AND (LOWER(j.title) LIKE ? OR LOWER(j.description) LIKE ? OR LOWER(j.requirements) LIKE ? OR LOWER(c.name) LIKE ?) ");
                String kw = "%" + keyword.trim().toLowerCase() + "%";
                params.add(kw); params.add(kw); params.add(kw); params.add(kw);
            }
            if (categoryId > 0) {
                sql.append("AND j.category_id = ? ");
                params.add(categoryId);
            }
            if (location != null && !location.trim().isEmpty()) {
                sql.append("AND LOWER(j.location) LIKE ? ");
                params.add("%" + location.trim().toLowerCase() + "%");
            }
            if (jobType != null && !jobType.trim().isEmpty() && !"ALL".equalsIgnoreCase(jobType)) {
                sql.append("AND j.job_type = ? ");
                params.add(jobType.trim().toUpperCase());
            }
            if (featuredOnly) {
                sql.append("AND j.is_featured = TRUE ");
            }

            sql.append("ORDER BY j.is_featured DESC, j.created_at DESC");

            try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
                for (int i = 0; i < params.size(); i++) {
                    pstmt.setObject(i + 1, params.get(i));
                }
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    list.add(mapJob(rs));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        // Mock Search Filtering
        for (Job j : mockJobs) {
            if (!"ACTIVE".equalsIgnoreCase(j.getStatus())) continue;
            if (featuredOnly && !j.isFeatured()) continue;
            boolean matches = true;

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.toLowerCase();
                boolean titleMatch = j.getTitle().toLowerCase().contains(kw);
                boolean descMatch = j.getDescription().toLowerCase().contains(kw);
                boolean reqMatch = j.getRequirements() != null && j.getRequirements().toLowerCase().contains(kw);
                boolean compMatch = j.getCompanyName() != null && j.getCompanyName().toLowerCase().contains(kw);
                if (!titleMatch && !descMatch && !reqMatch && !compMatch) matches = false;
            }

            if (categoryId > 0 && j.getCategoryId() != categoryId) {
                matches = false;
            }

            if (location != null && !location.trim().isEmpty()) {
                if (!j.getLocation().toLowerCase().contains(location.toLowerCase())) {
                    matches = false;
                }
            }

            if (jobType != null && !jobType.trim().isEmpty() && !"ALL".equalsIgnoreCase(jobType)) {
                if (!j.getJobType().equalsIgnoreCase(jobType)) {
                    matches = false;
                }
            }

            if (matches) {
                list.add(j);
            }
        }
        return list;
    }

    public Job getJobById(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name, " +
                         "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.id) as app_count, " +
                         "(SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') FROM job_skills js JOIN skills s ON js.skill_id = s.id WHERE js.job_id = j.id) as skills_csv " +
                         "FROM jobs j " +
                         "JOIN companies c ON j.company_id = c.id " +
                         "JOIN job_categories cat ON j.category_id = cat.id " +
                         "WHERE j.id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    return mapJob(rs);
                }
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (Job j : mockJobs) {
            if (j.getId() == id) return j;
        }
        return null;
    }

    public List<Job> getJobsByRecruiter(int recruiterId) {
        List<Job> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name, " +
                         "(SELECT COUNT(*) FROM applications a WHERE a.job_id = j.id) as app_count, " +
                         "(SELECT GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') FROM job_skills js JOIN skills s ON js.skill_id = s.id WHERE js.job_id = j.id) as skills_csv " +
                         "FROM jobs j " +
                         "JOIN companies c ON j.company_id = c.id " +
                         "JOIN job_categories cat ON j.category_id = cat.id " +
                         "WHERE j.recruiter_id = ? " +
                         "ORDER BY j.created_at DESC";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, recruiterId);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    list.add(mapJob(rs));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (Job j : mockJobs) {
            if (j.getRecruiterId() == recruiterId) list.add(j);
        }
        return list;
    }

    public boolean createJob(Job job) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO jobs (company_id, recruiter_id, category_id, title, description, requirements, location, job_type, salary_range, experience_level, status, is_featured, deadline) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setInt(1, job.getCompanyId());
                    pstmt.setInt(2, job.getRecruiterId());
                    pstmt.setInt(3, job.getCategoryId());
                    pstmt.setString(4, job.getTitle());
                    pstmt.setString(5, job.getDescription());
                    pstmt.setString(6, job.getRequirements());
                    pstmt.setString(7, job.getLocation());
                    pstmt.setString(8, job.getJobType());
                    pstmt.setString(9, job.getSalaryRange());
                    pstmt.setString(10, job.getExperienceLevel());
                    pstmt.setString(11, job.getStatus() != null ? job.getStatus() : "ACTIVE");
                    pstmt.setBoolean(12, job.isFeatured());
                    setOptionalDate(pstmt, 13, job.getDeadline());
                    int rows = pstmt.executeUpdate();
                    if (rows > 0) {
                        try (ResultSet rs = pstmt.getGeneratedKeys()) {
                            if (rs.next()) {
                                job.setId(rs.getInt(1));
                                saveJobSkills(conn, job.getId(), job.getSkillsCsv());
                            }
                        }
                        conn.commit();
                        return true;
                    }
                    conn.rollback();
                    return false;
                }
            } catch (SQLException e) {
                rollbackQuietly(conn);
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        job.setId(mockJobs.size() + 1);
        job.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        if (job.getCompanyName() == null) job.setCompanyName("TechCorp Innovations");
        if (job.getCategoryName() == null) job.setCategoryName("Software Engineering");
        mockJobs.add(job);
        return true;
    }

    public boolean updateJob(Job job) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE jobs SET title = ?, category_id = ?, description = ?, requirements = ?, location = ?, job_type = ?, salary_range = ?, experience_level = ?, is_featured = ?, deadline = ? WHERE id = ?";
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setString(1, job.getTitle());
                    pstmt.setInt(2, job.getCategoryId());
                    pstmt.setString(3, job.getDescription());
                    pstmt.setString(4, job.getRequirements());
                    pstmt.setString(5, job.getLocation());
                    pstmt.setString(6, job.getJobType());
                    pstmt.setString(7, job.getSalaryRange());
                    pstmt.setString(8, job.getExperienceLevel());
                    pstmt.setBoolean(9, job.isFeatured());
                    setOptionalDate(pstmt, 10, job.getDeadline());
                    pstmt.setInt(11, job.getId());
                    boolean updated = pstmt.executeUpdate() > 0;
                    if (updated && job.getSkillsCsv() != null) {
                        saveJobSkills(conn, job.getId(), job.getSkillsCsv());
                    }
                    conn.commit();
                    return updated;
                }
            } catch (SQLException e) {
                rollbackQuietly(conn);
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (int i = 0; i < mockJobs.size(); i++) {
            if (mockJobs.get(i).getId() == job.getId()) {
                mockJobs.set(i, job);
                return true;
            }
        }
        return false;
    }

    private static void setOptionalDate(PreparedStatement ps, int index, String rawDate) throws SQLException {
        if (rawDate != null && rawDate.trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
            ps.setDate(index, java.sql.Date.valueOf(rawDate.trim()));
        } else {
            ps.setNull(index, Types.DATE);
        }
    }

    private static void rollbackQuietly(Connection conn) {
        try {
            if (conn != null && !conn.getAutoCommit()) conn.rollback();
        } catch (SQLException ignored) {}
    }

    private void saveJobSkills(Connection conn, int jobId, String skillsCsv) throws SQLException {
        if (skillsCsv == null || skillsCsv.trim().isEmpty()) return;
        try (PreparedStatement del = conn.prepareStatement("DELETE FROM job_skills WHERE job_id = ?")) {
            del.setInt(1, jobId);
            del.executeUpdate();
        }
        for (String raw : skillsCsv.split(",")) {
            String clean = raw.trim();
            if (!clean.isEmpty()) {
                int skillId = UserDAO.findOrCreateSkillId(conn, clean);
                if (skillId > 0) {
                    try (PreparedStatement ins = conn.prepareStatement("INSERT IGNORE INTO job_skills (job_id, skill_id, is_required) VALUES (?, ?, TRUE)")) {
                        ins.setInt(1, jobId);
                        ins.setInt(2, skillId);
                        ins.executeUpdate();
                    }
                }
            }
        }
    }

    public boolean deleteJob(int id) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "DELETE FROM jobs WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setInt(1, id);
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        return mockJobs.removeIf(j -> j.getId() == id);
    }

    public boolean updateJobStatus(int id, String status) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE jobs SET status = ? WHERE id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, status);
                pstmt.setInt(2, id);
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        for (Job j : mockJobs) {
            if (j.getId() == id) {
                j.setStatus(status);
                return true;
            }
        }
        return false;
    }

    public List<Job> getRecentJobs(int limit) {
        List<Job> all = getAllJobs();
        return all.subList(0, Math.min(limit, all.size()));
    }

    private Job mapJob(ResultSet rs) throws SQLException {
        Job j = new Job();
        j.setId(rs.getInt("id"));
        j.setCompanyId(rs.getInt("company_id"));
        j.setRecruiterId(rs.getInt("recruiter_id"));
        j.setCategoryId(rs.getInt("category_id"));
        j.setTitle(rs.getString("title"));
        j.setDescription(rs.getString("description"));
        j.setRequirements(rs.getString("requirements"));
        j.setLocation(rs.getString("location"));
        j.setJobType(rs.getString("job_type"));
        j.setSalaryRange(rs.getString("salary_range"));
        j.setExperienceLevel(rs.getString("experience_level"));
        j.setStatus(rs.getString("status"));
        j.setCreatedAt(rs.getTimestamp("created_at"));
        try { j.setFeatured(rs.getBoolean("is_featured")); } catch (SQLException ignored) {}
        try {
            java.sql.Date dl = rs.getDate("deadline");
            if (dl != null) j.setDeadline(dl.toString());
        } catch (SQLException ignored) {}
        try { j.setSkillsCsv(rs.getString("skills_csv")); } catch (SQLException ignored) {}
        try {
            j.setCompanyName(rs.getString("company_name"));
            j.setCompanyLogo(rs.getString("company_logo"));
            j.setCategoryName(rs.getString("category_name"));
            j.setApplicantCount(rs.getInt("app_count"));
        } catch (SQLException ignored) {}
        return j;
    }
}
