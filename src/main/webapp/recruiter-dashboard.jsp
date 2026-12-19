<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null || !"RECRUITER".equals(user.getRole())) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    String recStatus = (String) request.getAttribute("recruiterStatus");
    if (recStatus == null) recStatus = "PENDING";
    Company company = (Company) request.getAttribute("company");
    @SuppressWarnings("unchecked")
    List<Job> myJobs = (List<Job>) request.getAttribute("myJobs");
    if (myJobs == null) myJobs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Application> applicants = (List<Application>) request.getAttribute("applicants");
    if (applicants == null) applicants = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Interview> interviews = (List<Interview>) request.getAttribute("interviews");
    if (interviews == null) interviews = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    if (categories == null) categories = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Map<String, Object> analytics = (Map<String, Object>) request.getAttribute("analytics");
    if (analytics == null) analytics = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    Map<String, Integer> statusBreakdown = (Map<String, Integer>) analytics.get("statusBreakdown");

    List<String> workflowStatuses = Arrays.asList(
            "APPLIED", "UNDER_REVIEW", "SHORTLISTED", "INTERVIEW_SCHEDULED", "SELECTED", "ACCEPTED", "REJECTED", "OFFER_RELEASED"
    );
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Recruiter Portal - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; flex-wrap: wrap; gap: 16px;">
          <div>
            <h1 style="font-size: 28px;">Recruiter Control Center</h1>
            <p style="color: var(--text-muted);"><%= company != null ? SecurityUtil.h(company.getName()) : "Employer Portal" %> &bull; Manage jobs, screen applicants, schedule interviews &amp; track pipeline analytics</p>
          </div>
          <div style="display: flex; gap: 10px; flex-wrap: wrap;">
            <a href="<%= ctx %>/recruiter/export-applicants" class="btn btn-outline">📥 Export Applicants CSV</a>
            <button type="button" onclick="openModal('postJobModal')" class="btn btn-primary">➕ Post New Job</button>
          </div>
        </div>

        <% if (!"APPROVED".equals(recStatus)) { %>
          <div class="alert alert-warning">
            ⚠️ Your recruiter verification status is currently <strong><%= SecurityUtil.h(recStatus) %></strong>. An administrator will verify your company account shortly.
          </div>
        <% } %>

        <!-- Recruitment Analytics -->
        <div id="analytics" class="grid grid-4" style="margin-bottom: 28px;">
          <div class="stat-card">
            <div class="stat-icon">💼</div>
            <div>
              <div class="stat-val"><%= analytics.get("activeJobs") %> / <%= analytics.get("totalJobs") %></div>
              <div class="stat-label">Active / Total Jobs</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(2,132,199,0.15); color: #0284c7;">👥</div>
            <div>
              <div class="stat-val"><%= analytics.get("totalApplicants") %></div>
              <div class="stat-label">Total Applicants</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(16,185,129,0.15); color: var(--success);">🎯</div>
            <div>
              <div class="stat-val"><%= analytics.get("avgAtsScore") %>%</div>
              <div class="stat-label">Avg Candidate Match</div>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(139,92,246,0.15); color: #7c3aed;">📅</div>
            <div>
              <div class="stat-val"><%= interviews.size() %></div>
              <div class="stat-label">Interviews Scheduled</div>
            </div>
          </div>
        </div>

        <% if (statusBreakdown != null && !statusBreakdown.isEmpty()) { %>
          <div class="card" style="margin-bottom: 28px;">
            <h3 style="font-size: 17px; margin-bottom: 14px;">📈 Hiring Pipeline Breakdown</h3>
            <div style="display: flex; flex-wrap: wrap; gap: 12px;">
              <% for (Map.Entry<String, Integer> entry : statusBreakdown.entrySet()) { %>
                <div style="background: var(--bg-subtle); padding: 10px 16px; border-radius: var(--radius-md); display: flex; align-items: center; gap: 10px;">
                  <span class="badge badge-<%= entry.getKey().toLowerCase() %>"><%= SecurityUtil.h(entry.getKey().replace("_", " ")) %></span>
                  <strong style="font-size: 16px;"><%= entry.getValue() %></strong>
                </div>
              <% } %>
            </div>
          </div>
        <% } %>

        <!-- Applicants Section -->
        <div id="applicants" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">📄 Candidate Applicants Screening</h3>
            <input type="text" id="applicantFilter" oninput="filterApplicants()" class="form-control" style="max-width: 260px;" placeholder="Filter by candidate or job...">
          </div>

          <% if (applicants != null && !applicants.isEmpty()) { %>
            <div class="table-wrap">
              <table id="applicantsTable" class="data-table">
                <thead>
                  <tr>
                    <th>Candidate</th>
                    <th>Job Applied</th>
                    <th>Match Score</th>
                    <th>Resume &amp; Profile</th>
                    <th>Workflow Status</th>
                    <th>Update Workflow / Interview</th>
                  </tr>
                </thead>
                <tbody>
                  <% for(Application app : applicants) {
                      String st = app.getStatus() != null ? app.getStatus() : "APPLIED";
                  %>
                    <tr data-search="<%= SecurityUtil.h((app.getApplicantName() + " " + app.getJobTitle() + " " + st).toLowerCase()) %>">
                      <td>
                        <div style="font-weight: 600;"><%= SecurityUtil.h(app.getApplicantName()) %></div>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= SecurityUtil.h(app.getApplicantEmail()) %> &bull; <%= SecurityUtil.h(app.getApplicantPhone()) %></div>
                      </td>
                      <td style="font-weight: 500;">
                        <%= SecurityUtil.h(app.getJobTitle()) %>
                        <% if (app.getCoverLetter() != null && !app.getCoverLetter().isBlank()) { %>
                          <details style="margin-top: 4px; font-size: 12px; color: var(--text-muted);">
                            <summary style="cursor: pointer; color: var(--primary);">Cover Letter</summary>
                            <p style="margin-top: 4px; font-weight: 400;"><%= SecurityUtil.h(app.getCoverLetter()) %></p>
                          </details>
                        <% } %>
                      </td>
                      <td><span class="tag tag-primary"><%= app.getAiScore() %>/100</span></td>
                      <td>
                        <div style="display: flex; gap: 6px; flex-wrap: wrap;">
                          <button type="button" onclick="viewCandidateProfile(<%= app.getUserId() %>)" class="btn btn-outline btn-sm">👤 Profile</button>
                          <% if (app.getResumePath() != null && !app.getResumePath().isEmpty()) { %>
                            <a href="<%= ctx %>/download-resume?file=<%= java.net.URLEncoder.encode(app.getResumePath(), "UTF-8") %>" target="_blank" class="btn btn-outline btn-sm">📥 PDF</a>
                          <% } %>
                        </div>
                      </td>
                      <td>
                        <span class="badge badge-<%= st.toLowerCase() %>"><%= SecurityUtil.h(st.replace("_", " ")) %></span>
                      </td>
                      <td>
                        <div style="display: flex; flex-direction: column; gap: 6px;">
                          <form action="<%= ctx %>/recruiter/update-application" method="POST" style="display: flex; gap: 6px; align-items: center;">
                            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                            <input type="hidden" name="applicationId" value="<%= app.getId() %>">
                            <select name="status" class="form-control" style="padding: 5px 8px; font-size: 12.5px; min-width: 155px;">
                              <% for (String wf : workflowStatuses) { %>
                                <option value="<%= wf %>" <%= wf.equals(st) ? "selected" : "" %>><%= wf.replace("_", " ") %></option>
                              <% } %>
                            </select>
                            <button type="submit" class="btn btn-primary btn-sm">Save</button>
                          </form>
                          <button type="button" onclick="openScheduleModal(<%= app.getId() %>, '<%= SecurityUtil.h(app.getApplicantName()) %>')" class="btn btn-outline btn-sm">📅 Schedule Interview</button>
                        </div>
                      </td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">No applications received yet.</div>
          <% } %>
        </div>

        <!-- Interviews & Feedback Section -->
        <div id="interviews" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            📅 Interviews &amp; Evaluation Feedback
          </h3>
          <% if (interviews != null && !interviews.isEmpty()) { %>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Candidate</th>
                    <th>Role</th>
                    <th>Scheduled Time</th>
                    <th>Mode</th>
                    <th>Status / Feedback</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  <% for (Interview iv : interviews) { %>
                    <tr>
                      <td>
                        <strong><%= SecurityUtil.h(iv.getCandidateName()) %></strong>
                        <div style="font-size: 12px; color: var(--text-muted);"><%= SecurityUtil.h(iv.getCandidateEmail()) %></div>
                      </td>
                      <td><%= SecurityUtil.h(iv.getJobTitle()) %></td>
                      <td><%= iv.getScheduledAt() %></td>
                      <td><span class="tag"><%= SecurityUtil.h(iv.getMode()) %></span></td>
                      <td>
                        <span class="badge badge-interview_scheduled"><%= SecurityUtil.h(iv.getStatus()) %></span>
                        <% if (iv.getFeedbackSummary() != null) { %>
                          <div style="font-size: 12px; color: var(--success); margin-top: 4px;"><%= SecurityUtil.h(iv.getFeedbackSummary()) %></div>
                        <% } %>
                      </td>
                      <td style="display: flex; gap: 6px; flex-wrap: wrap;">
                        <button type="button" onclick="openFeedbackModal(<%= iv.getId() %>, '<%= SecurityUtil.h(iv.getCandidateName()) %>')" class="btn btn-outline btn-sm">📝 Feedback</button>
                        <% if (!"CANCELLED".equalsIgnoreCase(iv.getStatus())) { %>
                          <form action="<%= ctx %>/recruiter/interview-status" method="POST" style="display: inline;" onsubmit="return confirm('Cancel this scheduled interview?');">
                            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                            <input type="hidden" name="interviewId" value="<%= iv.getId() %>">
                            <input type="hidden" name="status" value="CANCELLED">
                            <button type="submit" class="btn btn-danger btn-sm">Cancel</button>
                          </form>
                        <% } %>
                      </td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">No interviews scheduled yet. Schedule one from the Applicants table above!</div>
          <% } %>
        </div>

        <!-- Job Postings Management -->
        <div id="postings" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            💼 Manage Job Postings
          </h3>

          <% if (myJobs != null && !myJobs.isEmpty()) { %>
            <div class="grid grid-2">
              <% for(Job job : myJobs) { %>
                <div class="card job-card" style="background: var(--bg-subtle);">
                  <div>
                    <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 8px; margin-bottom: 10px;">
                      <h4 style="font-size: 16.5px;"><%= SecurityUtil.h(job.getTitle()) %></h4>
                      <span class="badge badge-<%= "ACTIVE".equals(job.getStatus()) ? "accepted" : "closed" %>"><%= SecurityUtil.h(job.getStatus()) %></span>
                    </div>
                    <p style="font-size: 13px; color: var(--text-muted); margin-bottom: 10px;"><%= SecurityUtil.h(job.getLocation()) %> &bull; <%= SecurityUtil.h(job.getSalaryRange()) %> &bull; <%= SecurityUtil.h(job.getJobType()) %></p>
                    <p style="font-size: 12.5px; color: var(--text-muted); margin-bottom: 12px;"><strong><%= job.getApplicantCount() %> Applicants</strong></p>
                  </div>

                  <div class="job-card-footer">
                    <button type="button" class="btn btn-outline btn-sm"
                      onclick="openEditJobModal(this)"
                      data-id="<%= job.getId() %>"
                      data-title="<%= SecurityUtil.h(job.getTitle()) %>"
                      data-cat="<%= job.getCategoryId() %>"
                      data-type="<%= SecurityUtil.h(job.getJobType()) %>"
                      data-loc="<%= SecurityUtil.h(job.getLocation()) %>"
                      data-sal="<%= SecurityUtil.h(job.getSalaryRange()) %>"
                      data-exp="<%= SecurityUtil.h(job.getExperienceLevel()) %>"
                      data-skills="<%= SecurityUtil.h(job.getSkillsCsv()) %>"
                      data-deadline="<%= SecurityUtil.h(job.getDeadline()) %>"
                      data-desc="<%= SecurityUtil.h(job.getDescription()) %>"
                      data-req="<%= SecurityUtil.h(job.getRequirements()) %>"
                      data-featured="<%= job.isFeatured() %>">✏️ Edit</button>

                    <form action="<%= ctx %>/jobs/status" method="POST" style="display: inline;" onsubmit="<%= "ACTIVE".equals(job.getStatus()) ? "return confirm('Close this job posting? Candidates will no longer be able to apply.');" : "return true;" %>">
                      <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                      <input type="hidden" name="jobId" value="<%= job.getId() %>">
                      <input type="hidden" name="status" value="<%= "ACTIVE".equals(job.getStatus()) ? "CLOSED" : "ACTIVE" %>">
                      <button type="submit" class="btn btn-outline btn-sm">
                        <%= "ACTIVE".equals(job.getStatus()) ? "🔒 Close" : "🔓 Reopen" %>
                      </button>
                    </form>

                    <form action="<%= ctx %>/jobs/delete" method="POST" style="display: inline;" onsubmit="return confirm('Delete this job posting?');">
                      <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                      <input type="hidden" name="jobId" value="<%= job.getId() %>">
                      <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                    </form>
                  </div>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No jobs posted yet. Click "Post New Job" to create one.</div>
          <% } %>
        </div>

        <!-- Company Profile Management -->
        <div id="company" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 12px; border-bottom: 1px solid var(--border-color);">
            🏢 Company Profile Management
          </h3>
          <% if (company != null) { %>
            <form action="<%= ctx %>/recruiter/company/update" method="POST">
              <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
              <div class="grid grid-2">
                <div class="form-group">
                  <label class="form-label">Company Name</label>
                  <input type="text" name="name" value="<%= SecurityUtil.h(company.getName()) %>" class="form-control" required>
                </div>
                <div class="form-group">
                  <label class="form-label">Website</label>
                  <input type="url" name="website" value="<%= SecurityUtil.h(company.getWebsite()) %>" class="form-control">
                </div>
              </div>
              <div class="grid grid-2">
                <div class="form-group">
                  <label class="form-label">Industry</label>
                  <input type="text" name="industry" value="<%= SecurityUtil.h(company.getIndustry()) %>" class="form-control">
                </div>
                <div class="form-group">
                  <label class="form-label">Headquarters / Location</label>
                  <input type="text" name="location" value="<%= SecurityUtil.h(company.getLocation()) %>" class="form-control">
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">Company Logo Filename</label>
                <input type="text" name="logo" value="<%= SecurityUtil.h(company.getLogo()) %>" class="form-control" placeholder="e.g. techcorp_logo.png">
              </div>
              <div class="form-group">
                <label class="form-label">Company Description</label>
                <textarea name="description" class="form-control" rows="3"><%= SecurityUtil.h(company.getDescription()) %></textarea>
              </div>
              <button type="submit" class="btn btn-primary">Save Company Profile</button>
            </form>
          <% } else { %>
            <div class="empty-state">Company profile record not linked yet. Contact Platform Admin.</div>
          <% } %>
        </div>

        <!-- Account Security & Change Password -->
        <div id="security" class="card">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🔐 Recruiter Security &amp; Change Password
          </h3>
          <form action="<%= ctx %>/auth/change-password" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-3">
              <div class="form-group">
                <label class="form-label">Current Password</label>
                <div class="password-wrap">
                  <input type="password" id="recCurPwd" name="currentPassword" autocomplete="current-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('recCurPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">New Strong Password</label>
                <div class="password-wrap">
                  <input type="password" id="recNewPwd" name="newPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="8+ chars (Aa1!)" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('recNewPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">Confirm New Password</label>
                <div class="password-wrap">
                  <input type="password" id="recConfNewPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('recConfNewPwd', this)">Show</button>
                </div>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Update Recruiter Password</button>
          </form>
        </div>

      </main>
    </div>
  </div>

  <!-- Create Job Modal -->
  <div id="postJobModal" class="modal-overlay">
    <div class="modal" style="max-width: 680px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Post New Placement Opening</h3>
        <button onclick="closeModal('postJobModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/jobs/create" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="form-group"><label class="form-label">Job Title</label><input type="text" name="title" class="form-control" required></div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="categoryId" class="form-control" required>
              <% if (categories != null) { for(Category c : categories) { %><option value="<%= c.getId() %>"><%= SecurityUtil.h(c.getName()) %></option><% } } %>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Job Type</label>
            <select name="jobType" class="form-control" required>
              <option value="FULL_TIME">Full Time</option>
              <option value="INTERNSHIP">Internship</option>
              <option value="REMOTE">Remote</option>
              <option value="CONTRACT">Contract</option>
              <option value="PART_TIME">Part Time</option>
            </select>
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Location</label><input type="text" name="location" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Salary Package</label><input type="text" name="salaryRange" class="form-control" placeholder="₹8,00,000 - ₹12,00,000 LPA" required></div>
        </div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Experience Level</label><input type="text" name="experienceLevel" class="form-control" placeholder="Entry Level (Freshers)" required></div>
          <div class="form-group"><label class="form-label">Application Deadline</label><input type="date" name="deadline" class="form-control"></div>
        </div>
        <div class="form-group"><label class="form-label">Required Skills (comma-separated)</label><input type="text" name="skillsCsv" class="form-control" placeholder="Java, Spring Boot, MySQL, React"></div>
        <div class="form-group"><label class="form-label">Job Description</label><textarea name="description" class="form-control" rows="3" required></textarea></div>
        <div class="form-group"><label class="form-label">Requirements &amp; Eligibility</label><textarea name="requirements" class="form-control" rows="3" required></textarea></div>
        <div class="form-group" style="display:flex;align-items:center;gap:8px;"><input type="checkbox" name="featured" id="postFeat"><label for="postFeat">Mark as Featured Placement Drive</label></div>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('postJobModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Publish Opening</button>
        </div>
      </form>
    </div>
  </div>

  <!-- Edit Job Modal -->
  <div id="editJobModal" class="modal-overlay">
    <div class="modal" style="max-width: 680px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Edit Job Posting</h3>
        <button onclick="closeModal('editJobModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/jobs/edit" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <input type="hidden" name="jobId" id="editJobId">
        <div class="form-group"><label class="form-label">Job Title</label><input type="text" name="title" id="editJobTitle" class="form-control" required></div>
        <div class="grid grid-2">
          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="categoryId" id="editJobCat" class="form-control" required>
              <% if (categories != null) { for(Category c : categories) { %><option value="<%= c.getId() %>"><%= SecurityUtil.h(c.getName()) %></option><% } } %>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Job Type</label>
            <select name="jobType" id="editJobType" class="form-control" required>
              <option value="FULL_TIME">Full Time</option>
              <option value="INTERNSHIP">Internship</option>
              <option value="REMOTE">Remote</option>
              <option value="CONTRACT">Contract</option>
              <option value="PART_TIME">Part Time</option>
            </select>
          </div>
        </div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Location</label><input type="text" name="location" id="editJobLoc" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Salary Package</label><input type="text" name="salaryRange" id="editJobSal" class="form-control" required></div>
        </div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Experience Level</label><input type="text" name="experienceLevel" id="editJobExp" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Application Deadline</label><input type="date" name="deadline" id="editJobDeadline" class="form-control"></div>
        </div>
        <div class="form-group"><label class="form-label">Required Skills</label><input type="text" name="skillsCsv" id="editJobSkills" class="form-control"></div>
        <div class="form-group"><label class="form-label">Job Description</label><textarea name="description" id="editJobDesc" class="form-control" rows="3" required></textarea></div>
        <div class="form-group"><label class="form-label">Requirements</label><textarea name="requirements" id="editJobReq" class="form-control" rows="3" required></textarea></div>
        <div class="form-group" style="display:flex;align-items:center;gap:8px;"><input type="checkbox" name="featured" id="editJobFeat"><label for="editJobFeat">Featured Job</label></div>
        <div style="display: flex; gap: 12px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('editJobModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Save Changes</button>
        </div>
      </form>
    </div>
  </div>

  <!-- Schedule Interview Modal -->
  <div id="scheduleModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Schedule Interview — <span id="schedCandName"></span></h3>
        <button onclick="closeModal('scheduleModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/recruiter/schedule-interview" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <input type="hidden" name="applicationId" id="schedAppId">
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Date &amp; Time</label><input type="datetime-local" name="scheduledAt" class="form-control" required></div>
          <div class="form-group">
            <label class="form-label">Mode</label>
            <select name="mode" class="form-control"><option value="VIDEO">Video Call</option><option value="IN_PERSON">In-Person</option><option value="PHONE">Phone Screen</option></select>
          </div>
        </div>
        <div class="form-group"><label class="form-label">Meeting Link</label><input type="url" name="meetingLink" class="form-control" placeholder="https://meet.careerconnect.ai/round1"></div>
        <div class="form-group"><label class="form-label">Location / Room</label><input type="text" name="location" class="form-control" placeholder="Online or Campus Placement Room 2"></div>
        <div class="form-group"><label class="form-label">Interview Instructions</label><textarea name="notes" class="form-control" rows="2"></textarea></div>
        <div style="display: flex; gap: 10px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('scheduleModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Confirm Schedule</button>
        </div>
      </form>
    </div>
  </div>

  <!-- Interview Feedback Modal -->
  <div id="feedbackModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Interview Feedback — <span id="fbCandName"></span></h3>
        <button onclick="closeModal('feedbackModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/recruiter/interview-feedback" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <input type="hidden" name="interviewId" id="fbInterviewId">
        <div class="grid grid-3">
          <div class="form-group"><label class="form-label">Overall Rating (1-5)</label><input type="number" name="rating" min="1" max="5" value="4" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Tech Score (0-100)</label><input type="number" name="technicalScore" min="0" max="100" value="85" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Comm Score (0-100)</label><input type="number" name="communicationScore" min="0" max="100" value="88" class="form-control" required></div>
        </div>
        <div class="form-group">
          <label class="form-label">Recommendation</label>
          <select name="recommendation" class="form-control">
            <option value="STRONG_HIRE">Strong Hire</option>
            <option value="HIRE" selected>Hire</option>
            <option value="HOLD">Hold</option>
            <option value="NO_HIRE">No Hire</option>
          </select>
        </div>
        <div class="form-group"><label class="form-label">Detailed Feedback Notes</label><textarea name="feedbackText" class="form-control" rows="3" required></textarea></div>
        <div style="display: flex; gap: 10px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('feedbackModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Save Evaluation</button>
        </div>
      </form>
    </div>
  </div>

  <!-- Candidate Full Profile View Modal -->
  <div id="candProfileModal" class="modal-overlay">
    <div class="modal" style="max-width: 680px;">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h3>Candidate Full Profile</h3>
        <button onclick="closeModal('candProfileModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <div id="candProfileBody">Loading candidate details...</div>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />

  <script>
    function filterApplicants() {
      const q = document.getElementById('applicantFilter').value.toLowerCase().trim();
      document.querySelectorAll('#applicantsTable tbody tr').forEach(tr => {
        tr.style.display = !q || tr.getAttribute('data-search').includes(q) ? '' : 'none';
      });
    }

    function openEditJobModal(btn) {
      document.getElementById('editJobId').value = btn.getAttribute('data-id');
      document.getElementById('editJobTitle').value = btn.getAttribute('data-title');
      document.getElementById('editJobCat').value = btn.getAttribute('data-cat');
      document.getElementById('editJobType').value = btn.getAttribute('data-type');
      document.getElementById('editJobLoc').value = btn.getAttribute('data-loc');
      document.getElementById('editJobSal').value = btn.getAttribute('data-sal');
      document.getElementById('editJobExp').value = btn.getAttribute('data-exp');
      document.getElementById('editJobDeadline').value = btn.getAttribute('data-deadline') || '';
      document.getElementById('editJobSkills').value = btn.getAttribute('data-skills') || '';
      document.getElementById('editJobDesc').value = btn.getAttribute('data-desc');
      document.getElementById('editJobReq').value = btn.getAttribute('data-req');
      document.getElementById('editJobFeat').checked = btn.getAttribute('data-featured') === 'true';
      openModal('editJobModal');
    }

    function openScheduleModal(appId, name) {
      document.getElementById('schedAppId').value = appId;
      document.getElementById('schedCandName').textContent = name;
      openModal('scheduleModal');
    }

    function openFeedbackModal(ivId, name) {
      document.getElementById('fbInterviewId').value = ivId;
      document.getElementById('fbCandName').textContent = name;
      openModal('feedbackModal');
    }

    function viewCandidateProfile(userId) {
      const body = document.getElementById('candProfileBody');
      body.textContent = 'Loading candidate profile...';
      openModal('candProfileModal');
      fetch('<%= ctx %>/recruiter/candidate-profile?userId=' + userId)
        .then(r => r.json())
        .then(data => {
          const u = data.user || {};
          const skills = (data.skills || []).map(s => `<span class="tag tag-primary">${escapeHtmlClient(s)}</span>`).join(' ');
          const edu = (data.education || []).map(e => `<li><strong>${escapeHtmlClient(e.degree)}</strong> — ${escapeHtmlClient(e.institution)} (${escapeHtmlClient(e.grade || '')})</li>`).join('');
          const proj = (data.projects || []).map(p => `<li><strong>${escapeHtmlClient(p.title)}</strong> (${escapeHtmlClient(p.techStack || '')})<br/><small>${escapeHtmlClient(p.description || '')}</small></li>`).join('');
          const exp = (data.experience || []).map(ex => `<li><strong>${escapeHtmlClient(ex.title)}</strong> at ${escapeHtmlClient(ex.companyName)} (${escapeHtmlClient(ex.startDate || '')} - ${escapeHtmlClient(ex.endDate || '')})</li>`).join('');
          const certs = (data.certifications || []).map(c => `<li><strong>${escapeHtmlClient(c.name)}</strong> — ${escapeHtmlClient(c.issuingOrg || '')}</li>`).join('');
          const links = [
            u.linkedinUrl ? `<a href="${escapeHtmlClient(u.linkedinUrl)}" target="_blank" rel="noopener">LinkedIn &rarr;</a>` : '',
            u.githubUrl ? `<a href="${escapeHtmlClient(u.githubUrl)}" target="_blank" rel="noopener">GitHub &rarr;</a>` : ''
          ].filter(Boolean).join(' &bull; ');
          body.innerHTML = `
            <h4 style="font-size:19px;">${escapeHtmlClient(u.name || '')}</h4>
            <p style="color:var(--text-muted);font-size:13.5px;margin-bottom:6px;">${escapeHtmlClient(u.headline || '')} &bull; ${escapeHtmlClient(u.email || '')} &bull; ${escapeHtmlClient(u.phone || '')}</p>
            ${links ? `<p style="font-size:13px;margin-bottom:10px;">${links}</p>` : ''}
            <p style="font-size:13.5px;margin-bottom:12px;">${escapeHtmlClient(u.bio || '')}</p>
            <div style="margin-bottom:12px;"><strong>Skills:</strong><div style="display:flex;flex-wrap:wrap;gap:6px;margin-top:6px;">${skills || 'None listed'}</div></div>
            <div style="margin-bottom:12px;"><strong>Education:</strong><ul style="padding-left:18px;font-size:13.5px;">${edu || '<li>None listed</li>'}</ul></div>
            <div style="margin-bottom:12px;"><strong>Experience:</strong><ul style="padding-left:18px;font-size:13.5px;">${exp || '<li>None listed</li>'}</ul></div>
            <div style="margin-bottom:12px;"><strong>Projects:</strong><ul style="padding-left:18px;font-size:13.5px;">${proj || '<li>None listed</li>'}</ul></div>
            <div><strong>Certifications:</strong><ul style="padding-left:18px;font-size:13.5px;">${certs || '<li>None listed</li>'}</ul></div>
          `;
        })
        .catch(() => { body.textContent = 'Failed to load candidate profile.'; });
    }

    function escapeHtmlClient(str) {
      const div = document.createElement('div');
      div.textContent = str == null ? '' : String(str);
      return div.innerHTML;
    }
  </script>
</body>
</html>
