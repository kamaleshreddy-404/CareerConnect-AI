<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    @SuppressWarnings("unchecked")
    List<SavedJob> savedJobs = (List<SavedJob>) request.getAttribute("savedJobs");
    if (savedJobs == null) savedJobs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Set<Integer> appliedJobIds = (Set<Integer>) request.getAttribute("appliedJobIds");
    if (appliedJobIds == null) appliedJobIds = Collections.emptySet();
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Saved Jobs - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>
  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px;">
          <div>
            <h1 style="font-size: 28px;">🔖 Saved Jobs</h1>
            <p style="color: var(--text-muted);">Bookmarks you saved to apply later</p>
          </div>
          <a href="<%= ctx %>/jobs/browse" class="btn btn-primary btn-sm">Browse More Jobs</a>
        </div>

        <% if (savedJobs != null && !savedJobs.isEmpty()) { %>
          <div class="grid grid-2">
            <% for (SavedJob sj : savedJobs) {
                Job j = sj.getJob();
                if (j == null) continue;
                boolean applied = appliedJobIds.contains(j.getId());
            %>
              <div class="card job-card">
                <div>
                  <div class="job-card-header">
                    <div class="company-logo"><%= SecurityUtil.h(j.getCompanyName() != null && !j.getCompanyName().isEmpty() ? j.getCompanyName().substring(0, 1) : "C") %></div>
                    <div class="job-info">
                      <h3><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></h3>
                      <div class="company-name"><%= SecurityUtil.h(j.getCompanyName()) %> &bull; <%= SecurityUtil.h(j.getLocation()) %></div>
                    </div>
                  </div>
                  <div class="job-tags">
                    <span class="tag tag-primary"><%= SecurityUtil.h(j.getCategoryName()) %></span>
                    <span class="tag"><%= SecurityUtil.h(j.getJobType()) %></span>
                    <span class="tag tag-success"><%= SecurityUtil.h(j.getSalaryRange()) %></span>
                  </div>
                </div>
                <div class="job-card-footer">
                  <form action="<%= ctx %>/seeker/unsave-job" method="POST" style="display: inline;" onsubmit="return confirm('Remove this job from Saved Jobs?');">
                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                    <input type="hidden" name="jobId" value="<%= j.getId() %>">
                    <input type="hidden" name="redirect" value="<%= ctx %>/saved-jobs.jsp?msg=job_unsaved">
                    <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">Remove</button>
                  </form>
                  <% if (applied) { %>
                    <span class="badge badge-accepted">Applied</span>
                  <% } else { %>
                    <a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>" class="btn btn-primary btn-sm">Apply Now</a>
                  <% } %>
                </div>
              </div>
            <% } %>
          </div>
        <% } else { %>
          <div class="card empty-state">
            <h3>No saved jobs yet.</h3>
            <p style="margin-top: 8px;">Bookmark openings while browsing jobs so you can quickly compare and apply.</p>
            <a href="<%= ctx %>/jobs/browse" class="btn btn-primary" style="margin-top: 14px;">Explore Jobs</a>
          </div>
        <% } %>
      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
