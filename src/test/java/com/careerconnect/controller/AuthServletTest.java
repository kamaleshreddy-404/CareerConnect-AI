package com.careerconnect.controller;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class AuthServletTest {
    private static final String CONTEXT_PATH = "/CareerConnectAI";

    @Test
    void logoutInvalidatesSessionAndRedirects() throws Exception {
        SessionCapture session = new SessionCapture();
        RequestCapture request = new RequestCapture("/logout", session.proxy());
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doGet(request.proxy(), response.proxy());

        assertTrue(session.invalidated);
        assertEquals(CONTEXT_PATH + "/login.jsp?msg=logged_out", response.redirect);
    }

    @Test
    void forgotPasswordForwardsToForgotPasswordPage() throws Exception {
        RequestCapture request = new RequestCapture("/forgot-password", null);
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doGet(request.proxy(), response.proxy());

        assertEquals("/forgot-password.jsp", request.forwardedPath);
        assertFalse(response.redirect != null);
    }

    @Test
    void invalidLoginForwardsWithValidationError() throws Exception {
        RequestCapture request = new RequestCapture("/login", null);
        request.parameters.put("email", " ");
        request.parameters.put("password", "password123");
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doPost(request.proxy(), response.proxy());

        assertEquals("Please provide both email and password.", request.attributes.get("error"));
        assertEquals("/login.jsp", request.forwardedPath);
    }

    @Test
    void validAdminLoginRedirectsToAdminDashboard() throws Exception {
        SessionCapture session = new SessionCapture();
        RequestCapture request = new RequestCapture("/login", session.proxy());
        request.parameters.put("email", "admin@careerconnect.ai");
        request.parameters.put("password", "password123");
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doPost(request.proxy(), response.proxy());

        assertEquals(CONTEXT_PATH + "/admin-dashboard.jsp", response.redirect);
        assertEquals("ADMIN", session.attributes.get("userRole"));
        assertEquals(1, session.attributes.get("userId"));
    }

    @Test
    void candidateRegistrationSucceedsAndRedirectsToLogin() throws Exception {
        String uniqueEmail = "candidate_" + System.nanoTime() + "@careerconnect.ai";
        RequestCapture request = new RequestCapture("/register-user", null);
        request.parameters.put("name", "Test Candidate");
        request.parameters.put("email", uniqueEmail);
        request.parameters.put("phone", "+91-9876543210");
        request.parameters.put("password", "secret123");
        request.parameters.put("confirmPassword", "secret123");
        request.parameters.put("terms", "on");
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doPost(request.proxy(), response.proxy());

        assertEquals(CONTEXT_PATH + "/login.jsp?msg=registered", response.redirect);
    }

    @Test
    void resetPasswordRejectsMissingToken() throws Exception {
        RequestCapture request = new RequestCapture("/reset-password", null);
        request.parameters.put("email", "alex.johnson@student.edu");
        request.parameters.put("newPassword", "newpass123");
        request.parameters.put("confirmPassword", "newpass123");
        ResponseCapture response = new ResponseCapture();

        new AuthServlet().doPost(request.proxy(), response.proxy());

        assertEquals("/forgot-password.jsp", request.forwardedPath);
        assertEquals("A valid password reset token is required.", request.attributes.get("error"));
    }

    @Test
    void forgotAndResetPasswordFlowSucceedsWithIssuedToken() throws Exception {
        RequestCapture forgotReq = new RequestCapture("/forgot-password", null);
        forgotReq.parameters.put("email", "alex.student@college.edu");
        ResponseCapture forgotRes = new ResponseCapture();

        new AuthServlet().doPost(forgotReq.proxy(), forgotRes.proxy());
        String token = (String) forgotReq.attributes.get("demoResetToken");
        assertTrue(token != null && !token.isEmpty());

        RequestCapture resetReq = new RequestCapture("/reset-password", null);
        resetReq.parameters.put("email", "alex.student@college.edu");
        resetReq.parameters.put("token", token);
        resetReq.parameters.put("newPassword", "password123");
        resetReq.parameters.put("confirmPassword", "password123");
        ResponseCapture resetRes = new ResponseCapture();

        new AuthServlet().doPost(resetReq.proxy(), resetRes.proxy());

        assertEquals(CONTEXT_PATH + "/login.jsp?msg=password_reset", resetRes.redirect);
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        @SuppressWarnings("unchecked")
        T value = (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
        return value;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) {
            return null;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == char.class) {
            return '\0';
        }
        if (type == byte.class || type == short.class || type == int.class || type == long.class) {
            return 0;
        }
        if (type == float.class) {
            return 0.0f;
        }
        if (type == double.class) {
            return 0.0d;
        }
        return null;
    }

    private static class RequestCapture {
        private final String pathInfo;
        private final HttpSession session;
        private final Map<String, String> parameters = new HashMap<>();
        private final Map<String, Object> attributes = new HashMap<>();
        private String forwardedPath;

        private RequestCapture(String pathInfo, HttpSession session) {
            this.pathInfo = pathInfo;
            this.session = session;
        }

        private HttpServletRequest proxy() {
            return AuthServletTest.proxy(HttpServletRequest.class, (object, method, args) -> {
                return switch (method.getName()) {
                    case "getPathInfo" -> pathInfo;
                    case "getContextPath" -> CONTEXT_PATH;
                    case "getSession" -> session;
                    case "getParameter" -> parameters.get((String) args[0]);
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    case "getRequestDispatcher" -> {
                        forwardedPath = (String) args[0];
                        yield AuthServletTest.proxy(RequestDispatcher.class, (dispatcher, dispatchMethod, dispatchArgs) -> null);
                    }
                    default -> defaultValue(method.getReturnType());
                };
            });
        }
    }

    private static class ResponseCapture {
        private String redirect;

        private HttpServletResponse proxy() {
            return AuthServletTest.proxy(HttpServletResponse.class, (object, method, args) -> {
                if ("sendRedirect".equals(method.getName())) {
                    redirect = (String) args[0];
                }
                return defaultValue(method.getReturnType());
            });
        }
    }

    private static class SessionCapture {
        private final Map<String, Object> attributes = new HashMap<>();
        private boolean invalidated;

        private HttpSession proxy() {
            return AuthServletTest.proxy(HttpSession.class, (object, method, args) -> {
                return switch (method.getName()) {
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    case "invalidate" -> {
                        invalidated = true;
                        yield null;
                    }
                    default -> defaultValue(method.getReturnType());
                };
            });
        }
    }
}
