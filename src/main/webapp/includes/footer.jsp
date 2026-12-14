<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<% String ctx = request.getContextPath(); %>
<footer class="footer">
  <div class="container">
    <div class="footer-content">
      <div>
        <div class="footer-logo">CareerConnect AI</div>
        <p style="color: #94a3b8; font-size: 14px; margin-bottom: 18px; max-width: 340px;">
          AI-powered career guidance, ATS resume optimization, and full-stack campus placement platform connecting graduates with enterprise employers.
        </p>
        <div style="display: flex; gap: 8px; flex-wrap: wrap;">
          <span class="tag tag-primary">Java Servlets &amp; JSP</span>
          <span class="tag tag-primary">Service &amp; DAO</span>
          <span class="tag tag-primary">BCrypt Security</span>
          <span class="tag tag-primary">MySQL 8</span>
        </div>
      </div>

      <div class="footer-col">
        <h4>Candidate Modules</h4>
        <ul class="footer-links">
          <li><a href="<%= ctx %>/jobs/browse">Browse All Jobs</a></li>
          <li><a href="<%= ctx %>/career-guidance.jsp">AI Career Guidance</a></li>
          <li><a href="<%= ctx %>/resume-analyzer.jsp">AI Resume Analyzer</a></li>
          <li><a href="<%= ctx %>/recommendations.jsp">Job Recommendations</a></li>
          <li><a href="<%= ctx %>/interview-prep.jsp">Interview Preparation</a></li>
        </ul>
      </div>

      <div class="footer-col">
        <h4>Employers &amp; Admin</h4>
        <ul class="footer-links">
          <li><a href="<%= ctx %>/register.jsp?tab=recruiter">Recruiter Registration</a></li>
          <li><a href="<%= ctx %>/recruiter-dashboard.jsp">Recruiter Portal</a></li>
          <li><a href="<%= ctx %>/admin-dashboard.jsp">Admin Center</a></li>
          <li><a href="<%= ctx %>/login.jsp">Portal Login</a></li>
        </ul>
      </div>

      <div class="footer-col">
        <h4>Support &amp; Architecture</h4>
        <ul class="footer-links">
          <li><a href="<%= ctx %>/index.jsp#contact">Contact &amp; Feedback</a></li>
          <li><a href="<%= ctx %>/jobs/browse?featured=true">Featured Placements</a></li>
          <li><a href="<%= ctx %>/skill-gap.jsp">Skill Gap Analysis</a></li>
          <li><a href="<%= ctx %>/saved-jobs.jsp">Saved Jobs</a></li>
        </ul>
      </div>
    </div>

    <div class="footer-bottom">
      <p>&copy; <%= java.time.Year.now().getValue() %> CareerConnect AI &bull; Full-Stack Java MVC Recruitment &amp; Career Guidance Platform.</p>
    </div>
  </div>
</footer>
