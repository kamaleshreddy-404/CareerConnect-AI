package com.careerconnect.dao;

import com.careerconnect.model.Resume;
import com.careerconnect.model.ResumeAnalysis;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResumeDAO {

    private static final List<Resume> mockResumes = new ArrayList<>();
    private static final List<ResumeAnalysis> mockAnalyses = new ArrayList<>();

    static {
        Resume r1 = new Resume();
        r1.setId(1);
        r1.setUserId(4);
        r1.setFileName("alex_johnson_resume.pdf");
        r1.setFilePath("uploads/resumes/alex_johnson_resume.pdf");
        r1.setPrimary(true);
        r1.setAiScore(86);
        r1.setAiFeedback("Strong Java, Servlets, MySQL & React base. Consider adding Spring Boot and Docker metrics.");
        r1.setUploadedAt(new Timestamp(System.currentTimeMillis()));
        mockResumes.add(r1);

        Resume r2 = new Resume();
        r2.setId(2);
        r2.setUserId(5);
        r2.setFileName("sarah_miller_resume.pdf");
        r2.setFilePath("uploads/resumes/sarah_miller_resume.pdf");
        r2.setPrimary(true);
        r2.setAiScore(92);
        r2.setAiFeedback("Excellent Python, ML, and SQL skills with quantified project impact.");
        r2.setUploadedAt(new Timestamp(System.currentTimeMillis()));
        mockResumes.add(r2);

        ResumeAnalysis ra = new ResumeAnalysis();
        ra.setId(1);
        ra.setUserId(4);
        ra.setResumeId(1);
        ra.setFileName("alex_johnson_resume.pdf");
        ra.setTargetRole("Software Engineer");
        ra.setAtsScore(86);
        ra.setMatchedKeywords("java,react,mysql,servlets,rest api,git,html/css/js");
        ra.setMissingKeywords("spring boot,docker,data structures");
        ra.setTechnicalSkills("Java, MySQL, React, HTML/CSS/JS, Servlets & JSP, Git");
        ra.setSectionFeedback("Summary: Clear goal|Skills: Well organized|Experience: Quantified internship impact|Projects: Full-stack proof present");
        ra.setSuggestions("Add Spring Boot and Docker hands-on examples.|Include latency or throughput metrics in project bullets.");
        ra.setAnalysisSource("RULE_BASED_ATS");
        ra.setAnalyzedAt(new Timestamp(System.currentTimeMillis()));
        mockAnalyses.add(ra);
    }

    public boolean saveResume(Resume r) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                conn.setAutoCommit(false);
                if (r.isPrimary()) {
                    try (PreparedStatement clear = conn.prepareStatement("UPDATE resume SET is_primary = FALSE WHERE user_id = ?")) {
                        clear.setInt(1, r.getUserId());
                        clear.executeUpdate();
                    }
                }
                String sql = "INSERT INTO resume (user_id, file_name, file_path, is_primary, extracted_text, ai_score, ai_feedback) VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, r.getUserId());
                    ps.setString(2, r.getFileName());
                    ps.setString(3, r.getFilePath());
                    ps.setBoolean(4, r.isPrimary());
                    ps.setString(5, r.getExtractedText());
                    ps.setInt(6, r.getAiScore());
                    ps.setString(7, r.getAiFeedback());
                    if (ps.executeUpdate() > 0) {
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) r.setId(rs.getInt(1));
                        }
                        conn.commit();
                        return true;
                    }
                    conn.rollback();
                    return false;
                }
            } catch (SQLException e) {
                try { if (!conn.getAutoCommit()) conn.rollback(); } catch (SQLException ignored) {}
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }

        if (r.isPrimary()) {
            for (Resume existing : mockResumes) {
                if (existing.getUserId() == r.getUserId()) existing.setPrimary(false);
            }
        }
        r.setId(mockResumes.size() + 1);
        r.setUploadedAt(new Timestamp(System.currentTimeMillis()));
        mockResumes.add(0, r);
        return true;
    }

    public List<Resume> getResumesByUser(int userId) {
        List<Resume> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM resume WHERE user_id = ? ORDER BY is_primary DESC, uploaded_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    Resume r = new Resume();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setFileName(rs.getString("file_name"));
                    r.setFilePath(rs.getString("file_path"));
                    r.setPrimary(rs.getBoolean("is_primary"));
                    r.setExtractedText(rs.getString("extracted_text"));
                    r.setUploadedAt(rs.getTimestamp("uploaded_at"));
                    r.setAiScore(rs.getInt("ai_score"));
                    r.setAiFeedback(rs.getString("ai_feedback"));
                    list.add(r);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Resume r : mockResumes) {
            if (r.getUserId() == userId) list.add(r);
        }
        return list;
    }

    public Resume getPrimaryResume(int userId) {
        List<Resume> list = getResumesByUser(userId);
        for (Resume r : list) {
            if (r.isPrimary()) return r;
        }
        return list.isEmpty() ? null : list.get(0);
    }

    public boolean deleteResume(int resumeId, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM resume WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, resumeId);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockResumes.removeIf(r -> r.getId() == resumeId && r.getUserId() == userId);
    }

    public boolean userOwnsResumeFile(int userId, String fileName) {
        if (fileName == null) return false;
        for (Resume r : getResumesByUser(userId)) {
            if (fileName.equals(r.getFileName()) || (r.getFilePath() != null && r.getFilePath().endsWith(fileName))) {
                return true;
            }
        }
        return false;
    }

    public boolean saveResumeAnalysis(ResumeAnalysis ra) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO resume_analysis (user_id, resume_id, file_name, target_role, ats_score, matched_keywords, missing_keywords, technical_skills, section_feedback, suggestions, analysis_source) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, ra.getUserId());
                if (ra.getResumeId() != null) ps.setInt(2, ra.getResumeId());
                else ps.setNull(2, Types.INTEGER);
                ps.setString(3, ra.getFileName());
                ps.setString(4, ra.getTargetRole());
                ps.setInt(5, ra.getAtsScore());
                ps.setString(6, ra.getMatchedKeywords());
                ps.setString(7, ra.getMissingKeywords());
                ps.setString(8, ra.getTechnicalSkills());
                ps.setString(9, ra.getSectionFeedback());
                ps.setString(10, ra.getSuggestions());
                ps.setString(11, ra.getAnalysisSource());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) ra.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        ra.setId(mockAnalyses.size() + 1);
        ra.setAnalyzedAt(new Timestamp(System.currentTimeMillis()));
        mockAnalyses.add(0, ra);
        return true;
    }

    public List<ResumeAnalysis> getAnalysisHistory(int userId) {
        List<ResumeAnalysis> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM resume_analysis WHERE user_id = ? ORDER BY analyzed_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    list.add(mapAnalysis(rs));
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (ResumeAnalysis ra : mockAnalyses) {
            if (ra.getUserId() == userId) list.add(ra);
        }
        return list;
    }

    public boolean setPrimaryResume(int resumeId, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement clear = conn.prepareStatement("UPDATE resume SET is_primary = FALSE WHERE user_id = ?")) {
                    clear.setInt(1, userId);
                    clear.executeUpdate();
                }
                try (PreparedStatement set = conn.prepareStatement("UPDATE resume SET is_primary = TRUE WHERE id = ? AND user_id = ?")) {
                    set.setInt(1, resumeId);
                    set.setInt(2, userId);
                    boolean ok = set.executeUpdate() > 0;
                    if (ok) conn.commit();
                    else conn.rollback();
                    return ok;
                }
            } catch (SQLException e) {
                try { if (!conn.getAutoCommit()) conn.rollback(); } catch (SQLException ignored) {}
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        boolean found = false;
        for (Resume r : mockResumes) {
            if (r.getUserId() == userId) {
                boolean match = r.getId() == resumeId;
                r.setPrimary(match);
                if (match) found = true;
            }
        }
        return found;
    }

    public boolean deleteAnalysis(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM resume_analysis WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockAnalyses.removeIf(ra -> ra.getId() == id && ra.getUserId() == userId);
    }

    public ResumeAnalysis getAnalysisById(int id, int userId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM resume_analysis WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return mapAnalysis(rs);
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (ResumeAnalysis ra : mockAnalyses) {
            if (ra.getId() == id && ra.getUserId() == userId) return ra;
        }
        return null;
    }

    private ResumeAnalysis mapAnalysis(ResultSet rs) throws SQLException {
        ResumeAnalysis ra = new ResumeAnalysis();
        ra.setId(rs.getInt("id"));
        ra.setUserId(rs.getInt("user_id"));
        int rId = rs.getInt("resume_id");
        ra.setResumeId(rs.wasNull() ? null : rId);
        ra.setFileName(rs.getString("file_name"));
        ra.setTargetRole(rs.getString("target_role"));
        ra.setAtsScore(rs.getInt("ats_score"));
        ra.setMatchedKeywords(rs.getString("matched_keywords"));
        ra.setMissingKeywords(rs.getString("missing_keywords"));
        ra.setTechnicalSkills(rs.getString("technical_skills"));
        ra.setSectionFeedback(rs.getString("section_feedback"));
        ra.setSuggestions(rs.getString("suggestions"));
        ra.setAnalysisSource(rs.getString("analysis_source"));
        ra.setAnalyzedAt(rs.getTimestamp("analyzed_at"));
        return ra;
    }
}
