<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.AiCareerService, com.careerconnect.service.JobService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, com.google.gson.Gson, com.google.gson.reflect.TypeToken, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    AiCareerService aiService = new AiCareerService();
    JobService jobService = new JobService();
    List<Job> activeJobs = jobService.searchJobs(null, 0, null, null, false);

    String jobIdParam = request.getParameter("jobId");
    SkillGapReport report = null;
    if (jobIdParam != null && !jobIdParam.isEmpty()) {
        try {
            report = aiService.analyzeSkillGap(user.getId(), null, Integer.parseInt(jobIdParam));
        } catch (Exception ignored) {}
    }
    if (report == null) {
        report = (SkillGapReport) session.getAttribute("latestSkillGapReport");
    }
    if (report == null) {
        report = aiService.analyzeSkillGap(user.getId(), "Software Engineer", null);
    }

    List<SkillGapReport> history = aiService.getSkillGapHistory(user.getId());
    List<Map<String, String>> roadmap = new ArrayList<>();
    try {
        roadmap = new Gson().fromJson(report.getRoadmapJson(), new TypeToken<List<Map<String, String>>>(){}.getType());
    } catch (Exception ignored) {}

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
                    <option value="<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %> (<%= SecurityUtil.h(j.getCompanyName()) %>)</option>
                  <% } %>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">Target Role Track</label>
                <select name="targetRole" class="form-control">
                  <option value="Software Engineer">Software Engineer</option>
                  <option value="Data Scientist">Data Scientist</option>
                  <option value="AI / ML Engineer">AI / ML Engineer</option>
                  <option value="Cloud DevOps">Cloud DevOps</option>
                  <option value="Web Developer">Web Developer</option>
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

          <h4 style="font-size: 16px; margin-bottom: 12px;">🗺️ Personalized Learning Roadmap</h4>
          <div style="display: flex; flex-direction: column; gap: 10px;">
            <% if (roadmap != null) { for (Map<String, String> step : roadmap) { %>
              <div style="padding: 12px 16px; border-left: 3px solid var(--primary); background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0;">
                <strong><%= SecurityUtil.h(step.get("week")) %> &mdash; <%= SecurityUtil.h(step.get("skill")) %>:</strong>
                <span style="font-size: 13.5px; color: var(--text-muted);"><%= SecurityUtil.h(step.get("action")) %></span>
              </div>
            <% } } %>
          </div>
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
