<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.util.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String success = (String) request.getAttribute("success");
    String demoToken = (String) request.getAttribute("demoResetToken");
    String resetEmail = (String) request.getAttribute("resetEmail");
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Reset Password - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>
  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="max-width: 480px; margin: 56px auto;">
    <div class="card" style="padding: 34px;">
      <div style="text-align: center; margin-bottom: 24px;">
        <h2 style="font-size: 24px;">Secure Password Recovery</h2>
        <p style="color: var(--text-muted); font-size: 14px; margin-top: 4px;">Request a SHA-256 verification token and reset your BCrypt password</p>
      </div>

      <% if (error != null) { %>
        <div class="alert alert-danger">⚠️ <%= SecurityUtil.h(error) %></div>
      <% } %>
      <% if (success != null) { %>
        <div class="alert alert-success">✔ <%= SecurityUtil.h(success) %></div>
      <% } %>
      <% if (demoToken != null) { %>
        <div class="alert alert-warning" style="word-break: break-all;">
          <strong>Demo Reset Token (SMTP Dev Mode):</strong><br/>
          <code><%= SecurityUtil.h(demoToken) %></code>
        </div>
      <% } %>

      <% if (demoToken == null) { %>
        <form action="<%= ctx %>/auth/forgot-password" method="POST">
          <div class="form-group">
            <label class="form-label">Step 1: Registered Email</label>
            <input type="email" name="email" class="form-control" placeholder="alex.student@college.edu" required>
          </div>
          <button type="submit" class="btn btn-primary btn-lg" style="width: 100%;">Send Verification Token</button>
        </form>
      <% } else { %>
        <form action="<%= ctx %>/auth/reset-password" method="POST">
          <input type="hidden" name="email" value="<%= SecurityUtil.h(resetEmail) %>">
          <div class="form-group">
            <label class="form-label">Verification Token</label>
            <input type="text" name="token" value="<%= SecurityUtil.h(demoToken) %>" class="form-control" required>
          </div>
          <div class="form-group">
            <label class="form-label">New Password (8+ chars: upper, lower, digit &amp; symbol)</label>
            <div class="password-wrap">
              <input type="password" id="resetNewPwd" name="newPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="Enter new strong password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('resetNewPwd', this)">Show</button>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Confirm New Password</label>
            <div class="password-wrap">
              <input type="password" id="resetConfirmPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="Repeat new password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('resetConfirmPwd', this)">Show</button>
            </div>
          </div>
          <button type="submit" class="btn btn-primary btn-lg" style="width: 100%;">Verify Token &amp; Reset Password</button>
        </form>
      <% } %>

      <div style="text-align: center; margin-top: 20px; font-size: 14px;">
        <a href="<%= ctx %>/login.jsp">&larr; Back to Login</a>
      </div>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
