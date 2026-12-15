package com.careerconnect.controller;

import com.careerconnect.model.*;
import com.careerconnect.service.AuthService;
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
    private final AuthService authService = new AuthService();
    private final Gson gson = new Gson();

    private Recruiter resolveRecruiter(HttpSession session, User user) {
        Recruiter rec = authService.getRecruiterProfile(user.getId());
        if (rec != null) {
            session.setAttribute("recruiterId", rec.getId());
            session.setAttribute("companyId", rec.getCompanyId());
            session.setAttribute("recruiterStatus", rec.getStatus());
        }
        return rec;
    }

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

        Recruiter rec = resolveRecruiter(session, user);
        if (rec == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=unauthorized");
            return;
        }
        int recruiterId = rec.getId();

        if ("/export-applicants".equals(path)) {
            String csv = recruiterService.exportApplicantsCsv(recruiterId);
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"applicants_export.csv\"");
            PrintWriter out = response.getWriter();
            out.print(csv);
            out.flush();
        } else if ("/analytics".equals(path)) {
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            PrintWriter out = response.getWriter();
            out.print(gson.toJson(recruiterService.getRecruiterAnalytics(recruiterId)));
            out.flush();
        } else if ("/candidate-profile".equals(path)) {
            int candidateId = SecurityUtil.parsePositiveInt(request.getParameter("userId"), 0);
            if (candidateId <= 0 || !recruiterService.canViewCandidate(recruiterId, candidateId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Not authorized for this candidate profile.");
                return;
            }
            Map<String, Object> profile = recruiterService.getCandidateFullView(candidateId);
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
        Recruiter rec = resolveRecruiter(session, user);
        if (rec == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=unauthorized");
            return;
        }
        int recruiterId = rec.getId();

        if ("/company/update".equals(path)) {
            updateCompany(request, response, rec.getCompanyId(), user.getId(), clientIp);
            return;
        }
        if (!"APPROVED".equalsIgnoreCase(rec.getStatus())) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=recruiter_unapproved");
            return;
        }

        switch (path) {
            case "/update-application":
                updateApplicationStatus(request, response, recruiterId, user.getId(), clientIp);
                break;
            case "/schedule-interview":
                scheduleInterview(request, response, recruiterId, user.getId(), clientIp);
                break;
            case "/interview-status":
                updateInterviewStatus(request, response, recruiterId, user.getId(), clientIp);
                break;
            case "/interview-feedback":
                submitInterviewFeedback(request, response, recruiterId, user.getId(), clientIp);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp");
                break;
        }
    }

    private void updateApplicationStatus(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        int appId = SecurityUtil.parsePositiveInt(request.getParameter("applicationId"), 0);
        String status = request.getParameter("status");
        String notes = SecurityUtil.nonNull(request.getParameter("notes"));

        if (appId > 0 && recruiterService.updateApplicationStatusForRecruiter(recruiterId, appId, status, notes, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=status_updated");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action");
        }
    }

    private void scheduleInterview(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        int applicationId = SecurityUtil.parsePositiveInt(request.getParameter("applicationId"), 0);
        String scheduledAtStr = SecurityUtil.nonNull(request.getParameter("scheduledAt")); // yyyy-MM-ddTHH:mm
        String mode = request.getParameter("mode");
        String meetingLink = SecurityUtil.nonNull(request.getParameter("meetingLink"));
        String location = SecurityUtil.nonNull(request.getParameter("location"));
        String notes = SecurityUtil.nonNull(request.getParameter("notes"));

        if (!SecurityUtil.isSafeUrl(meetingLink)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=invalid_url#interviews");
            return;
        }

        Timestamp scheduledTs;
        try {
            scheduledTs = Timestamp.valueOf(LocalDateTime.parse(scheduledAtStr.replace(" ", "T")));
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=invalid_date#interviews");
            return;
        }

        Interview iv = new Interview();
        iv.setApplicationId(applicationId);
        iv.setRecruiterId(recruiterId);
        iv.setScheduledAt(scheduledTs);
        iv.setMode(mode != null && !mode.isBlank() ? mode : "VIDEO");
        iv.setMeetingLink(meetingLink);
        iv.setLocation(location);
        iv.setNotes(notes);

        if (recruiterService.scheduleInterview(iv, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=interview_scheduled#interviews");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action");
        }
    }

    private void updateInterviewStatus(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        int interviewId = SecurityUtil.parsePositiveInt(request.getParameter("interviewId"), 0);
        String status = SecurityUtil.nonNull(request.getParameter("status"));
        String scheduledAtStr = SecurityUtil.nonNull(request.getParameter("scheduledAt"));
        String notes = request.getParameter("notes");

        Timestamp newTs = null;
        if (!scheduledAtStr.isEmpty()) {
            try {
                newTs = Timestamp.valueOf(LocalDateTime.parse(scheduledAtStr.replace(" ", "T")));
            } catch (Exception ignored) {
                response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=invalid_date#interviews");
                return;
            }
        }
        if (interviewId > 0 && recruiterService.updateInterviewStatusOrReschedule(interviewId, recruiterId, newTs,
                request.getParameter("mode"), request.getParameter("meetingLink"), request.getParameter("location"),
                status, notes, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=status_updated#interviews");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action#interviews");
        }
    }

    private void submitInterviewFeedback(HttpServletRequest request, HttpServletResponse response, int recruiterId, int actorUserId, String clientIp)
            throws IOException {
        InterviewFeedback fb = new InterviewFeedback();
        fb.setInterviewId(SecurityUtil.parsePositiveInt(request.getParameter("interviewId"), 0));
        fb.setRecruiterId(recruiterId);
        fb.setRating(SecurityUtil.parsePositiveInt(request.getParameter("rating"), 4));
        fb.setTechnicalScore(SecurityUtil.parsePositiveInt(request.getParameter("technicalScore"), 4));
        fb.setCommunicationScore(SecurityUtil.parsePositiveInt(request.getParameter("communicationScore"), 4));
        fb.setRecommendation(SecurityUtil.nonNull(request.getParameter("recommendation")));
        fb.setFeedbackText(SecurityUtil.nonNull(request.getParameter("feedbackText")));

        if (fb.getInterviewId() > 0 && recruiterService.submitInterviewFeedback(fb, actorUserId, clientIp)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=feedback_saved#interviews");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action#interviews");
        }
    }

    private void updateCompany(HttpServletRequest request, HttpServletResponse response, int cid, int actorUserId, String clientIp)
            throws IOException {
        Company c = recruiterService.getCompany(cid);
        if (c != null) {
            String website = SecurityUtil.nonNull(request.getParameter("website"));
            if (!SecurityUtil.isSafeUrl(website)) {
                response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=invalid_url#company");
                return;
            }
            c.setName(SecurityUtil.nonNull(request.getParameter("name")));
            c.setWebsite(website);
            String logo = SecurityUtil.nonNull(request.getParameter("logo"));
            if (!logo.isEmpty()) c.setLogo(SecurityUtil.sanitizeFilename(logo));
            c.setLocation(SecurityUtil.nonNull(request.getParameter("location")));
            c.setIndustry(SecurityUtil.nonNull(request.getParameter("industry")));
            c.setDescription(SecurityUtil.nonNull(request.getParameter("description")));
            recruiterService.updateCompany(c, actorUserId, clientIp);
        }
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=company_updated#company");
    }
}
