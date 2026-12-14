<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.JobService, com.careerconnect.service.CandidateService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    JobService jobService = new JobService();
    CandidateService candidateService = new CandidateService();

    String keyword = request.getParameter("keyword");
    String categoryStr = request.getParameter("category");
    String location = request.getParameter("location");
    String type = request.getParameter("type");
    boolean featuredOnly = "true".equalsIgnoreCase(request.getParameter("featured")) || Boolean.TRUE.equals(request.getAttribute("paramFeatured"));

    int categoryId = 0;
    if (request.getAttribute("paramCategory") instanceof Integer) {
        categoryId = (Integer) request.getAttribute("paramCategory");
    } else if (categoryStr != null && !categoryStr.trim().isEmpty()) {
        try { categoryId = Integer.parseInt(categoryStr); } catch (Exception ignored) {}
    }

    if (keyword == null) keyword = (String) request.getAttribute("paramKeyword");
    if (keyword == null) keyword = "";
    if (location == null) location = (String) request.getAttribute("paramLocation");
    if (location == null) location = "";
    if (type == null) type = (String) request.getAttribute("paramType");
    if (type == null) type = "ALL";

    @SuppressWarnings("unchecked")
    List<Job> jobs = (List<Job>) request.getAttribute("jobs");
    if (jobs == null) {
        jobs = jobService.searchJobs(keyword, categoryId, location, type, featuredOnly);
    }

    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    if (categories == null) {
        categories = jobService.getAllCategories();
    }

    User currentUser = (User) session.getAttribute("user");
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
    Set<Integer> savedJobIds = new HashSet<>();
    if (currentUser != null && "JOB_SEEKER".equals(currentUser.getRole())) {
        for (SavedJob sj : candidateService.getSavedJobs(currentUser.getId())) {
            savedJobIds.add(sj.getJobId());
        }
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Browse Jobs &amp; Placement Opportunities - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div style="margin-bottom: 28px; display: flex; justify-content: space-between; align-items: flex-end; flex-wrap: wrap; gap: 16px;">
      <div>
        <h1 style="font-size: 32px;"><%= featuredOnly ? "Featured Placement Opportunities" : "Explore Placement Opportunities" %></h1>
        <p style="color: var(--text-muted);">Search live openings by title, skill, category, location, and employment type</p>
      </div>
      <% if (currentUser != null && "JOB_SEEKER".equals(currentUser.getRole())) { %>
        <a href="<%= ctx %>/recommendations.jsp" class="btn btn-primary btn-sm">🎯 View AI Matched Jobs</a>
      <% } %>
    </div>

    <div class="dashboard-layout" style="padding: 0;">

      <!-- Filter Sidebar -->
      <aside class="sidebar">
        <h3 style="font-size: 18px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
          🔍 Filter Openings
        </h3>

        <form action="<%= ctx %>/jobs/browse" method="GET">
          <div class="form-group">
            <label class="form-label">Keyword / Skill</label>
            <input type="text" name="keyword" value="<%= SecurityUtil.h(keyword) %>" class="form-control" placeholder="e.g. Java, React, SQL...">
          </div>

          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="category" class="form-control">
              <option value="0">All Categories</option>
              <% if (categories != null) { for (Category cat : categories) { %>
                <option value="<%= cat.getId() %>" <%= (categoryId == cat.getId()) ? "selected" : "" %>><%= SecurityUtil.h(cat.getName()) %></option>
              <% } } %>
            </select>
          </div>

          <div class="form-group">
            <label class="form-label">Location</label>
            <input type="text" name="location" value="<%= SecurityUtil.h(location) %>" class="form-control" placeholder="City or Remote">
          </div>

          <div class="form-group">
            <label class="form-label">Employment Type</label>
            <select name="type" class="form-control">
              <option value="ALL" <%= "ALL".equals(type) ? "selected" : "" %>>All Types</option>
              <option value="FULL_TIME" <%= "FULL_TIME".equals(type) ? "selected" : "" %>>Full Time</option>
              <option value="INTERNSHIP" <%= "INTERNSHIP".equals(type) ? "selected" : "" %>>Internship</option>
              <option value="REMOTE" <%= "REMOTE".equals(type) ? "selected" : "" %>>Remote</option>
              <option value="CONTRACT" <%= "CONTRACT".equals(type) ? "selected" : "" %>>Contract</option>
              <option value="PART_TIME" <%= "PART_TIME".equals(type) ? "selected" : "" %>>Part Time</option>
            </select>
          </div>

          <div class="form-group" style="display: flex; align-items: center; gap: 8px;">
            <input type="checkbox" id="featuredFilter" name="featured" value="true" <%= featuredOnly ? "checked" : "" %>>
            <label for="featuredFilter" style="font-size: 13.5px; font-weight: 500;">Featured Jobs Only</label>
          </div>

          <button type="submit" class="btn btn-primary" style="width: 100%;">Apply Filters</button>
          <a href="<%= ctx %>/jobs/browse" class="btn btn-outline" style="width: 100%; margin-top: 8px;">Clear Filters</a>
        </form>
      </aside>

      <!-- Jobs Grid -->
      <main>
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
          <h3 style="font-size: 18px;"><%= (jobs != null) ? jobs.size() : 0 %> Active Jobs Found</h3>
        </div>

        <% if (jobs != null && !jobs.isEmpty()) { %>
          <div class="grid grid-2">
            <% for (Job j : jobs) { boolean isSaved = savedJobIds.contains(j.getId()); %>
              <div class="card job-card">
                <div>
                  <div class="job-card-header">
                    <div class="company-logo">
                      <%= (j.getCompanyName() != null && !j.getCompanyName().isEmpty()) ? SecurityUtil.h(j.getCompanyName().substring(0,1)) : "C" %>
                    </div>
                    <div class="job-info" style="flex: 1;">
                      <div style="display: flex; justify-content: space-between; gap: 6px; align-items: flex-start;">
                        <h3><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></h3>
                        <% if (j.isFeatured()) { %><span class="tag tag-warning">Featured</span><% } %>
                      </div>
                      <div class="company-name"><%= SecurityUtil.h(j.getCompanyName()) %> &bull; <%= SecurityUtil.h(j.getLocation()) %></div>
                    </div>
                  </div>
                  <p style="font-size: 14px; color: var(--text-muted); margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">
                    <%= SecurityUtil.h(j.getDescription()) %>
                  </p>
                  <div class="job-tags">
                    <span class="tag tag-primary"><%= SecurityUtil.h(j.getCategoryName()) %></span>
                    <span class="tag"><%= SecurityUtil.h(j.getJobType()) %></span>
                    <span class="tag tag-success"><%= j.getApplicantCount() %> Applicants</span>
                  </div>
                </div>

                <div class="job-card-footer">
                  <div class="salary"><%= SecurityUtil.h(j.getSalaryRange()) %></div>
                  <div style="display: flex; gap: 8px;">
                    <% if (currentUser != null && "JOB_SEEKER".equals(currentUser.getRole())) { %>
                      <form action="<%= ctx %>/seeker/<%= isSaved ? "unsave-job" : "save-job" %>" method="POST" style="display: inline;">
                        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                        <input type="hidden" name="jobId" value="<%= j.getId() %>">
                        <input type="hidden" name="redirect" value="<%= ctx %>/jobs/browse">
                        <button type="submit" class="btn btn-outline btn-sm"><%= isSaved ? "🔖 Saved" : "🔖 Save" %></button>
                      </form>
                    <% } %>
                    <a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>" class="btn btn-primary btn-sm">View &amp; Apply</a>
                  </div>
                </div>
              </div>
            <% } %>
          </div>
        <% } else { %>
          <div class="card empty-state">
            <h3>No jobs found matching your criteria.</h3>
            <p style="margin-top: 8px;">Try clearing filters or searching for different keywords.</p>
            <a href="<%= ctx %>/jobs/browse" class="btn btn-primary" style="margin-top: 16px;">View All Jobs</a>
          </div>
        <% } %>
      </main>

    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
