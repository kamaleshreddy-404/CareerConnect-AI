<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    @SuppressWarnings("unchecked")
    List<Application> myApps = (List<Application>) request.getAttribute("myApps");
    if (myApps == null) myApps = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    if (notifications == null) notifications = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Interview> interviews = (List<Interview>) request.getAttribute("interviews");
    if (interviews == null) interviews = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<JobRecommendation> topRecs = (List<JobRecommendation>) request.getAttribute("topRecs");
    if (topRecs == null) topRecs = Collections.emptyList();

    int profilePct = request.getAttribute("profilePct") instanceof Integer ? (Integer) request.getAttribute("profilePct") : 0;
    int totalAppsCount = request.getAttribute("totalAppsCount") instanceof Integer ? (Integer) request.getAttribute("totalAppsCount") : myApps.size();
    int underReviewCount = request.getAttribute("underReviewCount") instanceof Integer ? (Integer) request.getAttribute("underReviewCount") : 0;
    int shortlistedCount = request.getAttribute("shortlistedCount") instanceof Integer ? (Integer) request.getAttribute("shortlistedCount") : 0;
    int rejectedCount = request.getAttribute("rejectedCount") instanceof Integer ? (Integer) request.getAttribute("rejectedCount") : 0;
    int unreadCount = request.getAttribute("unreadCount") instanceof Integer ? (Integer) request.getAttribute("unreadCount") : 0;
    int savedCount = request.getAttribute("savedCount") instanceof Integer ? (Integer) request.getAttribute("savedCount") : 0;
    int avgScore = request.getAttribute("avgAts") instanceof Integer ? (Integer) request.getAttribute("avgAts") : 0;
    String appStatusFilter = (String) request.getAttribute("appStatusFilter");
    if (appStatusFilter == null) appStatusFilter = "ALL";
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Candidate Dashboard - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <!-- Welcome Banner with Profile Completion -->
        <div class="card" style="background: linear-gradient(135deg, var(--primary), #1d4ed8); color: white; margin-bottom: 28px; padding: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px;">
            <div>
              <h2 style="font-size: 25px; color: white; margin-bottom: 6px;">Welcome back, <%= SecurityUtil.h(user.getName()) %>! 👋</h2>
              <p style="opacity: 0.92; font-size: 14.5px;">Track your placement workflow, inspect AI job matches, prepare for interviews, and keep your profile 100% recruiter-ready.</p>
            </div>
            <div style="min-width: 210px; background: rgba(255,255,255,0.14); padding: 14px 16px; border-radius: 12px;">
              <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
                <span>Profile Strength</span>
                <strong><%= profilePct %>%</strong>
              </div>
              <div style="height: 8px; background: rgba(255,255,255,0.25); border-radius: 999px; overflow: hidden;">
                <div style="height: 100%; width: <%= profilePct %>%; background: #34d399;"></div>
              </div>
              <a href="<%= ctx %>/profile.jsp" style="color: #fff; font-size: 12px; display: inline-block; margin-top: 6px; text-decoration: underline;">Complete Profile &rarr;</a>
            </div>
          </div>
        </div>

        <!-- Quick Stats -->
        <div class="grid grid-4" style="margin-bottom: 20px;">
          <div class="stat-card">
            <div class="stat-icon">📄</div>
            <div>
              <div class="stat-val"><%= totalAppsCount %></div>
              <div class="stat-label">Total Applications</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(16,185,129,0.15); color: var(--success);">✨</div>
            <div>
              <div class="stat-val"><%= avgScore %>%</div>
              <div class="stat-label">Avg ATS Score</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(245,158,11,0.15); color: #d97706;">🔖</div>
            <div>
              <div class="stat-val"><%= savedCount %></div>
              <div class="stat-label">Saved Jobs</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(139,92,246,0.15); color: #7c3aed;">📅</div>
            <div>
              <div class="stat-val"><%= interviews.size() %></div>
              <div class="stat-label">Interview Invites</div>
            </div>
          </div>
        </div>
        <div style="display: flex; gap: 10px; flex-wrap: wrap; margin-bottom: 28px;">
          <span class="tag tag-warning">Under Review / Applied: <%= underReviewCount %></span>
          <span class="tag tag-success">Shortlisted / Selected: <%= shortlistedCount %></span>
          <span class="tag tag-danger">Rejected: <%= rejectedCount %></span>
        </div>

        <!-- Candidate Feature Hub -->
        <div class="grid grid-3" style="margin-bottom: 28px;">
          <a href="<%= ctx %>/career-guidance.jsp" class="category-card">
            <div class="category-icon">🧭</div>
            <h3>AI Career Guidance</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Suitability score, career roadmap &amp; certifications</p>
          </a>
          <a href="<%= ctx %>/resume-analyzer.jsp" class="category-card">
            <div class="category-icon">✨</div>
            <h3>Resume ATS Analyzer</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Upload PDF or paste text, view feedback &amp; reports</p>
          </a>
          <a href="<%= ctx %>/recommendations.jsp" class="category-card">
            <div class="category-icon">🎯</div>
            <h3>Job Recommendations</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Weighted skill matches with transparent match score</p>
          </a>
          <a href="<%= ctx %>/skill-gap.jsp" class="category-card">
            <div class="category-icon">📊</div>
            <h3>Skill Gap Analysis</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Compare skills against jobs &amp; track weekly progress</p>
          </a>
          <a href="<%= ctx %>/interview-prep.jsp" class="category-card">
            <div class="category-icon">🎤</div>
            <h3>Interview Prep Hub</h3>
            <p style="font-size: 13px; color: var(--text-muted);">12 categories, Q&amp;A flashcards &amp; interactive MCQs</p>
          </a>
          <a href="<%= ctx %>/saved-jobs.jsp" class="category-card">
            <div class="category-icon">🔖</div>
            <h3>Saved Jobs (<%= savedCount %>)</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Manage your bookmarked openings &amp; apply quickly</p>
          </a>
        </div>

        <!-- Top Personalized Recommendations Preview -->
        <div class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">🎯 Top Personalized Job Matches</h3>
            <a href="<%= ctx %>/recommendations.jsp" class="btn btn-outline btn-sm">See All Matches &rarr;</a>
          </div>
          <% if (topRecs != null && !topRecs.isEmpty()) { %>
            <div class="grid grid-2">
              <% for (int i = 0; i < Math.min(2, topRecs.size()); i++) {
                  JobRecommendation rec = topRecs.get(i);
                  Job j = rec.getJob();
              %>
                <div style="padding: 16px; border: 1px solid var(--border-color); border-radius: var(--radius-md); background: var(--bg-subtle);">
                  <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 10px;">
                    <h4 style="font-size: 16px;"><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></h4>
                    <span class="badge badge-accepted"><%= rec.getMatchPercentage() %>% Match</span>
                  </div>
                  <p style="font-size: 13px; color: var(--text-muted); margin: 4px 0 8px;"><%= SecurityUtil.h(j.getCompanyName()) %> &bull; <%= SecurityUtil.h(j.getLocation()) %></p>
                  <p style="font-size: 12.5px; color: var(--text-muted); margin-bottom: 12px;"><%= SecurityUtil.h(rec.getExplanation()) %></p>
                  <div style="display: flex; gap: 8px;">
                    <a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>" class="btn btn-primary btn-sm">Apply Now</a>
                    <a href="<%= ctx %>/skill-gap.jsp?jobId=<%= j.getId() %>" class="btn btn-outline btn-sm">Skill Gap</a>
                  </div>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">Add skills to your profile to unlock personalized AI job recommendations.</div>
          <% } %>
        </div>

        <!-- Applications Table -->
        <div id="applications" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">📋 My Applications &amp; Workflow Status</h3>
            <form action="<%= ctx %>/user-dashboard.jsp#applications" method="GET" style="display: flex; gap: 8px; align-items: center;">
              <select name="appStatus" class="form-control" style="padding: 6px 10px; width: auto;" onchange="this.form.submit()">
                <option value="ALL" <%= "ALL".equalsIgnoreCase(appStatusFilter) || appStatusFilter.isEmpty() ? "selected" : "" %>>All Statuses</option>
                <option value="APPLIED" <%= "APPLIED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>APPLIED</option>
                <option value="UNDER_REVIEW" <%= "UNDER_REVIEW".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>UNDER REVIEW</option>
                <option value="SHORTLISTED" <%= "SHORTLISTED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>SHORTLISTED</option>
                <option value="INTERVIEW_SCHEDULED" <%= "INTERVIEW_SCHEDULED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>INTERVIEW SCHEDULED</option>
                <option value="SELECTED" <%= "SELECTED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>SELECTED</option>
                <option value="OFFER_RELEASED" <%= "OFFER_RELEASED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>OFFER RELEASED</option>
                <option value="REJECTED" <%= "REJECTED".equalsIgnoreCase(appStatusFilter) ? "selected" : "" %>>REJECTED</option>
              </select>
            </form>
          </div>

          <% if (!myApps.isEmpty()) { %>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Applied Date</th>
                    <th>Match Score</th>
                    <th>Workflow Status &amp; Updates</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  <% for(Application app : myApps) {
                      String st = app.getStatus() != null ? app.getStatus() : "APPLIED";
                      boolean canWithdraw = "APPLIED".equals(st) || "UNDER_REVIEW".equals(st) || "SHORTLISTED".equals(st);
                  %>
                    <tr>
                      <td style="font-weight: 600;">
                        <a href="<%= ctx %>/jobs/detail?id=<%= app.getJobId() %>"><%= SecurityUtil.h(app.getJobTitle()) %></a>
                      </td>
                      <td style="color: var(--text-muted);"><%= SecurityUtil.h(app.getCompanyName()) %></td>
                      <td><%= app.getAppliedAt() != null ? app.getAppliedAt().toString().substring(0, 10) : "-" %></td>
                      <td><span class="tag tag-primary"><%= app.getAiScore() %>/100</span></td>
                      <td>
                        <span class="badge badge-<%= st.toLowerCase() %>"><%= SecurityUtil.h(st.replace("_", " ")) %></span>
                        <% if (app.getRecruiterNotes() != null && !app.getRecruiterNotes().isBlank()) { %>
                          <div style="font-size: 12px; color: var(--text-muted); margin-top: 4px;">Note: <%= SecurityUtil.h(app.getRecruiterNotes()) %></div>
                        <% } %>
                      </td>
                      <td>
                        <% if (canWithdraw) { %>
                          <form action="<%= ctx %>/seeker/withdraw" method="POST" style="display: inline;" onsubmit="return confirm('Withdraw your application for this opening?');">
                            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                            <input type="hidden" name="applicationId" value="<%= app.getId() %>">
                            <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">Withdraw</button>
                          </form>
                        <% } else { %>
                          <span style="font-size: 12px; color: var(--text-light);">-</span>
                        <% } %>
                      </td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">No applications match the selected view. <a href="<%= ctx %>/jobs/browse">Browse Jobs</a></div>
          <% } %>
        </div>

        <!-- Scheduled Interviews -->
        <div class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            📅 Scheduled Interviews
          </h3>
          <% if (!interviews.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 12px;">
              <% for (Interview iv : interviews) { %>
                <div style="padding: 14px 16px; background: var(--bg-subtle); border-radius: var(--radius-md); display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px;">
                  <div>
                    <h4 style="font-size: 15px;"><%= SecurityUtil.h(iv.getJobTitle()) %> — <%= SecurityUtil.h(iv.getCompanyName()) %></h4>
                    <p style="font-size: 13px; color: var(--text-muted);">
                      When: <strong><%= iv.getScheduledAt() %></strong> &bull; Mode: <%= SecurityUtil.h(iv.getMode()) %>
                      <% if (iv.getMeetingLink() != null && !iv.getMeetingLink().isEmpty()) { %>
                        &bull; <a href="<%= SecurityUtil.h(iv.getMeetingLink()) %>" target="_blank" rel="noopener">Join Link</a>
                      <% } %>
                    </p>
                    <% if (iv.getNotes() != null && !iv.getNotes().isEmpty()) { %>
                      <p style="font-size: 12.5px; color: var(--text-muted); margin-top: 4px;"><%= SecurityUtil.h(iv.getNotes()) %></p>
                    <% } %>
                  </div>
                  <span class="badge badge-interview_scheduled"><%= SecurityUtil.h(iv.getStatus()) %></span>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No interviews scheduled yet. Keep applying and checking your ATS score!</div>
          <% } %>
        </div>

        <!-- Notifications -->
        <div id="notifications" class="card">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">🔔 Recruiter &amp; Campus Notifications (<%= unreadCount %> unread)</h3>
            <% if (unreadCount > 0) { %>
              <form action="<%= ctx %>/seeker/notifications/read" method="POST">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <button type="submit" class="btn btn-outline btn-sm">Mark All Read</button>
              </form>
            <% } %>
          </div>

          <% if (!notifications.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 10px;">
              <% for(Notification n : notifications) { %>
                <div style="padding: 12px 16px; background: var(--bg-subtle); border-left: 3px solid <%= n.isRead() ? "var(--border-color)" : "var(--primary)" %>; border-radius: var(--radius-md); display: flex; justify-content: space-between; align-items: center; gap: 12px;">
                  <div>
                    <h5 style="font-size: 14.5px; margin-bottom: 2px;"><%= SecurityUtil.h(n.getTitle()) %></h5>
                    <p style="font-size: 13px; color: var(--text-muted);"><%= SecurityUtil.h(n.getMessage()) %></p>
                  </div>
                  <div style="display: flex; align-items: center; gap: 10px;">
                    <% if (!n.isRead()) { %>
                      <form action="<%= ctx %>/seeker/notification/read" method="POST" style="margin: 0;">
                        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                        <input type="hidden" name="id" value="<%= n.getId() %>">
                        <button type="submit" class="btn btn-outline btn-sm">Mark Read</button>
                      </form>
                    <% } %>
                    <span style="font-size: 12px; color: var(--text-light); white-space: nowrap;"><%= n.getCreatedAt() != null ? n.getCreatedAt().toString().substring(0, 10) : "" %></span>
                  </div>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No notifications yet.</div>
          <% } %>
        </div>

      </main>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
