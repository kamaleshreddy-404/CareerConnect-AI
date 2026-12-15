<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    @SuppressWarnings("unchecked")
    List<JobRecommendation> recs = (List<JobRecommendation>) request.getAttribute("recommendations");
    if (recs == null) recs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Set<Integer> savedIds = (Set<Integer>) request.getAttribute("savedJobIds");
    if (savedIds == null) savedIds = Collections.emptySet();
    @SuppressWarnings("unchecked")
    Set<Integer> appliedIds = (Set<Integer>) request.getAttribute("appliedJobIds");
    if (appliedIds == null) appliedIds = Collections.emptySet();

    String filterType = (String) request.getAttribute("filterType");
    if (filterType == null) filterType = "ALL";
    String filterLocation = (String) request.getAttribute("filterLocation");
    if (filterLocation == null) filterLocation = "";
    int filterMinMatch = request.getAttribute("filterMinMatch") instanceof Integer ? (Integer) request.getAttribute("filterMinMatch") : 0;
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Personalized Job Recommendations - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>
  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 20px;">
          <div>
            <h1 style="font-size: 28px;">🎯 Personalized Job Recommendations</h1>
            <p style="color: var(--text-muted);">Live skill-weighted job match scores computed from your profile skills, location &amp; resume</p>
          </div>
          <a href="<%= ctx %>/profile.jsp#skills" class="btn btn-outline btn-sm">Update My Skills &rarr;</a>
        </div>

        <form action="<%= ctx %>/recommendations.jsp" method="GET" class="card" style="margin-bottom: 20px; display: flex; gap: 12px; flex-wrap: wrap; align-items: flex-end;">
          <div style="flex: 1; min-width: 150px;">
            <label class="form-label">Employment Type</label>
            <select name="type" class="form-control">
              <option value="ALL" <%= "ALL".equalsIgnoreCase(filterType) ? "selected" : "" %>>All Types</option>
              <option value="FULL_TIME" <%= "FULL_TIME".equalsIgnoreCase(filterType) ? "selected" : "" %>>Full Time</option>
              <option value="INTERNSHIP" <%= "INTERNSHIP".equalsIgnoreCase(filterType) ? "selected" : "" %>>Internship</option>
              <option value="REMOTE" <%= "REMOTE".equalsIgnoreCase(filterType) ? "selected" : "" %>>Remote</option>
              <option value="CONTRACT" <%= "CONTRACT".equalsIgnoreCase(filterType) ? "selected" : "" %>>Contract</option>
            </select>
          </div>
          <div style="flex: 1; min-width: 150px;">
            <label class="form-label">Location Filter</label>
            <input type="text" name="location" value="<%= SecurityUtil.h(filterLocation) %>" class="form-control" placeholder="e.g. Bangalore or Remote">
          </div>
          <div style="min-width: 140px;">
            <label class="form-label">Min Match %</label>
            <select name="minMatch" class="form-control">
              <option value="0" <%= filterMinMatch == 0 ? "selected" : "" %>>Any (0%+)</option>
              <option value="50" <%= filterMinMatch == 50 ? "selected" : "" %>>50%+</option>
              <option value="70" <%= filterMinMatch == 70 ? "selected" : "" %>>70%+</option>
              <option value="85" <%= filterMinMatch == 85 ? "selected" : "" %>>85%+</option>
            </select>
          </div>
          <button type="submit" class="btn btn-primary">Filter Matches</button>
        </form>

        <% if (recs != null && !recs.isEmpty()) { %>
          <div style="display: flex; flex-direction: column; gap: 18px;">
            <% for (JobRecommendation rec : recs) {
                Job j = rec.getJob();
                if (j == null) continue;
                boolean saved = savedIds.contains(j.getId());
                boolean applied = appliedIds.contains(j.getId());
            %>
              <div class="card">
                <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 16px; margin-bottom: 14px;">
                  <div>
                    <h3 style="font-size: 20px;"><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></h3>
                    <p style="color: var(--text-muted); font-size: 14px;"><%= SecurityUtil.h(j.getCompanyName()) %> &bull; <%= SecurityUtil.h(j.getLocation()) %> &bull; <%= SecurityUtil.h(j.getSalaryRange()) %></p>
                  </div>
                  <div style="text-align: center; padding: 8px 16px; border-radius: 12px; background: <%= rec.getMatchPercentage() >= 70 ? "rgba(16,185,129,0.14)" : "var(--primary-light)" %>;">
                    <div style="font-size: 22px; font-weight: 800; color: <%= rec.getMatchPercentage() >= 70 ? "var(--success)" : "var(--primary)" %>;"><%= rec.getMatchPercentage() %>%</div>
                    <div style="font-size: 11px; color: var(--text-muted);">Match Score</div>
                  </div>
                </div>

                <p style="font-size: 14px; margin-bottom: 14px; background: var(--bg-subtle); padding: 10px 14px; border-radius: var(--radius-sm);">
                  <strong>Why recommended:</strong> <%= SecurityUtil.h(rec.getExplanation()) %>
                </p>

                <div class="grid grid-2" style="margin-bottom: 16px;">
                  <div>
                    <strong style="font-size: 13px; color: var(--success);">✔ Matched Skills</strong>
                    <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 6px;">
                      <% if (rec.getMatchedSkillList() != null && !rec.getMatchedSkillList().isEmpty()) {
                           for (String ms : rec.getMatchedSkillList()) { %>
                        <span class="tag tag-success"><%= SecurityUtil.h(ms) %></span>
                      <% } } else { %><span class="tag">General Domain Fit</span><% } %>
                    </div>
                  </div>
                  <div>
                    <strong style="font-size: 13px; color: var(--danger);">⚠ Skills to Improve</strong>
                    <div style="display: flex; flex-wrap: wrap; gap: 6px; margin-top: 6px;">
                      <% if (rec.getMissingSkillList() != null && !rec.getMissingSkillList().isEmpty()) {
                           for (String miss : rec.getMissingSkillList()) { %>
                        <span class="tag tag-danger"><%= SecurityUtil.h(miss) %></span>
                      <% } } else { %><span class="tag tag-success">Zero Skill Gaps!</span><% } %>
                    </div>
                  </div>
                </div>

                <div style="display: flex; gap: 10px; flex-wrap: wrap; border-top: 1px solid var(--border-color); padding-top: 14px;">
                  <% if (applied) { %>
                    <span class="badge badge-accepted" style="padding: 8px 14px;">✔ Applied</span>
                  <% } else { %>
                    <a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>" class="btn btn-primary btn-sm">🚀 Apply Now</a>
                  <% } %>
                  <form action="<%= ctx %>/seeker/<%= saved ? "unsave-job" : "save-job" %>" method="POST" style="display: inline;">
                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                    <input type="hidden" name="jobId" value="<%= j.getId() %>">
                    <input type="hidden" name="redirect" value="<%= ctx %>/recommendations.jsp">
                    <button type="submit" class="btn btn-outline btn-sm"><%= saved ? "🔖 Saved" : "🔖 Save Job" %></button>
                  </form>
                  <a href="<%= ctx %>/skill-gap.jsp?jobId=<%= j.getId() %>" class="btn btn-outline btn-sm">📊 Skill Gap Roadmap</a>
                </div>
              </div>
            <% } %>
          </div>
        <% } else { %>
          <div class="card empty-state">No active jobs available to recommend yet.</div>
        <% } %>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
