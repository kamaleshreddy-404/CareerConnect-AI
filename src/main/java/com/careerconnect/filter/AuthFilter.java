package com.careerconnect.filter;

import com.careerconnect.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter({
    "/user-dashboard.jsp", "/recruiter-dashboard.jsp", "/admin-dashboard.jsp", "/profile.jsp",
    "/career-guidance.jsp", "/resume-analyzer.jsp", "/recommendations.jsp",
    "/skill-gap.jsp", "/interview-prep.jsp", "/saved-jobs.jsp",
    "/seeker/*", "/recruiter/*", "/admin/*", "/career/*", "/auth/change-password", "/download-resume", "/view-resume"
})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        String uri = request.getRequestURI();
        if (uri != null && uri.endsWith("/career/contact")) {
            chain.doFilter(req, res);
            return;
        }

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=login_required");
            return;
        }

        String role = user.getRole();

        // Admin-only routes
        if ((uri.contains("admin-dashboard.jsp") || uri.contains("/admin/")) && !"ADMIN".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=unauthorized");
            return;
        }

        // Recruiter-only routes
        if ((uri.contains("recruiter-dashboard.jsp") || uri.contains("/recruiter/")) && !"RECRUITER".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=unauthorized");
            return;
        }

        // Candidate-only routes
        boolean isCandidateRoute = uri.contains("user-dashboard.jsp")
                || uri.contains("career-guidance.jsp")
                || uri.contains("recommendations.jsp")
                || uri.contains("skill-gap.jsp")
                || uri.contains("interview-prep.jsp")
                || uri.contains("saved-jobs.jsp")
                || uri.contains("/seeker/")
                || uri.contains("/career/guidance")
                || uri.contains("/career/skill-gap")
                || uri.contains("/career/interview-prep")
                || uri.contains("/career/download-analysis");
        if (isCandidateRoute && !"JOB_SEEKER".equals(role)) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=unauthorized");
            return;
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}
