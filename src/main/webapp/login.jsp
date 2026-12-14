<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.util.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    if ("true".equals(request.getParameter("logout"))) {
        session.invalidate();
        response.sendRedirect(ctx + "/login.jsp?msg=logged_out");
        return;
    }
    String error = (String) request.getAttribute("error");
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
          <input type="email" name="email" class="form-control" placeholder="name@college.edu or company.com" required>
        </div>

        <div class="form-group">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px;">
            <label class="form-label" style="margin-bottom: 0;">Password</label>
            <a href="<%= ctx %>/auth/forgot-password" style="font-size: 13px;">Forgot Password?</a>
          </div>
          <input type="password" name="password" class="form-control" placeholder="Enter password" required>
        </div>

        <button type="submit" class="btn btn-primary btn-lg" style="width: 100%; margin-top: 6px;">Log In</button>
      </form>

      <div style="margin-top: 24px; background: var(--bg-subtle); padding: 16px; border-radius: 12px; border: 1px solid var(--border-color);">
        <h5 style="font-size: 13px; margin-bottom: 10px; color: var(--primary);">🔑 Quick Demo Accounts (Password: password123):</h5>
        <div style="display: flex; flex-direction: column; gap: 8px;">
          <button type="button" onclick="loginDemo('alex.student@college.edu', 'password123')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
            👤 Candidate: alex.student@college.edu
          </button>
          <button type="button" onclick="loginDemo('recruiter@techcorp.com', 'password123')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
            🏢 Recruiter: recruiter@techcorp.com
          </button>
          <button type="button" onclick="loginDemo('admin@careerconnect.ai', 'password123')" class="btn btn-outline btn-sm" style="justify-content: flex-start;">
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
    function loginDemo(email, pass) {
      document.querySelector('#loginForm input[name="email"]').value = email;
      document.querySelector('#loginForm input[name="password"]').value = pass;
      document.getElementById('loginForm').submit();
    }
  </script>
</body>
</html>
