<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.JobService, com.careerconnect.service.AdminService, com.careerconnect.dao.CompanyDAO, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.List, java.util.Map"%>
<%
    String ctx = request.getContextPath();
    JobService jobService = new JobService();
    AdminService adminService = new AdminService();
    CompanyDAO companyDAO = new CompanyDAO();

    List<Job> featuredJobs = jobService.getFeaturedJobs(4);
    List<Job> latestJobs = jobService.getRecentJobs(6);
    List<Category> categories = jobService.getAllCategories();
    List<Company> companies = companyDAO.getAllCompanies();
    Map<String, Integer> stats = adminService.getPlatformStats();
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>CareerConnect AI - AI Career Guidance &amp; Placement Platform</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
  <script src="https://unpkg.com/react@17/umd/react.production.min.js" crossorigin></script>
  <script src="https://unpkg.com/react-dom@17/umd/react-dom.production.min.js" crossorigin></script>
  <script src="https://unpkg.com/@babel/standalone/babel.min.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <!-- Hero Section -->
  <header class="hero">
    <div class="container hero-content">
      <span class="tag tag-primary" style="margin-bottom: 16px; display: inline-block;">✨ AI-Powered Career Guidance &amp; Recruitment</span>
      <h1 class="hero-title">Launch Your Dream Career with <span>CareerConnect AI</span></h1>
      <p class="hero-subtitle">
        Personalized AI job matching, ATS PDF resume scoring, skill gap roadmaps, and direct enterprise placement workflows built on Java MVC &amp; MySQL.
      </p>

      <form action="<%= ctx %>/jobs/browse" method="GET" class="search-box">
        <div class="search-input-group">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748b" stroke-width="2"><circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/></svg>
          <input type="text" name="keyword" placeholder="Job title, skill (e.g. Java, React, SQL)...">
        </div>
        <div class="search-input-group">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="#64748b" stroke-width="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>
          <input type="text" name="location" placeholder="Location or Remote...">
        </div>
        <div class="search-input-group">
          <select name="category">
            <option value="0">All Categories</option>
            <% if (categories != null) { for(Category cat : categories) { %>
              <option value="<%= cat.getId() %>"><%= SecurityUtil.h(cat.getName()) %></option>
            <% } } %>
          </select>
        </div>
        <button type="submit" class="btn btn-primary btn-lg">Search Jobs</button>
      </form>

      <!-- Live Database Platform Statistics -->
      <div style="display: flex; justify-content: center; gap: 40px; margin-top: 44px; flex-wrap: wrap;">
        <div><h3 style="font-size: 28px; color: var(--primary);"><%= stats.getOrDefault("totalJobs", 0) %></h3><p style="font-size: 13.5px; color: var(--text-muted);">Live Openings</p></div>
        <div><h3 style="font-size: 28px; color: var(--primary);"><%= stats.getOrDefault("totalCompanies", 0) %></h3><p style="font-size: 13.5px; color: var(--text-muted);">Partner Companies</p></div>
        <div><h3 style="font-size: 28px; color: var(--primary);"><%= stats.getOrDefault("totalUsers", 0) %></h3><p style="font-size: 13.5px; color: var(--text-muted);">Active Candidates</p></div>
        <div><h3 style="font-size: 28px; color: var(--primary);"><%= stats.getOrDefault("totalApplications", 0) %></h3><p style="font-size: 13.5px; color: var(--text-muted);">Applications Tracked</p></div>
      </div>
    </div>
  </header>

  <main class="container" style="margin-top: 56px;">

    <!-- AI Candidate Modules Showcase -->
    <section style="margin-bottom: 56px;">
      <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 24px; flex-wrap: wrap; gap: 12px;">
        <div>
          <h2 style="font-size: 26px;">AI Career Intelligence Suite</h2>
          <p style="color: var(--text-muted);">Tools tailored for final-year placement &amp; Java full-stack interviews</p>
        </div>
      </div>
      <div class="grid grid-3">
        <a href="<%= ctx %>/career-guidance.jsp" class="category-card">
          <div class="category-icon">🧭</div>
          <h3>AI Career Guidance</h3>
          <p style="font-size: 13px; color: var(--text-muted);">Role suitability scores, recommended certifications &amp; 4-month roadmap.</p>
        </a>
        <a href="<%= ctx %>/resume-analyzer.jsp" class="category-card">
          <div class="category-icon">✨</div>
          <h3>PDF Resume ATS Analyzer</h3>
          <p style="font-size: 13px; color: var(--text-muted);">Upload PDF resume, inspect matched/missing keywords &amp; download report.</p>
        </a>
        <a href="<%= ctx %>/skill-gap.jsp" class="category-card">
          <div class="category-icon">📊</div>
          <h3>Skill Gap &amp; Interview Prep</h3>
          <p style="font-size: 13px; color: var(--text-muted);">Compare skills against jobs and practice Java, SQL, Technical &amp; HR rounds.</p>
        </a>
      </div>
    </section>

    <!-- Popular Categories -->
    <section style="margin-bottom: 56px;">
      <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 28px; flex-wrap: wrap; gap: 12px;">
        <div>
          <h2 style="font-size: 26px;">Popular Placement Categories</h2>
          <p style="color: var(--text-muted);">Explore high-demand engineering &amp; technology domains</p>
        </div>
        <a href="<%= ctx %>/jobs/browse" class="btn btn-outline">Browse All Categories</a>
      </div>

      <div class="grid grid-4">
        <% if (categories != null && !categories.isEmpty()) {
            for (int i = 0; i < Math.min(8, categories.size()); i++) {
              Category cat = categories.get(i);
        %>
          <a href="<%= ctx %>/jobs/browse?category=<%= cat.getId() %>" class="category-card">
            <div class="category-icon">💻</div>
            <h3><%= SecurityUtil.h(cat.getName()) %></h3>
            <p style="font-size: 13px; color: var(--text-muted);"><%= SecurityUtil.h(cat.getDescription()) %></p>
          </a>
        <% } } %>
      </div>
    </section>

    <!-- Featured Jobs Section -->
    <section style="margin-bottom: 56px;">
      <div style="display: flex; justify-content: space-between; align-items: flex-end; margin-bottom: 28px; flex-wrap: wrap; gap: 12px;">
        <div>
          <h2 style="font-size: 26px;">Featured Campus &amp; Entry-Level Jobs</h2>
          <p style="color: var(--text-muted);">Curated high-priority placement drives from verified employers</p>
        </div>
        <div style="display: flex; gap: 10px;">
          <a href="<%= ctx %>/jobs/browse?featured=true" class="btn btn-outline">Featured Only</a>
          <a href="<%= ctx %>/jobs/browse" class="btn btn-primary">Browse All Jobs</a>
        </div>
      </div>

      <div class="grid grid-2">
        <% if (featuredJobs != null && !featuredJobs.isEmpty()) { for(Job job : featuredJobs) { %>
          <div class="card job-card">
            <div>
              <div class="job-card-header">
                <div class="company-logo">
                  <%= (job.getCompanyName() != null && !job.getCompanyName().isEmpty()) ? SecurityUtil.h(job.getCompanyName().substring(0,1)) : "C" %>
                </div>
                <div class="job-info" style="flex: 1;">
                  <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 8px;">
                    <h3><a href="<%= ctx %>/jobs/detail?id=<%= job.getId() %>"><%= SecurityUtil.h(job.getTitle()) %></a></h3>
                    <span class="tag tag-warning">⭐ Featured</span>
                  </div>
                  <div class="company-name"><%= SecurityUtil.h(job.getCompanyName()) %> &bull; <%= SecurityUtil.h(job.getLocation()) %></div>
                </div>
              </div>
              <p style="font-size: 14px; color: var(--text-muted); display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;">
                <%= SecurityUtil.h(job.getDescription()) %>
              </p>
              <div class="job-tags">
                <span class="tag tag-primary"><%= SecurityUtil.h(job.getCategoryName()) %></span>
                <span class="tag"><%= SecurityUtil.h(job.getJobType()) %></span>
                <span class="tag tag-success"><%= SecurityUtil.h(job.getExperienceLevel()) %></span>
              </div>
            </div>

            <div class="job-card-footer">
              <div class="salary"><%= SecurityUtil.h(job.getSalaryRange()) %></div>
              <a href="<%= ctx %>/jobs/detail?id=<%= job.getId() %>" class="btn btn-outline btn-sm">View &amp; Apply</a>
            </div>
          </div>
        <% } } else { %>
          <div class="card empty-state">No active featured openings available right now.</div>
        <% } %>
      </div>
    </section>

    <!-- Top Hiring Partners -->
    <section style="margin-bottom: 56px;">
      <h2 style="font-size: 26px; text-align: center; margin-bottom: 10px;">Top Hiring Partners</h2>
      <p style="text-align: center; color: var(--text-muted); margin-bottom: 32px;">Leading enterprise software &amp; AI companies recruiting via CareerConnect AI</p>

      <div class="grid grid-3">
        <% if (companies != null) { for(Company comp : companies) { %>
          <div class="partner-card">
            <div class="partner-logo">
              <%= (comp.getName() != null && !comp.getName().isEmpty()) ? SecurityUtil.h(comp.getName().substring(0,1)) : "C" %>
            </div>
            <h3 style="font-size: 18px; margin-bottom: 4px;"><%= SecurityUtil.h(comp.getName()) %></h3>
            <p style="font-size: 13px; color: var(--text-muted); margin-bottom: 16px;"><%= SecurityUtil.h(comp.getIndustry()) %> &bull; <%= SecurityUtil.h(comp.getLocation()) %></p>
            <a href="<%= ctx %>/jobs/browse?keyword=<%= java.net.URLEncoder.encode(comp.getName(), "UTF-8") %>" class="btn btn-outline btn-sm">View Openings</a>
          </div>
        <% } } %>
      </div>
    </section>

    <!-- React AI Resume Match Widget -->
    <section style="margin-bottom: 56px;">
      <div id="ai-resume-root"></div>
    </section>

    <!-- Contact & Feedback Section -->
    <section id="contact" style="margin-bottom: 40px;">
      <div class="card" style="max-width: 760px; margin: 0 auto;">
        <h2 style="font-size: 24px; margin-bottom: 8px;">Contact &amp; Platform Feedback</h2>
        <p style="color: var(--text-muted); font-size: 14px; margin-bottom: 20px;">Questions about campus drives, recruiter onboarding, or feature suggestions? Send a message directly to the Admin team.</p>

        <form action="<%= ctx %>/career/contact" method="POST">
          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
          <div class="grid grid-2">
            <div class="form-group">
              <label class="form-label">Your Name</label>
              <input type="text" name="name" class="form-control" placeholder="Alex Johnson" required>
            </div>
            <div class="form-group">
              <label class="form-label">Email Address</label>
              <input type="email" name="email" class="form-control" placeholder="alex.student@college.edu" required>
            </div>
          </div>
          <div class="form-group">
            <label class="form-label">Subject</label>
            <input type="text" name="subject" class="form-control" placeholder="Feature Feedback / Support Inquiry" required>
          </div>
          <div class="form-group">
            <label class="form-label">Message</label>
            <textarea name="message" class="form-control" rows="3" placeholder="Share your thoughts or questions..." required></textarea>
          </div>
          <button type="submit" class="btn btn-primary">Send Feedback</button>
        </form>
      </div>
    </section>

  </main>

  <jsp:include page="/includes/footer.jsp" />

  <script type="text/babel" src="<%= ctx %>/js/components.js"></script>
  <script type="text/babel">
    window.addEventListener('load', () => {
      if (window.renderAIResumeAnalyzer) {
        window.renderAIResumeAnalyzer('ai-resume-root');
      }
    });
  </script>
</body>
</html>
