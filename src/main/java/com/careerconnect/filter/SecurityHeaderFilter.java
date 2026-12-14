package com.careerconnect.filter;

import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter("/*")
public class SecurityHeaderFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        HttpSession session = request.getSession(true);
        SecurityUtil.getOrCreateCsrfToken(session);

        // Enforce CSRF token validation on authenticated state-changing POST requests
        if ("POST".equalsIgnoreCase(request.getMethod())) {
            String uri = request.getRequestURI();
            boolean isPublicAuth = uri.endsWith("/auth/login")
                    || uri.endsWith("/auth/register-user")
                    || uri.endsWith("/auth/register-recruiter")
                    || uri.endsWith("/auth/forgot-password")
                    || uri.endsWith("/auth/reset-password")
                    || uri.endsWith("/login.jsp")
                    || uri.endsWith("/register.jsp")
                    || uri.endsWith("/forgot-password.jsp")
                    || uri.endsWith("/api/ai-resume");

            boolean isMultipart = request.getContentType() != null
                    && request.getContentType().toLowerCase().startsWith("multipart/");

            // For multipart forms, CSRF check is performed inside the @MultipartConfig servlet after parsing parts
            if (!isPublicAuth && !isMultipart && session.getAttribute("user") != null) {
                if (!SecurityUtil.isValidCsrfToken(request)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid or missing CSRF security token.");
                    return;
                }
            }
        }

        chain.doFilter(req, res);
    }

    @Override
    public void destroy() {}
}
