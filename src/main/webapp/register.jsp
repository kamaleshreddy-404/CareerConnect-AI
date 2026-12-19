<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.util.SecurityUtil"%>
<%
    String ctx = request.getContextPath();
    String error = (String) request.getAttribute("error");
    String tab = request.getParameter("tab");
    boolean recruiterTab = "recruiter".equalsIgnoreCase(tab);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Register Account - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="max-width: 560px; margin: 48px auto;">
    <div class="card" style="padding: 34px;">
      <div style="text-align: center; margin-bottom: 22px;">
        <h2 style="font-size: 26px;">Create your Account</h2>
        <p style="color: var(--text-muted); font-size: 14px; margin-top: 4px;">Join the CareerConnect AI placement network</p>
      </div>

      <div style="display: flex; gap: 8px; margin-bottom: 24px; background: var(--bg-subtle); padding: 4px; border-radius: var(--radius-md);">
        <button type="button" id="tab-seeker" onclick="switchTab('seeker')" class="btn <%= recruiterTab ? "btn-outline" : "btn-primary" %> btn-sm" style="flex: 1;">Candidate / Job Seeker</button>
        <button type="button" id="tab-recruiter" onclick="switchTab('recruiter')" class="btn <%= recruiterTab ? "btn-primary" : "btn-outline" %> btn-sm" style="flex: 1;">Recruiter / Employer</button>
      </div>

      <% if (error != null) { %>
        <div class="alert alert-danger">⚠️ <%= SecurityUtil.h(error) %></div>
      <% } %>

      <!-- Candidate Registration -->
      <form id="form-seeker" action="<%= ctx %>/auth/register-user" method="POST" onsubmit="return validateRegPasswords('candPwd', 'candConfirmPwd');" style="display: <%= recruiterTab ? "none" : "block" %>;">
        <input type="hidden" name="termsRequired" value="true">
        <div class="form-group">
          <label class="form-label">Full Name</label>
          <input type="text" name="name" class="form-control" placeholder="Alex Johnson" required>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">College / Personal Email</label>
            <input type="email" name="email" class="form-control" placeholder="alex@college.edu" required>
          </div>
          <div class="form-group">
            <label class="form-label">Phone Number</label>
            <input type="tel" name="phone" class="form-control" placeholder="9876543210">
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Password (8+ chars, Aa1!)</label>
            <div class="password-wrap">
              <input type="password" id="candPwd" name="password" minlength="8" autocomplete="new-password" class="form-control" placeholder="Create strong password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('candPwd', this)">Show</button>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Confirm Password</label>
            <div class="password-wrap">
              <input type="password" id="candConfirmPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="Repeat password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('candConfirmPwd', this)">Show</button>
            </div>
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Target Role / Headline</label>
            <input type="text" name="headline" class="form-control" placeholder="Java Full-Stack Developer">
          </div>
          <div class="form-group">
            <label class="form-label">Location</label>
            <input type="text" name="location" class="form-control" placeholder="Bangalore, India">
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">Bio / Career Goal</label>
          <textarea name="bio" class="form-control" rows="2" placeholder="Final year CS student passionate about Java, Spring Boot & React..."></textarea>
        </div>
        <div class="form-group">
          <label style="display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--text-muted); cursor: pointer;">
            <input type="checkbox" name="terms" required> I agree to the CareerConnect AI Terms &amp; Privacy Guidelines
          </label>
        </div>
        <button type="submit" class="btn btn-primary btn-lg" style="width: 100%;">Create Candidate Account</button>
      </form>

      <!-- Recruiter Registration -->
      <form id="form-recruiter" action="<%= ctx %>/auth/register-recruiter" method="POST" onsubmit="return validateRegPasswords('recPwd', 'recConfirmPwd');" style="display: <%= recruiterTab ? "block" : "none" %>;">
        <input type="hidden" name="termsRequired" value="true">
        <div class="form-group">
          <label class="form-label">Full Name</label>
          <input type="text" name="name" class="form-control" placeholder="Jane Doe" required>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Work Email</label>
            <input type="email" name="email" class="form-control" placeholder="jane@company.com" required>
          </div>
          <div class="form-group">
            <label class="form-label">Phone Number</label>
            <input type="tel" name="phone" class="form-control" placeholder="9876543210">
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Password (8+ chars, Aa1!)</label>
            <div class="password-wrap">
              <input type="password" id="recPwd" name="password" minlength="8" autocomplete="new-password" class="form-control" placeholder="Create strong password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('recPwd', this)">Show</button>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Confirm Password</label>
            <div class="password-wrap">
              <input type="password" id="recConfirmPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="Repeat password" required>
              <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('recConfirmPwd', this)">Show</button>
            </div>
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Company Name</label>
            <input type="text" name="companyName" class="form-control" placeholder="TechCorp Innovations" required>
          </div>
          <div class="form-group">
            <label class="form-label">Website</label>
            <input type="url" name="website" class="form-control" placeholder="https://company.com">
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">Designation / Role</label>
          <input type="text" name="position" class="form-control" placeholder="Lead Technical Recruiter" required>
        </div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Industry</label>
            <input type="text" name="industry" class="form-control" placeholder="IT & Software">
          </div>
          <div class="form-group">
            <label class="form-label">Location</label>
            <input type="text" name="location" class="form-control" placeholder="Bangalore, India">
          </div>
        </div>
        <div class="form-group">
          <label style="display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--text-muted); cursor: pointer;">
            <input type="checkbox" name="terms" required> I agree to the Recruiter Verification &amp; Platform Policies
          </label>
        </div>
        <button type="submit" class="btn btn-primary btn-lg" style="width: 100%;">Create Recruiter Account</button>
      </form>

      <div style="text-align: center; margin-top: 22px; font-size: 14px; color: var(--text-muted);">
        Already have an account? <a href="<%= ctx %>/login.jsp" style="font-weight: 600;">Sign In</a>
      </div>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
  <script>
    function switchTab(tab) {
      if (tab === 'seeker') {
        document.getElementById('form-seeker').style.display = 'block';
        document.getElementById('form-recruiter').style.display = 'none';
        document.getElementById('tab-seeker').className = 'btn btn-primary btn-sm';
        document.getElementById('tab-recruiter').className = 'btn btn-outline btn-sm';
      } else {
        document.getElementById('form-seeker').style.display = 'none';
        document.getElementById('form-recruiter').style.display = 'block';
        document.getElementById('tab-seeker').className = 'btn btn-outline btn-sm';
        document.getElementById('tab-recruiter').className = 'btn btn-primary btn-sm';
      }
    }

    function validateRegPasswords(pId, cId) {
      const p1 = document.getElementById(pId);
      const p2 = document.getElementById(cId);
      if (p1 && p2 && p1.value !== p2.value) {
        showToast('Password and Confirm Password do not match.', 'info');
        p2.focus();
        return false;
      }
      return true;
    }
  </script>
</body>
</html>
