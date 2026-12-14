package com.careerconnect.dao;

import com.careerconnect.model.Job;
import com.careerconnect.model.SavedJob;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SavedJobDAO {

    private static final List<SavedJob> mockSaved = new ArrayList<>();

    static {
        SavedJob s1 = new SavedJob();
        s1.setId(1);
        s1.setUserId(4);
        s1.setJobId(4);
        s1.setSavedAt(new Timestamp(System.currentTimeMillis()));
        mockSaved.add(s1);
    }

    public boolean saveJob(int userId, int jobId) {
        if (isJobSaved(userId, jobId)) return true;
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT IGNORE INTO saved_jobs (user_id, job_id) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, jobId);
                ps.executeUpdate();
                return true;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        SavedJob sj = new SavedJob();
        sj.setId(mockSaved.size() + 1);
        sj.setUserId(userId);
        sj.setJobId(jobId);
        sj.setSavedAt(new Timestamp(System.currentTimeMillis()));
        mockSaved.add(sj);
        return true;
    }

    public boolean removeSavedJob(int userId, int jobId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "DELETE FROM saved_jobs WHERE user_id = ? AND job_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, jobId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockSaved.removeIf(s -> s.getUserId() == userId && s.getJobId() == jobId);
    }

    public boolean isJobSaved(int userId, int jobId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT id FROM saved_jobs WHERE user_id = ? AND job_id = ?")) {
                ps.setInt(1, userId);
                ps.setInt(2, jobId);
                ResultSet rs = ps.executeQuery();
                return rs.next();
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        return mockSaved.stream().anyMatch(s -> s.getUserId() == userId && s.getJobId() == jobId);
    }

    public List<SavedJob> getSavedJobsByUser(int userId) {
        List<SavedJob> list = new ArrayList<>();
        JobDAO jobDAO = new JobDAO();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT s.id, s.user_id, s.job_id, s.saved_at FROM saved_jobs s WHERE s.user_id = ? ORDER BY s.saved_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    SavedJob sj = new SavedJob();
                    sj.setId(rs.getInt("id"));
                    sj.setUserId(rs.getInt("user_id"));
                    sj.setJobId(rs.getInt("job_id"));
                    sj.setSavedAt(rs.getTimestamp("saved_at"));
                    Job job = jobDAO.getJobById(sj.getJobId());
                    if (job != null) {
                        sj.setJob(job);
                        list.add(sj);
                    }
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (SavedJob s : mockSaved) {
            if (s.getUserId() == userId) {
                Job job = jobDAO.getJobById(s.getJobId());
                if (job != null) {
                    SavedJob copy = new SavedJob();
                    copy.setId(s.getId());
                    copy.setUserId(s.getUserId());
                    copy.setJobId(s.getJobId());
                    copy.setSavedAt(s.getSavedAt());
                    copy.setJob(job);
                    list.add(copy);
                }
            }
        }
        return list;
    }
}
