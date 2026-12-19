<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.util.SecurityUtil, jakarta.servlet.http.Cookie"%>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String rememberedEmail = "";
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
        for (Cookie c : cookies) {
            if ("cc_remember_email".equals(c.getName()) && c.getValue() != null) {
                rememberedEmail = c.getValue();
                break;
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Log In - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="max-width: 460px; margin: 56px auto;">
    <div class="card" style="padding: 34px;">
      <div style="text-align: center; margin-bottom: 24px;">
        <h2 style="font-size: 26px;">Welcome Back</h2>
        <p style="color: var(--text-muted); font-size: 14px; margin-top: 4px;">Sign in to your CareerConnect AI Portal</p>
      </div>

      <% if (error != null) { %>
        <div class="alert alert-danger">⚠️ <%= SecurityUtil.h(error) %></div>
      <% } %>

      <form id="loginForm" action="<%= ctx %>/auth/login" method="POST">
        <div class="form-group">
          <label class="form-label">Email Address</label>
          <input type="email" id="loginEmailInput" name="email" value="<%= SecurityUtil.h(rememberedEmail) %>" autocomplete="email" class="form-control" placeholder="name@college.edu or company.com" required>
        </div>

        <div class="form-group">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
            <label class="form-label" style="margin-bottom: 0;">Password</label>
            <a href="<%= ctx %>/auth/forgot-password" style="font-size: 13px;">Forgot Password?</a>
          </div>
          <div class="password-wrap">
            <input type="password" id="loginPasswordInput" name="password" autocomplete="current-password" class="form-control" placeholder="Enter your password" required>
            <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('loginPasswordInput', this)">Show</button>
          </div>
        </div>

        <div class="form-group" style="display: flex; align-items: center; justify-content: space-between;">
          <label style="display: inline-flex; align-items: center; gap: 8px; font-size: 13.5px; color: var(--text-muted); cursor: pointer;">
            <input type="checkbox" name="rememberMe" <%= !rememberedEmail.isEmpty() ? "checked" : "" %>> Remember email on this browser
          </label>
        </div>

        <button type="submit" class="btn btn-primary btn-lg" style="width: 100%; margin-top: 6px;">Log In</button>
      </form>

      <div style="margin-top: 24px; background: var(--bg-subtle); padding: 16px; border-radius: 12px; border: 1px solid var(--border-color);">
        <h5 style="font-size: 13px; margin-bottom: 6px; color: var(--primary);">🔑 Role Demo Email Quick-Fill</h5>
        <p style="font-size: 12px; color: var(--text-muted); margin-bottom: 10px;">Select a demo role to fill its email, then enter the unique strong password configured in your local environment.</p>
        <div style="display: flex; flex-direction: column; gap: 8px;">
          <button type="button" onclick="fillDemoEmail('alex.student@college.edu')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
            👤 Candidate: alex.student@college.edu
          </button>
          <button type="button" onclick="fillDemoEmail('recruiter@techcorp.com')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
            🏢 Recruiter: recruiter@techcorp.com
          </button>
          <button type="button" onclick="fillDemoEmail('admin@careerconnect.ai')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
            🛡️ Admin: admin@careerconnect.ai
          </button>
        </div>
      </div>

      <div style="text-align: center; margin-top: 22px; font-size: 14px; color: var(--text-muted);">
        Don't have an account? <a href="<%= ctx %>/register.jsp" style="font-weight: 600;">Register here</a>
      </div>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
  <script>
    function fillDemoEmail(email) {
      document.getElementById('loginEmailInput').value = email;
      const pwd = document.getElementById('loginPasswordInput');
      if (pwd) {
        pwd.value = '';
        pwd.focus();
      }
    }
  </script>
</body>
</html>
