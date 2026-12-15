<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    CareerGuidanceReport report = (CareerGuidanceReport) request.getAttribute("latestReport");
    @SuppressWarnings("unchecked")
    List<CareerGuidanceReport> guidanceHistory = (List<CareerGuidanceReport>) request.getAttribute("guidanceHistory");
    if (guidanceHistory == null) guidanceHistory = Collections.emptyList();
    String userSkillsCsv = (String) request.getAttribute("userSkillsCsv");
    if (userSkillsCsv == null) userSkillsCsv = "";
    String defaultEdu = (String) request.getAttribute("defaultEdu");
    if (defaultEdu == null) defaultEdu = "B.Tech in Computer Science";
    String savedInterest = (String) request.getAttribute("savedInterest");
    if (savedInterest == null) savedInterest = "";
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
                <input type="text" name="education" class="form-control" value="<%= SecurityUtil.h(defaultEdu) %>">
              </div>
              <div class="form-group">
                <label class="form-label">Current Technical Skills</label>
                <input type="text" name="skills" class="form-control" value="<%= SecurityUtil.h(userSkillsCsv) %>">
              </div>
              <div class="form-group">
                <label class="form-label">Primary Career Interest</label>
                <select name="interest" class="form-control">
                  <option value="Full Stack Java Engineering" <%= savedInterest.contains("Java") ? "selected" : "" %>>Full Stack Java Engineering</option>
                  <option value="AI / Machine Learning & Data Science" <%= savedInterest.contains("Data") ? "selected" : "" %>>AI / Machine Learning &amp; Data Science</option>
                  <option value="Cloud Computing & DevOps" <%= savedInterest.contains("Cloud") ? "selected" : "" %>>Cloud Computing &amp; DevOps</option>
                </select>
              </div>
            </div>
            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Experience Level</label>
                <select name="experienceLevel" class="form-control">
                  <option value="Entry Level / Fresher">Entry Level / Fresher (0–1 yrs)</option>
                  <option value="Internship">Student / Internship</option>
                  <option value="Junior Developer (1-3 yrs)">Junior Developer (1–3 yrs)</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">Preferred Location</label>
                <input type="text" name="preferredLocation" class="form-control" value="<%= SecurityUtil.h(user.getLocation() != null && !user.getLocation().isBlank() ? user.getLocation() : "Bangalore / Remote") %>">
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Generate &amp; Save Career Guidance</button>
          </form>
        </div>

        <% if (report != null) { %>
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
                <% if (report.getRecommendedRoles() != null) { for (String role : report.getRecommendedRoles()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(role) %></li><% } } %>
              </ul>
            </div>
            <div style="background: var(--bg-subtle); padding: 16px; border-radius: var(--radius-md);">
              <h4 style="font-size: 15px; margin-bottom: 10px;">📚 Skills to Learn Next</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% if (report.getSkillsToLearn() != null) { for (String sk : report.getSkillsToLearn()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(sk) %></li><% } } %>
              </ul>
            </div>
            <div style="background: var(--bg-subtle); padding: 16px; border-radius: var(--radius-md);">
              <h4 style="font-size: 15px; margin-bottom: 10px;">🏅 Certifications</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% if (report.getRecommendedCertifications() != null) { for (String cert : report.getRecommendedCertifications()) { %><li style="margin-bottom: 4px;"><%= SecurityUtil.h(cert) %></li><% } } %>
              </ul>
            </div>
          </div>

          <% if (report.getLearningResources() != null && !report.getLearningResources().isEmpty()) { %>
            <div style="background: var(--bg-subtle); padding: 14px 16px; border-radius: var(--radius-md); margin-bottom: 20px;">
              <h4 style="font-size: 15px; margin-bottom: 8px;">📖 Recommended Learning Resources</h4>
              <ul style="padding-left: 18px; font-size: 13.5px;">
                <% for (String res : report.getLearningResources()) { %><li style="margin-bottom: 3px;"><%= SecurityUtil.h(res) %></li><% } %>
              </ul>
            </div>
          <% } %>

          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; margin-bottom: 12px;">
            <h4 style="font-size: 17px;">🗺️ 4-Month Learning Roadmap &amp; Progress Tracker</h4>
            <% if (report.getId() > 0) { %>
              <form action="<%= ctx %>/career/guidance/progress" method="POST" style="display: flex; align-items: center; gap: 8px;">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <input type="hidden" name="reportId" value="<%= report.getId() %>">
                <select name="progressPercentage" class="form-control" style="padding: 6px 10px; width: auto;" onchange="this.form.submit()">
                  <option value="0" <%= report.getProgressPercentage() == 0 ? "selected" : "" %>>Progress: 0% (Started)</option>
                  <option value="25" <%= report.getProgressPercentage() == 25 ? "selected" : "" %>>Month 1 Done (25%)</option>
                  <option value="50" <%= report.getProgressPercentage() == 50 ? "selected" : "" %>>Month 2 Done (50%)</option>
                  <option value="75" <%= report.getProgressPercentage() == 75 ? "selected" : "" %>>Month 3 Done (75%)</option>
                  <option value="100" <%= report.getProgressPercentage() == 100 ? "selected" : "" %>>Roadmap Complete (100%)</option>
                </select>
              </form>
            <% } %>
          </div>
          <div style="display: flex; flex-direction: column; gap: 10px;">
            <% if (report.getRoadmapSteps() != null) { for (String step : report.getRoadmapSteps()) { %>
              <div style="padding: 12px 16px; border-left: 3px solid var(--primary); background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; font-size: 14px;">
                <%= SecurityUtil.h(step) %>
              </div>
            <% } } %>
          </div>
        </div>
        <% } %>

        <% if (!guidanceHistory.isEmpty()) { %>
          <div class="card">
            <h3 style="font-size: 18px; margin-bottom: 12px;">📜 Saved Career Roadmaps</h3>
            <div class="table-wrap">
              <table class="data-table">
                <thead><tr><th>Career Track</th><th>Suitability</th><th>Progress</th><th>Action</th></tr></thead>
                <tbody>
                  <% for (CareerGuidanceReport gh : guidanceHistory) { %>
                    <tr>
                      <td style="font-weight: 600;"><%= SecurityUtil.h(gh.getPrimaryTrack()) %></td>
                      <td><span class="tag tag-primary"><%= gh.getSuitabilityScore() %>%</span></td>
                      <td><span class="tag tag-success"><%= gh.getProgressPercentage() %>%</span></td>
                      <td><a href="<%= ctx %>/career-guidance.jsp?id=<%= gh.getId() %>" class="btn btn-outline btn-sm">Load Roadmap</a></td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          </div>
        <% } %>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
