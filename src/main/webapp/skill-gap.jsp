<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    @SuppressWarnings("unchecked")
    List<Job> activeJobs = (List<Job>) request.getAttribute("activeJobs");
    if (activeJobs == null) activeJobs = Collections.emptyList();
    SkillGapReport report = (SkillGapReport) request.getAttribute("latestGap");
    @SuppressWarnings("unchecked")
    List<SkillGapReport> history = (List<SkillGapReport>) request.getAttribute("skillGapHistory");
    if (history == null) history = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Map<String, String>> roadmap = (List<Map<String, String>>) request.getAttribute("roadmapSteps");
    if (roadmap == null) roadmap = Collections.emptyList();

    int selectedJobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
    String selectedRole = report != null && report.getTargetRole() != null ? report.getTargetRole() : "Software Engineer";
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Skill Gap Analysis - CareerConnect AI</title>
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
          <h1 style="font-size: 28px;">📊 Skill Gap Analysis &amp; Learning Roadmap</h1>
          <p style="color: var(--text-muted);">Compare your existing skills against industry roles or specific job postings</p>
        </div>

        <div class="card" style="margin-bottom: 28px;">
          <form action="<%= ctx %>/career/skill-gap" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Compare Against Specific Job Opening</label>
                <select name="jobId" class="form-control">
                  <option value="0">-- Or Use Target Role Below --</option>
                  <% for (Job j : activeJobs) { %>
                    <option value="<%= j.getId() %>" <%= (selectedJobId == j.getId()) ? "selected" : "" %>><%= SecurityUtil.h(j.getTitle()) %> (<%= SecurityUtil.h(j.getCompanyName()) %>)</option>
                  <% } %>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">Target Role Track</label>
                <select name="targetRole" class="form-control">
                  <option value="Software Engineer" <%= selectedRole.contains("Software") ? "selected" : "" %>>Software Engineer</option>
                  <option value="Data Scientist" <%= selectedRole.contains("Data") ? "selected" : "" %>>Data Scientist</option>
                  <option value="AI / ML Engineer" <%= selectedRole.contains("AI") ? "selected" : "" %>>AI / ML Engineer</option>
                  <option value="Cloud DevOps" <%= selectedRole.contains("Cloud") ? "selected" : "" %>>Cloud DevOps</option>
                  <option value="Web Developer" <%= selectedRole.contains("Web") ? "selected" : "" %>>Web Developer</option>
                </select>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Run Skill Gap Comparison</button>
          </form>
        </div>

        <div class="card" style="border-top: 4px solid var(--primary); margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 16px;">
            <div>
              <span class="tag tag-primary">Target Benchmark</span>
              <h2 style="font-size: 22px; margin-top: 6px;"><%= SecurityUtil.h(report.getTargetRole()) %></h2>
            </div>
            <div style="min-width: 200px;">
              <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
                <span>Skill Readiness</span>
                <strong style="color: var(--primary);"><%= report.getProgressPercentage() %>%</strong>
              </div>
              <div class="progress-track">
                <div class="progress-fill" style="width: <%= report.getProgressPercentage() %>%;"></div>
              </div>
            </div>
          </div>

          <div class="grid grid-2" style="margin-bottom: 22px;">
            <div style="background: var(--bg-subtle); padding: 14px; border-radius: var(--radius-md);">
              <h4 style="font-size: 14.5px; color: var(--success); margin-bottom: 8px;">✔ Matched Skills</h4>
              <div style="display: flex; flex-wrap: wrap; gap: 6px;">
                <% if (report.getMatchedSkills() != null && !report.getMatchedSkills().isBlank()) {
                     for (String s : report.getMatchedSkills().split(",")) { %>
                  <span class="tag tag-success"><%= SecurityUtil.h(s.trim()) %></span>
                <% } } else { %><span class="text-muted">None matched yet</span><% } %>
              </div>
            </div>
            <div style="background: var(--bg-subtle); padding: 14px; border-radius: var(--radius-md);">
              <h4 style="font-size: 14.5px; color: var(--danger); margin-bottom: 8px;">⚠ Missing Skills</h4>
              <div style="display: flex; flex-wrap: wrap; gap: 6px;">
                <% if (report.getMissingSkills() != null && !report.getMissingSkills().isBlank()) {
                     for (String s : report.getMissingSkills().split(",")) { %>
                  <span class="tag tag-danger"><%= SecurityUtil.h(s.trim()) %></span>
                <% } } else { %><span class="tag tag-success">All skills matched!</span><% } %>
              </div>
            </div>
          </div>

          <h4 style="font-size: 16px; margin-bottom: 12px;">🗺️ Personalized Weekly Learning Roadmap</h4>
          <% if (!roadmap.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 10px;">
              <% for (int idx = 0; idx < roadmap.size(); idx++) {
                  Map<String, String> step = roadmap.get(idx);
                  String status = step.getOrDefault("status", "NOT_STARTED");
              %>
                <div style="padding: 12px 16px; border-left: 3px solid <%= "COMPLETED".equals(status) ? "var(--success)" : ("IN_PROGRESS".equals(status) ? "var(--warning)" : "var(--primary)") %>; background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; display: flex; justify-content: space-between; align-items: center; gap: 12px; flex-wrap: wrap;">
                  <div>
                    <strong><%= SecurityUtil.h(step.get("week")) %> &mdash; <%= SecurityUtil.h(step.get("skill")) %>:</strong>
                    <span style="font-size: 13.5px; color: var(--text-muted);"><%= SecurityUtil.h(step.get("action")) %></span>
                  </div>
                  <select class="form-control" style="width: auto; padding: 4px 8px; font-size: 12.5px;" onchange="updateRoadmapStep(<%= report != null ? report.getId() : 0 %>, <%= idx %>, this.value)">
                    <option value="NOT_STARTED" <%= "NOT_STARTED".equals(status) ? "selected" : "" %>>Not Started</option>
                    <option value="IN_PROGRESS" <%= "IN_PROGRESS".equals(status) ? "selected" : "" %>>In Progress</option>
                    <option value="COMPLETED" <%= "COMPLETED".equals(status) ? "selected" : "" %>>Completed</option>
                  </select>
                </div>
              <% } %>
            </div>
            <form id="roadmapSaveForm" action="<%= ctx %>/career/skill-gap/progress" method="POST" style="display:none;">
              <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
              <input type="hidden" name="reportId" id="roadmapReportId">
              <input type="hidden" name="roadmapJson" id="roadmapJsonInput">
              <input type="hidden" name="progressPercentage" id="roadmapPctInput">
            </form>
            <script>
              const currentRoadmap = <%= report != null && report.getRoadmapJson() != null ? report.getRoadmapJson() : "[]" %>;
              function updateRoadmapStep(reportId, idx, newStatus) {
                if (!reportId || !currentRoadmap[idx]) return;
                currentRoadmap[idx].status = newStatus;
                const done = currentRoadmap.filter(s => s.status === 'COMPLETED').length;
                const pct = currentRoadmap.length ? Math.round((done / currentRoadmap.length) * 100) : 0;
                document.getElementById('roadmapReportId').value = reportId;
                document.getElementById('roadmapJsonInput').value = JSON.stringify(currentRoadmap);
                document.getElementById('roadmapPctInput').value = pct;
                document.getElementById('roadmapSaveForm').submit();
              }
            </script>
          <% } else { %>
            <div class="empty-state">Select a job or role above to generate your weekly learning roadmap.</div>
          <% } %>
        </div>

        <% if (history != null && !history.isEmpty()) { %>
          <div class="card">
            <h3 style="font-size: 18px; margin-bottom: 14px;">Recent Skill Gap Comparisons</h3>
            <div class="table-wrap">
              <table class="data-table">
                <thead><tr><th>Target</th><th>Readiness</th><th>Matched</th><th>Missing</th></tr></thead>
                <tbody>
                  <% for (SkillGapReport h : history) { %>
                    <tr>
                      <td style="font-weight: 600;"><%= SecurityUtil.h(h.getTargetRole()) %></td>
                      <td><span class="tag tag-primary"><%= h.getProgressPercentage() %>%</span></td>
                      <td style="font-size: 12.5px;"><%= SecurityUtil.h(h.getMatchedSkills()) %></td>
                      <td style="font-size: 12.5px; color: var(--danger);"><%= SecurityUtil.h(h.getMissingSkills()) %></td>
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
