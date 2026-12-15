package com.careerconnect.dao;

import com.careerconnect.model.Interview;
import com.careerconnect.model.InterviewFeedback;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InterviewDAO {

    private static final List<Interview> mockInterviews = new ArrayList<>();
    private static final List<InterviewFeedback> mockFeedback = new ArrayList<>();

    static {
        Interview iv = new Interview();
        iv.setId(1);
        iv.setApplicationId(2);
        iv.setJobId(3);
        iv.setCandidateId(5);
        iv.setRecruiterId(2);
        iv.setScheduledAt(new Timestamp(System.currentTimeMillis() + 3L * 24 * 3600 * 1000));
        iv.setMode("VIDEO");
        iv.setMeetingLink("https://meet.careerconnect.ai/globalsoft-data-round1");
        iv.setLocation("Online Video Room");
        iv.setStatus("SCHEDULED");
        iv.setNotes("Technical round covering SQL window functions and Python data cleaning.");
        iv.setJobTitle("Junior Data Analyst");
        iv.setCompanyName("GlobalSoft Solutions");
        iv.setCandidateName("Sarah Miller");
        iv.setCandidateEmail("sarah.m@college.edu");
        mockInterviews.add(iv);
    }

    public boolean scheduleInterview(Interview iv) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO interviews (application_id, job_id, candidate_id, recruiter_id, scheduled_at, mode, meeting_link, location, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, iv.getApplicationId());
                ps.setInt(2, iv.getJobId());
                ps.setInt(3, iv.getCandidateId());
                ps.setInt(4, iv.getRecruiterId());
                ps.setTimestamp(5, iv.getScheduledAt());
                ps.setString(6, iv.getMode() != null ? iv.getMode() : "VIDEO");
                ps.setString(7, iv.getMeetingLink());
                ps.setString(8, iv.getLocation());
                ps.setString(9, "SCHEDULED");
                ps.setString(10, iv.getNotes());
                if (ps.executeUpdate() > 0) {
                    ResultSet rs = ps.getGeneratedKeys();
                    if (rs.next()) iv.setId(rs.getInt(1));
                    return true;
                }
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        iv.setId(mockInterviews.size() + 1);
        iv.setStatus("SCHEDULED");
        iv.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockInterviews.add(0, iv);
        return true;
    }

    public List<Interview> getInterviewsByRecruiter(int recruiterId) {
        List<Interview> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT i.*, j.title as job_title, c.name as company_name, u.name as cand_name, u.email as cand_email, " +
                    "(SELECT CONCAT(f.recommendation, ' (', f.rating, '/5)') FROM interview_feedback f WHERE f.interview_id = i.id ORDER BY f.created_at DESC LIMIT 1) as fb_summary " +
                    "FROM interviews i " +
                    "JOIN jobs j ON i.job_id = j.id " +
                    "JOIN companies c ON j.company_id = c.id " +
                    "JOIN users u ON i.candidate_id = u.id " +
                    "WHERE i.recruiter_id = ? ORDER BY i.scheduled_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, recruiterId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) list.add(mapInterview(rs));
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Interview iv : mockInterviews) {
            if (iv.getRecruiterId() == recruiterId) list.add(iv);
        }
        return list;
    }

    public List<Interview> getInterviewsByCandidate(int candidateId) {
        List<Interview> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT i.*, j.title as job_title, c.name as company_name, u.name as cand_name, u.email as cand_email, " +
                    "(SELECT CONCAT(f.recommendation, ' (', f.rating, '/5)') FROM interview_feedback f WHERE f.interview_id = i.id ORDER BY f.created_at DESC LIMIT 1) as fb_summary " +
                    "FROM interviews i " +
                    "JOIN jobs j ON i.job_id = j.id " +
                    "JOIN companies c ON j.company_id = c.id " +
                    "JOIN users u ON i.candidate_id = u.id " +
                    "WHERE i.candidate_id = ? ORDER BY i.scheduled_at DESC";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, candidateId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) list.add(mapInterview(rs));
                return list;
            } catch (SQLException e) {
                e.printStackTrace();
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Interview iv : mockInterviews) {
            if (iv.getCandidateId() == candidateId) list.add(iv);
        }
        return list;
    }

    public Interview getInterviewById(int interviewId) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "SELECT i.*, j.title as job_title, c.name as company_name, u.name as cand_name, u.email as cand_email, " +
                    "NULL as fb_summary " +
                    "FROM interviews i JOIN jobs j ON i.job_id = j.id JOIN companies c ON j.company_id = c.id " +
                    "JOIN users u ON i.candidate_id = u.id WHERE i.id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, interviewId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return mapInterview(rs);
                return null;
            } catch (SQLException e) {
                e.printStackTrace();
                return null;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Interview iv : mockInterviews) {
            if (iv.getId() == interviewId) return iv;
        }
        return null;
    }

    public boolean updateInterview(int interviewId, Timestamp scheduledAt, String mode, String meetingLink, String location, String status, String notes) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "UPDATE interviews SET scheduled_at = ?, mode = ?, meeting_link = ?, location = ?, status = ?, notes = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTimestamp(1, scheduledAt);
                ps.setString(2, mode);
                ps.setString(3, meetingLink);
                ps.setString(4, location);
                ps.setString(5, status);
                ps.setString(6, notes);
                ps.setInt(7, interviewId);
                return ps.executeUpdate() > 0;
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            } finally {
                DBConnection.closeConnection(conn);
            }
        }
        for (Interview iv : mockInterviews) {
            if (iv.getId() == interviewId) {
                if (scheduledAt != null) iv.setScheduledAt(scheduledAt);
                if (mode != null && !mode.isBlank()) iv.setMode(mode);
                if (meetingLink != null) iv.setMeetingLink(meetingLink);
                if (location != null) iv.setLocation(location);
                if (status != null && !status.isBlank()) iv.setStatus(status);
                if (notes != null) iv.setNotes(notes);
                return true;
            }
        }
        return false;
    }

    public boolean addInterviewFeedback(InterviewFeedback fb) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            String sql = "INSERT INTO interview_feedback (interview_id, recruiter_id, rating, technical_score, communication_score, feedback_text, recommendation) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try {
                conn.setAutoCommit(false);
                try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, fb.getInterviewId());
                    ps.setInt(2, fb.getRecruiterId());
                    ps.setInt(3, fb.getRating());
                    ps.setInt(4, fb.getTechnicalScore());
                    ps.setInt(5, fb.getCommunicationScore());
                    ps.setString(6, fb.getFeedbackText());
                    ps.setString(7, fb.getRecommendation());
                    if (ps.executeUpdate() > 0) {
                        try (PreparedStatement upd = conn.prepareStatement("UPDATE interviews SET status = 'COMPLETED' WHERE id = ?")) {
                            upd.setInt(1, fb.getInterviewId());
                            upd.executeUpdate();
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
        fb.setId(mockFeedback.size() + 1);
        fb.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        mockFeedback.add(fb);
        for (Interview iv : mockInterviews) {
            if (iv.getId() == fb.getInterviewId()) {
                iv.setStatus("COMPLETED");
                iv.setFeedbackSummary(fb.getRecommendation() + " (" + fb.getRating() + "/5)");
            }
        }
        return true;
    }

    private Interview mapInterview(ResultSet rs) throws SQLException {
        Interview iv = new Interview();
        iv.setId(rs.getInt("id"));
        iv.setApplicationId(rs.getInt("application_id"));
        iv.setJobId(rs.getInt("job_id"));
        iv.setCandidateId(rs.getInt("candidate_id"));
        iv.setRecruiterId(rs.getInt("recruiter_id"));
        iv.setScheduledAt(rs.getTimestamp("scheduled_at"));
        iv.setMode(rs.getString("mode"));
        iv.setMeetingLink(rs.getString("meeting_link"));
        iv.setLocation(rs.getString("location"));
        iv.setStatus(rs.getString("status"));
        iv.setNotes(rs.getString("notes"));
        iv.setCreatedAt(rs.getTimestamp("created_at"));
        try {
            iv.setJobTitle(rs.getString("job_title"));
            iv.setCompanyName(rs.getString("company_name"));
            iv.setCandidateName(rs.getString("cand_name"));
            iv.setCandidateEmail(rs.getString("cand_email"));
            iv.setFeedbackSummary(rs.getString("fb_summary"));
        } catch (SQLException ignored) {}
        return iv;
    }
}
