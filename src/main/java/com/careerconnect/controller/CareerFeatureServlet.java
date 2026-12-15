package com.careerconnect.controller;

import com.careerconnect.model.*;
import com.careerconnect.service.AdminService;
import com.careerconnect.service.AiCareerService;
import com.careerconnect.util.SecurityUtil;
import com.careerconnect.util.SimplePdfWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.List;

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
            int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
            ResumeAnalysis ra = id > 0 ? aiCareerService.getAnalysisById(id, user.getId()) : null;
            if (ra != null) {
                response.setContentType("text/plain; charset=UTF-8");
                response.setHeader("Content-Disposition", "attachment; filename=\"ats_report_" + id + ".txt\"");
                PrintWriter out = response.getWriter();
                out.println("CAREERCONNECT AI - ATS RESUME ANALYSIS REPORT");
                out.println("=============================================");
                out.println("Candidate: " + user.getName());
                for (String line : aiCareerService.buildAnalysisReportLines(ra)) {
                    out.println(line);
                }
                out.flush();
                return;
            }
            response.sendRedirect(request.getContextPath() + "/resume-analyzer.jsp");
        } else if ("/download-analysis-pdf".equals(path) && user != null) {
            int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
            ResumeAnalysis ra = id > 0 ? aiCareerService.getAnalysisById(id, user.getId()) : null;
            if (ra != null) {
                List<String> lines = aiCareerService.buildAnalysisReportLines(ra);
                lines.add(0, "Candidate: " + user.getName());
                byte[] pdf = SimplePdfWriter.createTextReportPdf("CareerConnect AI - ATS Analysis Report", lines);
                response.setContentType("application/pdf");
                response.setHeader("Content-Disposition", "attachment; filename=\"ats_report_" + id + ".pdf\"");
                response.setContentLength(pdf.length);
                try (OutputStream os = response.getOutputStream()) {
                    os.write(pdf);
                    os.flush();
                }
                return;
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
            String name = SecurityUtil.nonNull(request.getParameter("name"));
            String email = SecurityUtil.nonNull(request.getParameter("email"));
            String subject = SecurityUtil.nonNull(request.getParameter("subject"));
            String message = SecurityUtil.nonNull(request.getParameter("message"));
            if (!name.isEmpty() && SecurityUtil.isValidEmail(email) && !message.isEmpty()) {
                ContactMessage msg = new ContactMessage();
                msg.setUserId(user != null ? user.getId() : null);
                msg.setName(name);
                msg.setEmail(email);
                msg.setSubject(subject);
                msg.setMessage(message);
                adminService.submitContactMessage(msg, ip);
            }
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
            String expLevel = request.getParameter("experienceLevel");
            String prefLoc = request.getParameter("preferredLocation");
            CareerGuidanceReport report = aiCareerService.generateCareerGuidance(user.getId(), education, skills, interest, expLevel, prefLoc);
            session.setAttribute("latestGuidanceReport", report);
            session.setAttribute("guidanceInterest", interest);
            response.sendRedirect(request.getContextPath() + "/career-guidance.jsp?msg=guidance_ready");
        } else if ("/guidance/progress".equals(path)) {
            int reportId = SecurityUtil.parsePositiveInt(request.getParameter("reportId"), 0);
            int pct = SecurityUtil.parsePositiveInt(request.getParameter("progressPercentage"), 0);
            if (reportId > 0) aiCareerService.updateGuidanceProgress(reportId, user.getId(), pct);
            response.sendRedirect(request.getContextPath() + "/career-guidance.jsp?msg=guidance_ready");
        } else if ("/skill-gap".equals(path)) {
            String targetRole = request.getParameter("targetRole");
            int jobIdVal = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
            Integer jobId = jobIdVal > 0 ? jobIdVal : null;
            SkillGapReport report = aiCareerService.analyzeSkillGap(user.getId(), targetRole, jobId);
            session.setAttribute("latestSkillGapReport", report);
            response.sendRedirect(request.getContextPath() + "/skill-gap.jsp?msg=skill_gap_ready");
        } else if ("/skill-gap/progress".equals(path)) {
            int reportId = SecurityUtil.parsePositiveInt(request.getParameter("reportId"), 0);
            String roadmapJson = request.getParameter("roadmapJson");
            int pct = SecurityUtil.parsePositiveInt(request.getParameter("progressPercentage"), 0);
            if (reportId > 0 && roadmapJson != null && !roadmapJson.isBlank()) {
                aiCareerService.updateSkillGapRoadmap(reportId, user.getId(), roadmapJson, pct);
            }
            response.sendRedirect(request.getContextPath() + "/skill-gap.jsp?msg=skill_gap_ready");
        } else if ("/analysis/delete".equals(path)) {
            int analysisId = SecurityUtil.parsePositiveInt(request.getParameter("analysisId"), 0);
            if (analysisId > 0) aiCareerService.deleteAnalysis(analysisId, user.getId());
            response.sendRedirect(request.getContextPath() + "/resume-analyzer.jsp?msg=profile_updated");
        } else if ("/interview-prep/toggle".equals(path)) {
            String category = request.getParameter("category");
            String key = request.getParameter("questionKey");
            boolean completed = "true".equalsIgnoreCase(request.getParameter("completed"));
            aiCareerService.togglePrepProgress(user.getId(), category, key, completed);
            String filter = request.getParameter("filter");
            String diff = request.getParameter("difficulty");
            StringBuilder url = new StringBuilder(request.getContextPath() + "/interview-prep.jsp");
            boolean hasParam = false;
            if (filter != null && !filter.isEmpty()) {
                url.append("?category=").append(java.net.URLEncoder.encode(filter, "UTF-8"));
                hasParam = true;
            }
            if (diff != null && !diff.isEmpty()) {
                url.append(hasParam ? "&" : "?").append("difficulty=").append(java.net.URLEncoder.encode(diff, "UTF-8"));
            }
            response.sendRedirect(url.toString());
        } else {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp");
        }
    }
}
