package com.careerconnect.controller;

import com.careerconnect.model.*;
import com.careerconnect.service.RecruiterService;
import com.careerconnect.util.SecurityUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Map;

@WebServlet("/recruiter/*")
public class RecruiterServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final RecruiterService recruiterService = new RecruiterService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Integer recruiterIdObj = (Integer) session.getAttribute("recruiterId");
        int recruiterId = recruiterIdObj != null ? recruiterIdObj : 1;

        if ("/export-applicants".equals(path)) {
            String csv = recruiterService.exportApplicantsCsv(recruiterId);
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"applicants_export.csv\"");
            PrintWriter out = response.getWriter();
            out.print(csv);
            out.flush();
        } else if ("/candidate-profile".equals(path)) {
            int candidateId = Integer.parseInt(request.getParameter("userId"));
            Map<String, Object> profile = recruiterService.getCandidateFullView(candidateId);
            // Strip sensitive password before returning JSON
            if (profile.get("user") instanceof User) {
                User orig = (User) profile.get("user");
                User safe = new User(orig.getId(), orig.getName(), orig.getEmail(), "", orig.getPhone(), orig.getRole(), orig.getBio(), orig.getProfilePic(), orig.getCreatedAt());
                safe.setHeadline(orig.getHeadline());
                safe.setLocation(orig.getLocation());
                safe.setLinkedinUrl(orig.getLinkedinUrl());
                safe.setGithubUrl(orig.getGithubUrl());
                profile.put("user", safe);
            }
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            PrintWriter out = response.getWriter();
            out.print(gson.toJson(profile));
            out.flush();
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/status";

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String clientIp = SecurityUtil.getClientIp(request);
        Integer recruiterIdObj = (Integer) session.getAttribute("recruiterId");
        int recruiterId = recruiterIdObj != null ? recruiterIdObj : 1;

        switch (path) {
            case "/update-application":
                updateApplicationStatus(request, response, user.getId(), clientIp);
                break;
            case "/schedule-interview":
                scheduleInterview(request, response, recruiterId, user.getId(), clientIp);
                break;
            case "/interview-feedback":
                submitInterviewFeedback(request, response, recruiterId, user.getId(), clientIp);
                break;
            case "/company/update":
                updateCompany(request, response, session, user.getId(), clientIp);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp");
                break;
        }
    }

    private void updateApplicationStatus(HttpServletRequest request, HttpServletResponse response, int actorUserId, String clientIp)
            throws IOException {
        int appId = Integer.parseInt(request.getParameter("applicationId"));
        String status = request.getParameter("status");
        String notes = request.getParameter("notes");

        if (recruiterService.updateApplicationStatus(appId, status, notes, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=status_updated");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=error");
        }
    }

    private void scheduleInterview(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        int applicationId = Integer.parseInt(request.getParameter("applicationId"));
        String scheduledAtStr = request.getParameter("scheduledAt"); // yyyy-MM-ddTHH:mm
        String mode = request.getParameter("mode");
        String meetingLink = SecurityUtil.nonNull(request.getParameter("meetingLink"));
        String location = SecurityUtil.nonNull(request.getParameter("location"));
        String notes = SecurityUtil.nonNull(request.getParameter("notes"));

        Timestamp scheduledTs;
        try {
            scheduledTs = Timestamp.valueOf(LocalDateTime.parse(scheduledAtStr));
        } catch (Exception e) {
            scheduledTs = new Timestamp(System.currentTimeMillis() + 24L * 3600L * 1000L);
        }

        Interview iv = new Interview();
        iv.setApplicationId(applicationId);
        iv.setRecruiterId(recruiterId);
        iv.setScheduledAt(scheduledTs);
        iv.setMode(mode != null ? mode : "VIDEO");
        iv.setMeetingLink(meetingLink);
        iv.setLocation(location);
        iv.setNotes(notes);

        if (recruiterService.scheduleInterview(iv, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=interview_scheduled#interviews");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=error");
        }
    }

    private void submitInterviewFeedback(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        InterviewFeedback fb = new InterviewFeedback();
        fb.setInterviewId(Integer.parseInt(request.getParameter("interviewId")));
        fb.setRecruiterId(recruiterId);
        fb.setRating(Integer.parseInt(request.getParameter("rating")));
        fb.setTechnicalScore(Integer.parseInt(request.getParameter("technicalScore")));
        fb.setCommunicationScore(Integer.parseInt(request.getParameter("communicationScore")));
        fb.setRecommendation(request.getParameter("recommendation"));
        fb.setFeedbackText(SecurityUtil.nonNull(request.getParameter("feedbackText")));

        recruiterService.submitInterviewFeedback(fb, actorUserId, clientIp);
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=feedback_saved#interviews");
    }

    private void updateCompany(HttpServletRequest request, HttpServletResponse response, HttpSession session, int actorUserId, String clientIp)
            throws IOException {
        Integer companyId = (Integer) session.getAttribute("companyId");
        int cid = (companyId != null) ? companyId : 1;
        Company c = recruiterService.getCompany(cid);
        if (c != null) {
            c.setName(SecurityUtil.nonNull(request.getParameter("name")));
            c.setWebsite(SecurityUtil.nonNull(request.getParameter("website")));
            c.setLocation(SecurityUtil.nonNull(request.getParameter("location")));
            c.setIndustry(SecurityUtil.nonNull(request.getParameter("industry")));
            c.setDescription(SecurityUtil.nonNull(request.getParameter("description")));
            recruiterService.updateCompany(c, actorUserId, clientIp);
        }
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=company_updated#company");
    }
}
