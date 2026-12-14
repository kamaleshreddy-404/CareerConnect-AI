<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.CandidateService, com.careerconnect.service.AiCareerService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.List"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    CandidateService candidateService = new CandidateService();
    AiCareerService aiCareerService = new AiCareerService();

    List<Application> myApps = candidateService.getApplications(user.getId());
    List<Notification> notifications = candidateService.getNotifications(user.getId());
    List<SavedJob> savedJobs = candidateService.getSavedJobs(user.getId());
    List<Interview> interviews = candidateService.getInterviews(user.getId());
    List<JobRecommendation> topRecs = aiCareerService.getPersonalizedRecommendations(user.getId());
    int profilePct = candidateService.calculateProfileCompletion(user.getId());
    int unreadCount = candidateService.getUnreadNotificationCount(user.getId());
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);

    int avgScore = 0;
    if (!myApps.isEmpty()) {
        int sum = 0;
        for (Application a : myApps) sum += a.getAiScore();
        avgScore = Math.round((float) sum / myApps.size());
    } else {
        Resume primary = candidateService.getPrimaryResume(user.getId());
        if (primary != null) avgScore = primary.getAiScore();
    }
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
        <div class="grid grid-4" style="margin-bottom: 28px;">
          <div class="stat-card">
            <div class="stat-icon">📄</div>
            <div>
              <div class="stat-val"><%= myApps.size() %></div>
              <div class="stat-label">Applications</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(16,185,129,0.15); color: var(--success);">✨</div>
            <div>
              <div class="stat-val"><%= avgScore %>%</div>
              <div class="stat-label">Avg Match Score</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(245,158,11,0.15); color: #d97706;">🔖</div>
            <div>
              <div class="stat-val"><%= savedJobs.size() %></div>
              <div class="stat-label">Saved Jobs</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(139,92,246,0.15); color: #7c3aed;">📅</div>
            <div>
              <div class="stat-val"><%= interviews.size() %></div>
              <div class="stat-label">Interviews</div>
            </div>
          </div>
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
            <p style="font-size: 13px; color: var(--text-muted);">Upload PDF resume, view section feedback &amp; history</p>
          </a>
          <a href="<%= ctx %>/interview-prep.jsp" class="category-card">
            <div class="category-icon">🎤</div>
            <h3>Interview Prep Hub</h3>
            <p style="font-size: 13px; color: var(--text-muted);">Java, SQL, Tech, HR &amp; Aptitude practice tracker</p>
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
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            📋 My Applications &amp; Workflow Status
          </h3>

          <% if (!myApps.isEmpty()) { %>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Job Title</th>
                    <th>Company</th>
                    <th>Applied Date</th>
                    <th>Match Score</th>
                    <th>Workflow Status</th>
                  </tr>
                </thead>
                <tbody>
                  <% for(Application app : myApps) {
                      String st = app.getStatus() != null ? app.getStatus() : "APPLIED";
                  %>
                    <tr>
                      <td style="font-weight: 600;">
                        <a href="<%= ctx %>/jobs/detail?id=<%= app.getJobId() %>"><%= SecurityUtil.h(app.getJobTitle()) %></a>
                      </td>
                      <td style="color: var(--text-muted);"><%= SecurityUtil.h(app.getCompanyName()) %></td>
                      <td><%= app.getAppliedAt() != null ? app.getAppliedAt().toString().substring(0, 10) : "-" %></td>
                      <td><span class="tag tag-primary"><%= app.getAiScore() %>/100</span></td>
                      <td><span class="badge badge-<%= st.toLowerCase() %>"><%= SecurityUtil.h(st.replace("_", " ")) %></span></td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">You haven't applied to any job openings yet. <a href="<%= ctx %>/jobs/browse">Browse Jobs</a></div>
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
                  <span style="font-size: 12px; color: var(--text-light); white-space: nowrap;"><%= n.getCreatedAt() != null ? n.getCreatedAt().toString().substring(0, 10) : "" %></span>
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
