<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.JobService, com.careerconnect.service.CandidateService, com.careerconnect.service.AiCareerService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.List"%>
<%
    String ctx = request.getContextPath();
    Job job = (Job) request.getAttribute("job");
    if (job == null) {
        String idStr = request.getParameter("id");
        if (idStr != null) {
            try {
                job = new JobService().getJobById(Integer.parseInt(idStr));
            } catch (Exception ignored) {}
        }
    }

    User user = (User) session.getAttribute("user");
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);

    CandidateService candidateService = new CandidateService();
    AiCareerService aiCareerService = new AiCareerService();

    boolean alreadyApplied = false;
    boolean isSaved = false;
    int matchPct = 0;
    List<Resume> userResumes = null;
    if (user != null && job != null && "JOB_SEEKER".equals(user.getRole())) {
        alreadyApplied = candidateService.hasApplied(user.getId(), job.getId());
        isSaved = candidateService.isJobSaved(user.getId(), job.getId());
        matchPct = aiCareerService.calculateJobMatchScore(user.getId(), job);
        userResumes = candidateService.getResumes(user.getId());
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title><%= (job != null) ? SecurityUtil.h(job.getTitle()) : "Job Details" %> - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <% if (job != null) { %>
    <div class="container" style="max-width: 920px; margin: 36px auto;">

      <div style="margin-bottom: 16px;">
        <a href="<%= ctx %>/jobs/browse" style="font-size: 14px; font-weight: 500;">&larr; Back to Browse Jobs</a>
      </div>

      <div class="card" style="padding: 34px; margin-bottom: 32px;">
        <div style="display: flex; justify-content: space-between; align-items: flex-start; flex-wrap: wrap; gap: 20px; margin-bottom: 22px;">
          <div style="display: flex; gap: 18px; align-items: center;">
            <div style="width: 64px; height: 64px; font-size: 26px; border-radius: 16px; background: var(--primary-light); color: var(--primary); display: flex; align-items: center; justify-content: center; font-weight: 800;">
              <%= (job.getCompanyName() != null && !job.getCompanyName().isEmpty()) ? SecurityUtil.h(job.getCompanyName().substring(0,1)) : "C" %>
            </div>
            <div>
              <h1 style="font-size: 27px; margin-bottom: 4px;"><%= SecurityUtil.h(job.getTitle()) %></h1>
              <p style="color: var(--text-muted); font-size: 15px;"><%= SecurityUtil.h(job.getCompanyName()) %> &bull; <%= SecurityUtil.h(job.getLocation()) %></p>
            </div>
          </div>

          <div style="display: flex; gap: 10px; align-items: center; flex-wrap: wrap;">
            <% if (user != null && "JOB_SEEKER".equals(user.getRole())) { %>
              <form action="<%= ctx %>/seeker/<%= isSaved ? "unsave-job" : "save-job" %>" method="POST" style="display: inline;">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <input type="hidden" name="jobId" value="<%= job.getId() %>">
                <input type="hidden" name="redirect" value="<%= ctx %>/jobs/detail?id=<%= job.getId() %>">
                <button type="submit" class="btn btn-outline"><%= isSaved ? "🔖 Saved" : "🔖 Save Job" %></button>
              </form>
              <a href="<%= ctx %>/skill-gap.jsp?jobId=<%= job.getId() %>" class="btn btn-outline">📊 Check Skill Gap</a>
            <% } %>

            <% if (!"ACTIVE".equalsIgnoreCase(job.getStatus())) { %>
              <span class="badge badge-closed">Opening <%= SecurityUtil.h(job.getStatus()) %></span>
            <% } else if (alreadyApplied) { %>
              <span class="badge badge-accepted" style="padding: 10px 16px; font-size: 13px;">✔ Already Applied</span>
            <% } else if (user == null || "JOB_SEEKER".equals(user.getRole())) { %>
              <button onclick="openModal('applyModal')" class="btn btn-primary btn-lg">🚀 Apply Now</button>
            <% } %>
          </div>
        </div>

        <div class="job-tags" style="margin-bottom: 22px;">
          <span class="tag tag-primary"><%= SecurityUtil.h(job.getCategoryName()) %></span>
          <span class="tag"><%= SecurityUtil.h(job.getJobType()) %></span>
          <span class="tag tag-success"><%= SecurityUtil.h(job.getSalaryRange()) %></span>
          <span class="tag"><%= SecurityUtil.h(job.getExperienceLevel()) %></span>
          <span class="tag"><%= job.getApplicantCount() %> Applicants</span>
          <% if (user != null && "JOB_SEEKER".equals(user.getRole())) { %>
            <span class="tag tag-primary">🎯 Your Profile Match: <%= matchPct %>%</span>
          <% } %>
        </div>

        <% if (job.getSkillsCsv() != null && !job.getSkillsCsv().isBlank()) { %>
          <div style="margin-bottom: 20px;">
            <strong style="font-size: 13.5px; color: var(--text-muted); display: block; margin-bottom: 8px;">Required Technical Skills:</strong>
            <div style="display: flex; flex-wrap: wrap; gap: 6px;">
              <% for (String sk : job.getSkillsCsv().split(",")) { if (!sk.trim().isEmpty()) { %>
                <span class="tag tag-primary"><%= SecurityUtil.h(sk.trim()) %></span>
              <% } } %>
            </div>
          </div>
        <% } %>

        <div style="border-top: 1px solid var(--border-color); padding-top: 22px;">
          <h3 style="font-size: 19px; margin-bottom: 10px;">Job Role Overview</h3>
          <p style="font-size: 15px; color: var(--text-main); white-space: pre-line; margin-bottom: 22px; line-height: 1.7;"><%= SecurityUtil.h(job.getDescription()) %></p>

          <h3 style="font-size: 19px; margin-bottom: 10px;">Requirements &amp; Key Qualifications</h3>
          <p style="font-size: 15px; color: var(--text-main); white-space: pre-line; line-height: 1.7;"><%= SecurityUtil.h(job.getRequirements()) %></p>
        </div>
      </div>

    </div>

    <!-- Apply Modal Dialog -->
    <div id="applyModal" class="modal-overlay">
      <div class="modal">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
          <h3 style="font-size: 20px;">Apply for <%= SecurityUtil.h(job.getTitle()) %></h3>
          <button onclick="closeModal('applyModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
        </div>

        <% if (user == null) { %>
          <div style="text-align: center; padding: 20px;">
            <p style="margin-bottom: 20px; font-size: 15px; color: var(--text-muted);">Please log in or register as a candidate to apply.</p>
            <div style="display: flex; gap: 12px; justify-content: center;">
              <a href="<%= ctx %>/login.jsp" class="btn btn-primary">Log In to Apply</a>
              <a href="<%= ctx %>/register.jsp" class="btn btn-outline">Register Account</a>
            </div>
          </div>
        <% } else { %>
          <form action="<%= ctx %>/seeker/apply" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <input type="hidden" name="jobId" value="<%= job.getId() %>">

            <div class="form-group">
              <label class="form-label">Candidate Name</label>
              <input type="text" class="form-control" value="<%= SecurityUtil.h(user.getName()) %>" readonly>
            </div>

            <div class="form-group">
              <label class="form-label">Select Resume PDF</label>
              <select name="resumePath" class="form-control">
                <% if (userResumes != null && !userResumes.isEmpty()) {
                    for (Resume r : userResumes) { %>
                      <option value="<%= SecurityUtil.h(r.getFileName()) %>"><%= SecurityUtil.h(r.getFileName()) %> (ATS <%= r.getAiScore() %>%)</option>
                <%  }
                   } else { %>
                  <option value="<%= SecurityUtil.h(user.getName().toLowerCase().replace(" ", "_")) %>_resume.pdf">
                    <%= SecurityUtil.h(user.getName().toLowerCase().replace(" ", "_")) %>_resume.pdf
                  </option>
                <% } %>
              </select>
              <small style="color: var(--text-muted); font-size: 12px;">Upload a new PDF anytime in <a href="<%= ctx %>/profile.jsp#resume">Profile &amp; Resume</a></small>
            </div>

            <div class="form-group">
              <label class="form-label">Cover Letter / Note to Recruiter</label>
              <textarea name="coverLetter" class="form-control" rows="4" placeholder="Briefly explain why your skills and projects fit this role..." required></textarea>
            </div>

            <div style="display: flex; gap: 12px; justify-content: flex-end;">
              <button type="button" onclick="closeModal('applyModal')" class="btn btn-outline">Cancel</button>
              <button type="submit" class="btn btn-primary">Submit Application</button>
            </div>
          </form>
        <% } %>
      </div>
    </div>
  <% } else { %>
    <div class="container empty-state" style="padding: 80px 20px;">
      <h2>Job Opening Not Found</h2>
      <a href="<%= ctx %>/jobs/browse" class="btn btn-primary" style="margin-top: 16px;">Browse All Jobs</a>
    </div>
  <% } %>

  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
