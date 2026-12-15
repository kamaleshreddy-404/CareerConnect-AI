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
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT s.id, s.user_id, s.job_id, s.saved_at, j.*, c.name as company_name, c.logo as company_logo, cat.name as category_name " +
                    "FROM saved_jobs s JOIN jobs j ON s.job_id = j.id " +
                    "JOIN companies c ON j.company_id = c.id " +
                    "JOIN job_categories cat ON j.category_id = cat.id " +
                    "WHERE s.user_id = ? ORDER BY s.saved_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    SavedJob sj = new SavedJob();
                    sj.setId(rs.getInt("id"));
                    sj.setUserId(rs.getInt("user_id"));
                    sj.setJobId(rs.getInt("job_id"));
                    sj.setSavedAt(rs.getTimestamp("saved_at"));
                    Job job = new Job();
                    job.setId(rs.getInt("job_id"));
                    job.setCompanyId(rs.getInt("company_id"));
                    job.setRecruiterId(rs.getInt("recruiter_id"));
                    job.setCategoryId(rs.getInt("category_id"));
                    job.setTitle(rs.getString("title"));
                    job.setDescription(rs.getString("description"));
                    job.setRequirements(rs.getString("requirements"));
                    job.setLocation(rs.getString("location"));
                    job.setJobType(rs.getString("job_type"));
                    job.setSalaryRange(rs.getString("salary_range"));
                    job.setExperienceLevel(rs.getString("experience_level"));
                    job.setStatus(rs.getString("status"));
                    job.setCompanyName(rs.getString("company_name"));
                    job.setCompanyLogo(rs.getString("company_logo"));
                    job.setCategoryName(rs.getString("category_name"));
                    sj.setJob(job);
                    list.add(sj);
                }
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        JobDAO jobDAO = new JobDAO();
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
