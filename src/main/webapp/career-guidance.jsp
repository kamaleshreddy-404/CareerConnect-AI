<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.AiCareerService, com.careerconnect.service.CandidateService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.List"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    AiCareerService aiService = new AiCareerService();
    CandidateService candService = new CandidateService();
    List<String> userSkills = candService.getSkills(user.getId());
    List<Education> edus = candService.getEducation(user.getId());

    CareerGuidanceReport report = (CareerGuidanceReport) session.getAttribute("latestGuidanceReport");
    if (report == null) {
        report = aiService.generateCareerGuidance(user.getId(), null, null, null);
    }
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>AI Career Guidance - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>
  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="margin-bottom: 24px;">
          <h1 style="font-size: 28px;">🧭 AI Career Guidance &amp; Roadmap</h1>
          <p style="color: var(--text-muted);">Personalized career track recommendation based on your education, skills, and career interests</p>
        </div>

        <div class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 18px; margin-bottom: 16px;">Customize Your Career Inputs</h3>
          <form action="<%= ctx %>/career/guidance" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-3">
              <div class="form-group">
                <label class="form-label">Education / Degree</label>
                <input type="text" name="education" class="form-control" value="<%= SecurityUtil.h(edus.isEmpty() ? "B.Tech in Computer Science" : edus.get(0).getDegree()) %>">
              </div>
              <div class="form-group">
                <label class="form-label">Current Technical Skills</label>
                <input type="text" name="skills" class="form-control" value="<%= SecurityUtil.h(String.join(", ", userSkills)) %>">
              </div>
              <div class="form-group">
                <label class="form-label">Primary Career Interest</label>
                <select name="interest" class="form-control">
                  <option value="Full Stack Java Engineering">Full Stack Java Engineering</option>
                  <option value="AI / Machine Learning & Data Science">AI / Machine Learning &amp; Data Science</option>
                  <option value="Cloud Computing & DevOps">Cloud Computing &amp; DevOps</option>
                </select>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Generate AI Career Guidance</button>
          </form>
        </div>

        <div class="card" style="border-top: 4px solid var(--primary); margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 18px;">
            <div>
              <span class="tag tag-primary">Recommended Track &bull; Engine: <%= SecurityUtil.h(report.getAnalysisSource()) %></span>
              <h2 style="font-size: 24px; margin-top: 8px;"><%= SecurityUtil.h(report.getPrimaryTrack()) %></h2>
              <p style="color: var(--text-muted); font-size: 14px; margin-top: 4px;"><%= SecurityUtil.h(report.getSummary()) %></p>
            </div>
            <div style="text-align: center; padding: 14px 20px; background: var(--primary-light); border-radius: 14px;">
              <div style="font-size: 28px; font-weight: 800; color: var(--primary);"><%= report.getSuitabilityScore() %>%</div>
              <div style="font-size: 12px; color: var(--text-muted);">Career Suitability</div>
            </div>
          </div>

          <div class="grid grid-3" style="margin-bottom: 24px;">
            <div style="background: var(--bg-subtle); padding: 16px; border-radius: var(--radius-md);">
              <h4 style="font-size: 15px; margin-bottom: 10px;">💼 Recommended Roles</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% for (String role : report.getRecommendedRoles()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(role) %></li><% } %>
              </ul>
            </div>
            <div style="background: var(--bg-subtle); padding: 16px; border-radius: var(--radius-md);">
              <h4 style="font-size: 15px; margin-bottom: 10px;">📚 Skills to Learn Next</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% for (String sk : report.getSkillsToLearn()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(sk) %></li><% } %>
              </ul>
            </div>
            <div style="background: var(--bg-subtle); padding: 16px; border-radius: var(--radius-md);">
              <h4 style="font-size: 15px; margin-bottom: 10px;">🏅 Certifications</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% for (String cert : report.getRecommendedCertifications()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(cert) %></li><% } %>
              </ul>
            </div>
          </div>

          <h4 style="font-size: 17px; margin-bottom: 12px;">🗺️ Actionable Career Roadmap</h4>
          <div style="display: flex; flex-direction: column; gap: 10px;">
            <% for (String step : report.getRoadmapSteps()) { %>
              <div style="padding: 12px 16px; border-left: 3px solid var(--primary); background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; font-size: 14px;">
                <%= SecurityUtil.h(step) %>
              </div>
            <% } %>
          </div>
        </div>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
