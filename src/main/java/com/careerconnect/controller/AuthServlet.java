package com.careerconnect.controller;

import com.careerconnect.model.Company;
import com.careerconnect.model.Recruiter;
import com.careerconnect.model.User;
import com.careerconnect.service.AuthService;
import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebServlet("/auth/*")
public class AuthServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) action = "/login";

        switch (action) {
            case "/logout":
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                response.sendRedirect(request.getContextPath() + "/login.jsp?msg=logged_out");
                break;
            case "/forgot-password":
                request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null) action = "/login";

        switch (action) {
            case "/login":
                handleLogin(request, response);
                break;
            case "/register-user":
                handleUserRegistration(request, response);
                break;
            case "/register-recruiter":
                handleRecruiterRegistration(request, response);
                break;
            case "/forgot-password":
                handleRequestResetToken(request, response);
                break;
            case "/reset-password":
                handleResetPassword(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/login.jsp");
                break;
        }
    }

    private void handleLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        AuthService.LoginResult result = authService.login(email, password, SecurityUtil.getClientIp(request));
        if (result.user != null) {
            User user = result.user;
            try {
                if (request.getSession(false) != null) {
                    request.changeSessionId();
                }
            } catch (Exception ignored) {}

            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", user.getRole());
            SecurityUtil.getOrCreateCsrfToken(session);

            if ("ADMIN".equals(user.getRole())) {
                response.sendRedirect(request.getContextPath() + "/admin-dashboard.jsp");
            } else if ("RECRUITER".equals(user.getRole())) {
                Recruiter recruiter = authService.getRecruiterProfile(user.getId());
                if (recruiter != null) {
                    session.setAttribute("recruiterId", recruiter.getId());
                    session.setAttribute("companyId", recruiter.getCompanyId());
                    session.setAttribute("recruiterStatus", recruiter.getStatus());
                }
                response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp");
            } else {
                response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp");
            }
        } else {
            request.setAttribute("error", result.error);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }

    private void handleUserRegistration(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = SecurityUtil.nonNull(request.getParameter("name"));
        String email = SecurityUtil.nonNull(request.getParameter("email"));
        String password = request.getParameter("password");
        String phone = SecurityUtil.nonNull(request.getParameter("phone"));
        String bio = SecurityUtil.nonNull(request.getParameter("bio"));

        if (name.isEmpty() || !SecurityUtil.isValidEmail(email) || !SecurityUtil.isValidPassword(password)) {
            request.setAttribute("error", "Please enter a valid name, email address, and password (minimum 6 characters).");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole("JOB_SEEKER");
        user.setBio(bio);

        if (authService.registerCandidate(user, SecurityUtil.getClientIp(request))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=registered");
        } else {
            request.setAttribute("error", "Registration failed. Email may already be in use.");
            request.getRequestDispatcher("/register.jsp").forward(request, response);
        }
    }

    private void handleRecruiterRegistration(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = SecurityUtil.nonNull(request.getParameter("name"));
        String email = SecurityUtil.nonNull(request.getParameter("email"));
        String password = request.getParameter("password");
        String phone = SecurityUtil.nonNull(request.getParameter("phone"));
        String companyName = SecurityUtil.nonNull(request.getParameter("companyName"));
        String position = SecurityUtil.nonNull(request.getParameter("position"));
        String website = SecurityUtil.nonNull(request.getParameter("website"));
        String industry = SecurityUtil.nonNull(request.getParameter("industry"));
        String location = SecurityUtil.nonNull(request.getParameter("location"));

        if (name.isEmpty() || companyName.isEmpty() || !SecurityUtil.isValidEmail(email) || !SecurityUtil.isValidPassword(password)) {
            request.setAttribute("error", "Please complete all required recruiter fields (password min 6 chars).");
            request.getRequestDispatcher("/register.jsp?tab=recruiter").forward(request, response);
            return;
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setPhone(phone);
        user.setRole("RECRUITER");
        user.setBio("Recruiter at " + companyName);

        Company company = new Company();
        company.setName(companyName);
        company.setWebsite(website);
        company.setIndustry(industry);
        company.setLocation(location);
        company.setDescription("Innovating in " + (industry.isEmpty() ? "Technology" : industry));

        if (authService.registerRecruiter(user, company, position, SecurityUtil.getClientIp(request))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=recruiter_registered");
        } else {
            request.setAttribute("error", "Recruiter registration failed. Email may be already registered.");
            request.getRequestDispatcher("/register.jsp?tab=recruiter").forward(request, response);
        }
    }

    private void handleRequestResetToken(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String email = SecurityUtil.nonNull(request.getParameter("email"));
        String rawToken = authService.requestPasswordReset(email, SecurityUtil.getClientIp(request));
        if (rawToken != null) {
            request.setAttribute("resetEmail", email);
            request.setAttribute("demoResetToken", rawToken);
            request.setAttribute("success", "Password reset token generated (valid 30 minutes). Enter the token and your new password below.");
        } else {
            request.setAttribute("error", "No registered account found for that email address.");
        }
        request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
    }

    private void handleResetPassword(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String token = request.getParameter("token");
        String email = request.getParameter("email");
        String newPassword = request.getParameter("newPassword");

        if (!SecurityUtil.isValidPassword(newPassword)) {
            request.setAttribute("error", "New password must be at least 6 characters.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        boolean ok;
        if (token != null && !token.trim().isEmpty()) {
            ok = authService.resetPasswordWithToken(token, newPassword, SecurityUtil.getClientIp(request));
        } else {
            // Backward-compatible fallback if called without token parameter
            ok = authService.resetPasswordLegacy(email, newPassword);
        }

        if (ok) {
            response.sendRedirect(request.getContextPath() + "/login.jsp?msg=password_reset");
        } else {
            request.setAttribute("error", "Invalid or expired reset token, or email address not found.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
        }
    }
}
