package com.careerconnect.util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class SecurityUtil {
    public static final String CSRF_SESSION_KEY = "csrfToken";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Set<String> WEAK_PASSWORDS = Set.of(
            "password", "password123", "password123!", "pass@123", "p@ssword1",
            "12345678", "123456789", "qwerty123", "qwerty@123", "admin123",
            "admin@123", "welcome123", "welcome@123", "letmein123", "demo1234",
            "demo@123", "candidate123", "recruiter123", "careerconnect"
    );

    private SecurityUtil() {}

    public static String escapeHtml(String input) {
        if (input == null) return "";
        StringBuilder out = new StringBuilder(input.length() + 16);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&#x27;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }

    public static String h(String input) {
        return escapeHtml(input);
    }

    public static String sanitizeCsvCell(String input) {
        if (input == null) return "\"\"";
        String trimmed = input.replace("\r", " ").replace("\n", " ");
        if (!trimmed.isEmpty()) {
            char first = trimmed.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                trimmed = "'" + trimmed;
            }
        }
        return "\"" + trimmed.replace("\"", "\"\"") + "\"";
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return getPasswordPolicyError(password) == null;
    }

    /**
     * Validates password length, character complexity, and rejects commonly leaked strings.
     * Returns null when valid, or a descriptive error message otherwise.
     */
    public static String getPasswordPolicyError(String password) {
        if (password == null || password.length() < 8 || password.length() > 128) {
            return "Password must be between 8 and 128 characters.";
        }
        String normalized = password.trim().toLowerCase(Locale.ROOT);
        if (WEAK_PASSWORDS.contains(normalized)) {
            return "That password is too common or has appeared in public data breaches. Choose a unique password.";
        }
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSpecial = false;
        for (int i = 0; i < password.length(); i++) {
            char c = password.charAt(i);
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else if (!Character.isWhitespace(c)) hasSpecial = true;
        }
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            return "Password must include uppercase, lowercase, a digit, and a special character.";
        }
        return null;
    }

    public static boolean isSafeUrl(String url) {
        if (url == null || url.trim().isEmpty()) return true;
        String lower = url.trim().toLowerCase();
        return lower.startsWith("https://") || lower.startsWith("http://");
    }

    public static String sanitizeFilename(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "resume.pdf";
        }
        String base = new File(fileName).getName();
        String cleaned = base.replaceAll("[^a-zA-Z0-9._-]", "_");
        return cleaned.isEmpty() ? "resume.pdf" : cleaned;
    }

    public static boolean isPdfMagicBytes(byte[] bytes) {
        return bytes != null && bytes.length >= 5
                && bytes[0] == '%' && bytes[1] == 'P'
                && bytes[2] == 'D' && bytes[3] == 'F'
                && bytes[4] == '-';
    }

    public static String getOrCreateCsrfToken(HttpSession session) {
        if (session == null) return "";
        Object existing = session.getAttribute(CSRF_SESSION_KEY);
        if (existing instanceof String && !((String) existing).isEmpty()) {
            return (String) existing;
        }
        String token = PasswordUtil.generateSecureToken();
        session.setAttribute(CSRF_SESSION_KEY, token);
        return token;
    }

    public static boolean isValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        String expected = (String) session.getAttribute(CSRF_SESSION_KEY);
        if (expected == null || expected.isEmpty()) return false;
        String actual = request.getParameter("csrfToken");
        if (actual == null || actual.isEmpty()) {
            actual = request.getHeader("X-CSRF-Token");
        }
        return expected.equals(actual);
    }

    public static String getClientIp(HttpServletRequest request) {
        if (request == null) return "unknown";
        String remote = request.getRemoteAddr();
        return (remote != null && !remote.isBlank()) ? remote : "127.0.0.1";
    }

    public static int parsePositiveInt(String raw, int fallback) {
        if (raw == null || raw.isBlank()) return fallback;
        try {
            int val = Integer.parseInt(raw.trim());
            return val > 0 ? val : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public static String nonNull(String s) {
        return s == null ? "" : s.trim();
    }
}
