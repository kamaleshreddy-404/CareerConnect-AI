package com.careerconnect.controller;

import com.careerconnect.model.Category;
import com.careerconnect.model.User;
import com.careerconnect.service.AdminService;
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
import java.util.Map;

@WebServlet("/admin/*")
public class AdminServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AdminService adminService = new AdminService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if ("/stats".equalsIgnoreCase(path)) {
            sendStatsJson(response);
        } else if ("/analytics".equalsIgnoreCase(path)) {
            sendAnalyticsJson(response);
        } else if ("/export".equalsIgnoreCase(path)) {
            HttpSession session = request.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("user") : null;
            if (user == null || !"ADMIN".equals(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                return;
            }
            String type = request.getParameter("type");
            if (type == null || type.isEmpty()) type = "applications";
            String csv = adminService.exportPlatformReportCsv(type);
            response.setContentType("text/csv; charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"careerconnect_" + SecurityUtil.sanitizeFilename(type) + "_report.csv\"");
            PrintWriter out = response.getWriter();
            out.print(csv);
            out.flush();
        } else {
            response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/approve-recruiter";

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"ADMIN".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String clientIp = SecurityUtil.getClientIp(request);

        switch (path) {
            case "/approve-recruiter":
                int rId = SecurityUtil.parsePositiveInt(request.getParameter("recruiterId"), 0);
                String status = SecurityUtil.nonNull(request.getParameter("status"));
                if (rId > 0 && ("APPROVED".equals(status) || "REJECTED".equals(status) || "PENDING".equals(status))) {
                    adminService.updateRecruiterStatus(rId, status, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=recruiter_updated#recruiters");
                break;
            case "/flag-job":
                int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
                String jobStatus = SecurityUtil.nonNull(request.getParameter("status"));
                if (jobId > 0 && ("ACTIVE".equals(jobStatus) || "CLOSED".equals(jobStatus) || "FLAGGED".equals(jobStatus))) {
                    adminService.updateJobStatus(jobId, jobStatus, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=job_flagged#fraud-control");
                break;
            case "/toggle-user":
                int targetUserId = SecurityUtil.parsePositiveInt(request.getParameter("userId"), 0);
                boolean active = "true".equalsIgnoreCase(request.getParameter("active"));
                if (targetUserId > 0) {
                    adminService.toggleUserActive(targetUserId, active, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=user_updated#users");
                break;
            case "/add-category":
                String name = SecurityUtil.nonNull(request.getParameter("name"));
                String icon = SecurityUtil.nonNull(request.getParameter("icon"));
                String description = SecurityUtil.nonNull(request.getParameter("description"));
                if (!name.isEmpty()) {
                    Category cat = new Category(0, name, icon.isEmpty() ? "code" : icon, description);
                    adminService.addCategory(cat, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=category_added#categories");
                break;
            case "/edit-category":
                int editCatId = SecurityUtil.parsePositiveInt(request.getParameter("categoryId"), 0);
                String editName = SecurityUtil.nonNull(request.getParameter("name"));
                String editIcon = SecurityUtil.nonNull(request.getParameter("icon"));
                String editDesc = SecurityUtil.nonNull(request.getParameter("description"));
                if (editCatId > 0 && !editName.isEmpty()) {
                    Category updatedCat = new Category(editCatId, editName, editIcon.isEmpty() ? "code" : editIcon, editDesc);
                    adminService.updateCategory(updatedCat, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=category_updated#categories");
                break;
            case "/delete-category":
                int catId = SecurityUtil.parsePositiveInt(request.getParameter("categoryId"), 0);
                boolean deleted = catId > 0 && adminService.deleteCategory(catId, user.getId(), clientIp);
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=" + (deleted ? "category_deleted" : "category_in_use") + "#categories");
                break;
            case "/reply-message":
                int msgId = SecurityUtil.parsePositiveInt(request.getParameter("messageId"), 0);
                String msgStatus = SecurityUtil.nonNull(request.getParameter("status"));
                String adminReply = SecurityUtil.nonNull(request.getParameter("adminReply"));
                if (msgId > 0 && ("NEW".equals(msgStatus) || "IN_PROGRESS".equals(msgStatus) || "RESOLVED".equals(msgStatus))) {
                    adminService.replyContactMessage(msgId, msgStatus, adminReply, user.getId(), clientIp);
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=feedback_updated#feedback");
                break;
            case "/update-settings":
                for (String key : new String[]{"platform_name", "auto_approve_recruiters", "max_resume_size_mb", "ai_provider_mode", "maintenance_mode"}) {
                    String val = request.getParameter(key);
                    if (val != null) {
                        adminService.updateSetting(key, val.trim(), user.getId(), clientIp);
                    }
                }
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp?msg=settings_updated#settings");
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp");
                break;
        }
    }

    private void sendStatsJson(HttpServletResponse response) throws IOException {
        Map<String, Integer> stats = adminService.getPlatformStats();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(stats));
        out.flush();
    }

    private void sendAnalyticsJson(HttpServletResponse response) throws IOException {
        Map<String, Object> analytics = adminService.getDetailedAnalytics();
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(analytics));
        out.flush();
    }
}
