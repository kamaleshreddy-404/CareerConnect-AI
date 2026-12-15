package com.careerconnect.filter;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import com.careerconnect.model.User;
import com.careerconnect.util.SecurityUtil;

class SecurityHeaderFilterTest {

    @Test
    void setsRequiredSecurityHeadersOnResponses() throws Exception {
        SessionCapture session = new SessionCapture(null);
        RequestCapture req = new RequestCapture("GET", "/CareerConnectAI/jobs.jsp", session.proxy());
        ResponseCapture res = new ResponseCapture();
        ChainCapture chain = new ChainCapture();

        new SecurityHeaderFilter().doFilter(req.proxy(), res.proxy(), chain.proxy());

        assertTrue(chain.called);
        assertEquals("nosniff", res.headers.get("X-Content-Type-Options"));
        assertEquals("SAMEORIGIN", res.headers.get("X-Frame-Options"));
        assertEquals("strict-origin-when-cross-origin", res.headers.get("Referrer-Policy"));
        assertTrue(res.headers.containsKey("Permissions-Policy"));
        assertTrue(session.attributes.get(SecurityUtil.CSRF_SESSION_KEY) != null);
    }

    @Test
    void blocksAuthenticatedPostToAiResumeWithoutCsrfToken() throws Exception {
        User user = new User();
        user.setId(4);
        user.setRole("JOB_SEEKER");
        SessionCapture session = new SessionCapture(user);
        session.attributes.put(SecurityUtil.CSRF_SESSION_KEY, "expected-secret-token");

        RequestCapture req = new RequestCapture("POST", "/CareerConnectAI/api/ai-resume", session.proxy());
        ResponseCapture res = new ResponseCapture();
        ChainCapture chain = new ChainCapture();

        new SecurityHeaderFilter().doFilter(req.proxy(), res.proxy(), chain.proxy());

        assertFalse(chain.called);
        assertEquals(403, res.errorStatus);
    }

    @Test
    void allowsAuthenticatedPostWithValidCsrfHeader() throws Exception {
        User user = new User();
        user.setId(4);
        user.setRole("JOB_SEEKER");
        SessionCapture session = new SessionCapture(user);
        session.attributes.put(SecurityUtil.CSRF_SESSION_KEY, "expected-secret-token");

        RequestCapture req = new RequestCapture("POST", "/CareerConnectAI/api/ai-resume", session.proxy());
        req.headers.put("X-CSRF-Token", "expected-secret-token");
        ResponseCapture res = new ResponseCapture();
        ChainCapture chain = new ChainCapture();

        new SecurityHeaderFilter().doFilter(req.proxy(), res.proxy(), chain.proxy());

        assertTrue(chain.called);
        assertEquals(0, res.errorStatus);
        assertEquals("no-store, no-cache, must-revalidate", res.headers.get("Cache-Control"));
    }

    private static <T> T proxy(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        @SuppressWarnings("unchecked")
        T val = (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
        return val;
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == int.class || type == long.class) return 0;
        return null;
    }

    private static class SessionCapture {
        private final Map<String, Object> attributes = new HashMap<>();

        private SessionCapture(User user) {
            if (user != null) {
                attributes.put("user", user);
            }
        }

        private HttpSession proxy() {
            return SecurityHeaderFilterTest.proxy(HttpSession.class, (o, m, args) -> switch (m.getName()) {
                case "getAttribute" -> attributes.get((String) args[0]);
                case "setAttribute" -> {
                    attributes.put((String) args[0], args[1]);
                    yield null;
                }
                default -> defaultValue(m.getReturnType());
            });
        }
    }

    private static class RequestCapture {
        private final String method;
        private final String uri;
        private final HttpSession session;
        private final Map<String, String> headers = new HashMap<>();
        private final Map<String, String> params = new HashMap<>();

        private RequestCapture(String method, String uri, HttpSession session) {
            this.method = method;
            this.uri = uri;
            this.session = session;
        }

        private HttpServletRequest proxy() {
            return SecurityHeaderFilterTest.proxy(HttpServletRequest.class, (o, m, args) -> switch (m.getName()) {
                case "getMethod" -> method;
                case "getRequestURI" -> uri;
                case "getSession" -> session;
                case "getHeader" -> headers.get((String) args[0]);
                case "getParameter" -> params.get((String) args[0]);
                default -> defaultValue(m.getReturnType());
            });
        }
    }

    private static class ResponseCapture {
        private final Map<String, String> headers = new HashMap<>();
        private int errorStatus;

        private HttpServletResponse proxy() {
            return SecurityHeaderFilterTest.proxy(HttpServletResponse.class, (o, m, args) -> {
                if ("setHeader".equals(m.getName())) {
                    headers.put((String) args[0], (String) args[1]);
                } else if ("sendError".equals(m.getName())) {
                    errorStatus = (Integer) args[0];
                }
                return defaultValue(m.getReturnType());
            });
        }
    }

    private static class ChainCapture {
        private boolean called;

        private FilterChain proxy() {
            return SecurityHeaderFilterTest.proxy(FilterChain.class, (o, m, args) -> {
                if ("doFilter".equals(m.getName())) called = true;
                return null;
            });
        }
    }
}
