package com.careerconnect.dao;

import com.careerconnect.model.JobRecommendation;
import com.careerconnect.model.SkillGapReport;

import java.sql.*;
import java.util.*;

public class CareerIntelligenceDAO {

    private static final List<JobRecommendation> mockRecommendations = new ArrayList<>();
    private static final List<SkillGapReport> mockSkillGaps = new ArrayList<>();
    private static final Map<Integer, Set<String>> mockPrepCompleted = new HashMap<>();

    public void saveRecommendations(int userId, List<JobRecommendation> recs) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO job_recommendations (user_id, job_id, match_percentage, matched_skills, missing_skills, explanation) " +
                    "VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE match_percentage=VALUES(match_percentage), matched_skills=VALUES(matched_skills), missing_skills=VALUES(missing_skills), explanation=VALUES(explanation), recommended_at=CURRENT_TIMESTAMP";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (JobRecommendation r : recs) {
                    ps.setInt(1, userId);
                    ps.setInt(2, r.getJobId());
                    ps.setInt(3, r.getMatchPercentage());
                    ps.setString(4, r.getMatchedSkills());
                    ps.setString(5, r.getMissingSkills());
                    ps.setString(6, r.getExplanation());
                    ps.addBatch();
                }
                ps.executeBatch();
                return;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        mockRecommendations.removeIf(r -> r.getUserId() == userId);
        mockRecommendations.addAll(recs);
    }

    public boolean saveSkillGapReport(SkillGapReport report) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO skill_gap_analysis (user_id, target_role, existing_skills, matched_skills, missing_skills, progress_percentage, roadmap_json) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, report.getUserId());
                ps.setString(2, report.getTargetRole());
                ps.setString(3, report.getExistingSkills());
                ps.setString(4, report.getMatchedSkills());
                ps.setString(5, report.getMissingSkills());
                ps.setInt(6, report.getProgressPercentage());
                ps.setString(7, report.getRoadmapJson());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) report.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        report.setId(mockSkillGaps.size() + 1);
        report.setAnalyzedAt(new Timestamp(System.currentTimeMillis()));
        mockSkillGaps.add(0, report);
        return true;
    }

    public List<SkillGapReport> getSkillGapHistory(int userId) {
        List<SkillGapReport> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT * FROM skill_gap_analysis WHERE user_id = ? ORDER BY analyzed_at DESC LIMIT 10";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    SkillGapReport r = new SkillGapReport();
                    r.setId(rs.getInt("id"));
                    r.setUserId(rs.getInt("user_id"));
                    r.setTargetRole(rs.getString("target_role"));
                    r.setExistingSkills(rs.getString("existing_skills"));
                    r.setMatchedSkills(rs.getString("matched_skills"));
                    r.setMissingSkills(rs.getString("missing_skills"));
                    r.setProgressPercentage(rs.getInt("progress_percentage"));
                    r.setRoadmapJson(rs.getString("roadmap_json"));
                    r.setAnalyzedAt(rs.getTimestamp("analyzed_at"));
                    list.add(r);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (SkillGapReport r : mockSkillGaps) {
            if (r.getUserId() == userId) list.add(r);
        }
        return list;
    }

    public Set<String> getCompletedPrepKeys(int userId) {
        Set<String> keys = new HashSet<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT question_key FROM interview_prep_progress WHERE user_id = ? AND is_completed = TRUE";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) keys.add(rs.getString("question_key"));
                return keys;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return new HashSet<>(mockPrepCompleted.getOrDefault(userId, Collections.emptySet()));
    }

    public boolean togglePrepQuestion(int userId, String category, String questionKey, boolean completed) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO interview_prep_progress (user_id, category, question_key, is_completed) VALUES (?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE is_completed = VALUES(is_completed)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setString(2, category);
                ps.setString(3, questionKey);
                ps.setBoolean(4, completed);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        Set<String> set = mockPrepCompleted.computeIfAbsent(userId, k -> new HashSet<>());
        if (completed) set.add(questionKey);
        else set.remove(questionKey);
        return true;
    }
}
