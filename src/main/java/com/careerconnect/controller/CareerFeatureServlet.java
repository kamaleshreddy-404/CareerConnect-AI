package com.careerconnect.controller;

import com.careerconnect.model.*;
import com.careerconnect.service.AdminService;
import com.careerconnect.service.AiCareerService;
import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/career/*")
public class CareerFeatureServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AiCareerService aiCareerService = new AiCareerService();
    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if ("/download-analysis".equals(path) && user != null) {
            int id = Integer.parseInt(request.getParameter("id"));
            for (ResumeAnalysis ra : aiCareerService.getAnalysisHistory(user.getId())) {
                if (ra.getId() == id) {
                    response.setContentType("text/plain; charset=UTF-8");
                    response.setHeader("Content-Disposition", "attachment; filename=\"ats_report_" + id + ".txt\"");
                    PrintWriter out = response.getWriter();
                    out.println("CAREERCONNECT AI - ATS RESUME ANALYSIS REPORT");
                    out.println("=============================================");
                    out.println("Candidate: " + user.getName());
                    out.println("Resume File: " + ra.getFileName());
                    out.println("Target Role: " + ra.getTargetRole());
                    out.println("ATS Score: " + ra.getAtsScore() + "/100");
                    out.println("Engine Mode: " + ra.getAnalysisSource());
                    out.println("Analyzed At: " + ra.getAnalyzedAt());
                    out.println();
                    out.println("Technical Skills Detected: " + ra.getTechnicalSkills());
                    out.println("Matched Keywords: " + ra.getMatchedKeywords());
                    out.println("Missing Keywords: " + ra.getMissingKeywords());
                    out.println();
                    out.println("Section-Wise Feedback:");
                    if (ra.getSectionFeedback() != null) {
                        for (String f : ra.getSectionFeedback().split("\\|")) out.println(" - " + f);
                    }
                    out.println();
                    out.println("Improvement Recommendations:");
                    if (ra.getSuggestions() != null) {
                        for (String s : ra.getSuggestions().split("\\|")) out.println(" * " + s);
                    }
                    out.flush();
                    return;
                }
            }
            response.sendRedirect(request.getContextPath() + "/resume-analyzer.jsp");
        } else {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        String ip = SecurityUtil.getClientIp(request);

        if ("/contact".equals(path)) {
            ContactMessage msg = new ContactMessage();
            msg.setUserId(user != null ? user.getId() : null);
            msg.setName(SecurityUtil.nonNull(request.getParameter("name")));
            msg.setEmail(SecurityUtil.nonNull(request.getParameter("email")));
            msg.setSubject(SecurityUtil.nonNull(request.getParameter("subject")));
            msg.setMessage(SecurityUtil.nonNull(request.getParameter("message")));
            adminService.submitContactMessage(msg, ip);
            response.sendRedirect(request.getContextPath() + "/index.jsp?msg=feedback_sent#contact");
            return;
        }

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        if ("/guidance".equals(path)) {
            String education = request.getParameter("education");
            String skills = request.getParameter("skills");
            String interest = request.getParameter("interest");
            CareerGuidanceReport report = aiCareerService.generateCareerGuidance(user.getId(), education, skills, interest);
            session.setAttribute("latestGuidanceReport", report);
            response.sendRedirect(request.getContextPath() + "/career-guidance.jsp?msg=guidance_ready");
        } else if ("/skill-gap".equals(path)) {
            String targetRole = request.getParameter("targetRole");
            String jobIdStr = request.getParameter("jobId");
            Integer jobId = (jobIdStr != null && !jobIdStr.isEmpty() && !"0".equals(jobIdStr)) ? Integer.parseInt(jobIdStr) : null;
            SkillGapReport report = aiCareerService.analyzeSkillGap(user.getId(), targetRole, jobId);
            session.setAttribute("latestSkillGapReport", report);
            response.sendRedirect(request.getContextPath() + "/skill-gap.jsp?msg=skill_gap_ready");
        } else if ("/interview-prep/toggle".equals(path)) {
            String category = request.getParameter("category");
            String key = request.getParameter("questionKey");
            boolean completed = "true".equalsIgnoreCase(request.getParameter("completed"));
            aiCareerService.togglePrepProgress(user.getId(), category, key, completed);
            String filter = request.getParameter("filter");
            response.sendRedirect(request.getContextPath() + "/interview-prep.jsp" + (filter != null && !filter.isEmpty() ? "?category=" + filter : ""));
        } else {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp");
        }
    }
}
