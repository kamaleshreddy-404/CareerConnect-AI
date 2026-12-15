package com.careerconnect.filter;

import com.careerconnect.model.User;
import com.careerconnect.service.PortalDataLoader;
import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Ensures JSP views always receive server-prepared request attributes when navigated directly
 * (such as welcome-file index.jsp, direct dashboard links, or Post/Redirect/Get targets),
 * enforcing role checks before loading protected portal data.
 */
@WebFilter({
    "/index.jsp", "/jobs.jsp", "/job-detail.jsp",
    "/user-dashboard.jsp", "/profile.jsp", "/career-guidance.jsp",
    "/resume-analyzer.jsp", "/recommendations.jsp", "/skill-gap.jsp",
    "/interview-prep.jsp", "/saved-jobs.jsp",
    "/recruiter-dashboard.jsp", "/admin-dashboard.jsp",
    "/login.jsp", "/register.jsp", "/forgot-password.jsp"
})
public class PortalViewFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        String uri = request.getRequestURI();

        if (session != null) {
            request.setAttribute("csrfToken", SecurityUtil.getOrCreateCsrfToken(session));
        }
        PortalDataLoader.populateNavbar(request);

        if (uri != null) {
            if (uri.endsWith("/index.jsp")) {
                PortalDataLoader.populateHome(request);
            } else if (uri.endsWith("/jobs.jsp")) {
                PortalDataLoader.populateJobs(request);
            } else if (uri.endsWith("/job-detail.jsp")) {
                PortalDataLoader.populateJobDetail(request);
            } else if (user != null) {
                String role = user.getRole();
                if (uri.endsWith("/user-dashboard.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateCandidateDashboard(request, user);
                } else if (uri.endsWith("/profile.jsp")) {
                    PortalDataLoader.populateProfile(request, user);
                } else if (uri.endsWith("/career-guidance.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateCareerGuidance(request, session, user);
                } else if (uri.endsWith("/resume-analyzer.jsp")) {
                    PortalDataLoader.populateResumeAnalyzer(request, session, user);
                } else if (uri.endsWith("/recommendations.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateRecommendations(request, user);
                } else if (uri.endsWith("/skill-gap.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateSkillGap(request, session, user);
                } else if (uri.endsWith("/interview-prep.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateInterviewPrep(request, user);
                } else if (uri.endsWith("/saved-jobs.jsp") && "JOB_SEEKER".equals(role)) {
                    PortalDataLoader.populateSavedJobs(request, user);
                } else if (uri.endsWith("/recruiter-dashboard.jsp") && "RECRUITER".equals(role)) {
                    PortalDataLoader.populateRecruiterDashboard(request, session, user);
                } else if (uri.endsWith("/admin-dashboard.jsp") && "ADMIN".equals(role)) {
                    PortalDataLoader.populateAdminDashboard(request);
                }
            }
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}
