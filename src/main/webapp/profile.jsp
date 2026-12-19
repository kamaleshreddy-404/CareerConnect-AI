<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User sessionUser = (User) session.getAttribute("user");
    if (sessionUser == null) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    User user = (User) request.getAttribute("profileUser");
    if (user == null) user = sessionUser;

    @SuppressWarnings("unchecked")
    List<Education> eduList = (List<Education>) request.getAttribute("eduList");
    if (eduList == null) eduList = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Experience> expList = (List<Experience>) request.getAttribute("expList");
    if (expList == null) expList = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<String> skills = (List<String>) request.getAttribute("skills");
    if (skills == null) skills = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    if (projects == null) projects = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Certification> certs = (List<Certification>) request.getAttribute("certs");
    if (certs == null) certs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Resume> resumes = (List<Resume>) request.getAttribute("resumes");
    if (resumes == null) resumes = Collections.emptyList();
    int completionPct = request.getAttribute("completionPct") instanceof Integer ? (Integer) request.getAttribute("completionPct") : 0;
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Candidate Profile &amp; Resume Manager - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>

  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 24px;">
          <div>
            <h1 style="font-size: 28px;">Candidate Profile &amp; Resume Manager</h1>
            <p style="color: var(--text-muted);">Manage your personal info, skills, projects, certifications, education, experience &amp; PDF resumes</p>
          </div>
          <div class="card" style="padding: 14px 20px; min-width: 230px;">
            <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
              <strong>Profile Completion</strong>
              <span style="color: var(--primary); font-weight: 800;"><%= completionPct %>%</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width: <%= completionPct %>%;"></div>
            </div>
          </div>
        </div>

        <!-- 1. Personal Info + LinkedIn & GitHub -->
        <div class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            👤 Personal Information &amp; Links
          </h3>

          <form action="<%= ctx %>/seeker/profile/update" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Full Name</label>
                <input type="text" name="name" value="<%= SecurityUtil.h(user.getName()) %>" class="form-control" required>
              </div>
              <div class="form-group">
                <label class="form-label">Email Address</label>
                <input type="email" value="<%= SecurityUtil.h(user.getEmail()) %>" class="form-control" readonly>
              </div>
            </div>

            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Headline</label>
                <input type="text" name="headline" value="<%= SecurityUtil.h(user.getHeadline()) %>" class="form-control" placeholder="e.g. Aspiring Java Full-Stack Developer">
              </div>
              <div class="form-group">
                <label class="form-label">Location</label>
                <input type="text" name="location" value="<%= SecurityUtil.h(user.getLocation()) %>" class="form-control" placeholder="e.g. Bangalore, India">
              </div>
            </div>

            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Phone Number</label>
                <input type="tel" name="phone" value="<%= SecurityUtil.h(user.getPhone()) %>" class="form-control">
              </div>
              <div class="form-group">
                <label class="form-label">Account Role</label>
                <input type="text" value="<%= SecurityUtil.h(user.getRole()) %>" class="form-control" readonly>
              </div>
            </div>

            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">LinkedIn Profile URL</label>
                <input type="url" name="linkedinUrl" value="<%= SecurityUtil.h(user.getLinkedinUrl()) %>" class="form-control" placeholder="https://linkedin.com/in/yourname">
              </div>
              <div class="form-group">
                <label class="form-label">GitHub Profile URL</label>
                <input type="url" name="githubUrl" value="<%= SecurityUtil.h(user.getGithubUrl()) %>" class="form-control" placeholder="https://github.com/yourhandle">
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">Professional Summary / Bio</label>
              <textarea name="bio" class="form-control" rows="3"><%= SecurityUtil.h(user.getBio()) %></textarea>
            </div>

            <button type="submit" class="btn btn-primary">Save Personal Details</button>
          </form>
        </div>

        <!-- 2. Resume Upload & Management -->
        <div id="resume" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            📄 Resume PDF Upload &amp; Management
          </h3>

          <form action="<%= ctx %>/seeker/resume/upload" method="POST" enctype="multipart/form-data" style="margin-bottom: 20px; padding: 16px; background: var(--bg-subtle); border-radius: var(--radius-md);">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div style="display: flex; gap: 12px; align-items: flex-end; flex-wrap: wrap;">
              <div style="flex: 1; min-width: 240px;">
                <label class="form-label">Upload New PDF Resume (Max 5 MB, PDF magic-header validated)</label>
                <input type="file" name="resumeFile" accept="application/pdf,.pdf" class="form-control" required>
              </div>
              <button type="submit" class="btn btn-primary">Upload &amp; Analyze PDF</button>
            </div>
          </form>

          <% if (!resumes.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 10px;">
              <% for (Resume r : resumes) { %>
                <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 10px; background: var(--bg-subtle); padding: 14px 18px; border-radius: var(--radius-md);">
                  <div>
                    <h4 style="font-size: 15px;"><%= SecurityUtil.h(r.getFileName()) %> <% if (r.isPrimary()) { %><span class="badge badge-accepted">Primary</span><% } %></h4>
                    <p style="font-size: 12.5px; color: var(--text-muted);">ATS Score: <strong><%= r.getAiScore() %>/100</strong> &bull; Uploaded: <%= r.getUploadedAt() != null ? r.getUploadedAt().toString().substring(0, 10) : "" %></p>
                  </div>
                  <div style="display: flex; gap: 8px; flex-wrap: wrap;">
                    <a href="<%= ctx %>/download-resume?file=<%= java.net.URLEncoder.encode(r.getFileName(), "UTF-8") %>" target="_blank" class="btn btn-outline btn-sm">📥 View PDF</a>
                    <% if (!r.isPrimary()) { %>
                      <form action="<%= ctx %>/seeker/resume/primary" method="POST" style="display: inline;">
                        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                        <input type="hidden" name="id" value="<%= r.getId() %>">
                        <button type="submit" class="btn btn-outline btn-sm">Set Primary</button>
                      </form>
                    <% } %>
                    <form action="<%= ctx %>/seeker/resume/delete" method="POST" style="display: inline;" onsubmit="return confirm('Delete this resume?');">
                      <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                      <input type="hidden" name="id" value="<%= r.getId() %>">
                      <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                    </form>
                  </div>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No resumes uploaded yet. Upload your PDF resume above.</div>
          <% } %>
        </div>

        <!-- 3. Technical Skills -->
        <div id="skills" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            ⚡ Technical Skills
          </h3>
          <form action="<%= ctx %>/seeker/skill/add" method="POST" style="display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap;">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <input type="text" name="skillName" class="form-control" style="flex: 1; min-width: 220px;" placeholder="Add skill(s), comma-separated (e.g. Spring Boot, Docker, AWS)" required>
            <button type="submit" class="btn btn-primary">Add Skills</button>
          </form>
          <% if (!skills.isEmpty()) { %>
          <div style="display: flex; flex-wrap: wrap; gap: 8px;">
            <% for (String sk : skills) { %>
              <form action="<%= ctx %>/seeker/skill/delete" method="POST" style="display: inline;" onsubmit="return confirm('Remove skill <%= SecurityUtil.h(sk) %>?');">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <input type="hidden" name="skillName" value="<%= SecurityUtil.h(sk) %>">
                <span class="tag tag-primary" style="display: inline-flex; align-items: center; gap: 6px; padding: 6px 12px;">
                  <%= SecurityUtil.h(sk) %>
                  <button type="submit" style="background: none; border: none; color: inherit; cursor: pointer; font-weight: 700;" title="Remove">&times;</button>
                </span>
              </form>
            <% } %>
          </div>
          <% } else { %>
            <div class="empty-state">No skills added yet. Add your core technical skills above.</div>
          <% } %>
        </div>

        <!-- 4. Projects -->
        <div id="projects" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">💻 Projects</h3>
            <button type="button" onclick="openModal('addProjectModal')" class="btn btn-primary btn-sm">➕ Add Project</button>
          </div>
          <% if (!projects.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 12px;">
              <% for (Project p : projects) { %>
                <div style="padding: 14px; border-left: 3px solid var(--primary); background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; display: flex; justify-content: space-between; gap: 12px;">
                  <div>
                    <div style="font-weight: 700;"><%= SecurityUtil.h(p.getTitle()) %></div>
                    <div style="font-size: 12.5px; color: var(--primary); margin: 2px 0;"><%= SecurityUtil.h(p.getTechStack()) %></div>
                    <p style="font-size: 13px; color: var(--text-muted); margin-top: 4px;"><%= SecurityUtil.h(p.getDescription()) %></p>
                    <div style="display: flex; gap: 12px; margin-top: 6px; font-size: 12.5px;">
                      <% if (p.getGithubUrl() != null && !p.getGithubUrl().isEmpty()) { %><a href="<%= SecurityUtil.h(p.getGithubUrl()) %>" target="_blank" rel="noopener">GitHub Repo &rarr;</a><% } %>
                      <% if (p.getProjectUrl() != null && !p.getProjectUrl().isEmpty()) { %><a href="<%= SecurityUtil.h(p.getProjectUrl()) %>" target="_blank" rel="noopener">Live Demo &rarr;</a><% } %>
                    </div>
                  </div>
                  <form action="<%= ctx %>/seeker/project/delete" method="POST" onsubmit="return confirm('Delete this project from your profile?');">
                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                    <input type="hidden" name="id" value="<%= p.getId() %>">
                    <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">🗑️</button>
                  </form>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No projects added yet. Showcase your Java/Web/AI projects!</div>
          <% } %>
        </div>

        <!-- 5. Certifications -->
        <div id="certifications" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">🏅 Certifications</h3>
            <button type="button" onclick="openModal('addCertModal')" class="btn btn-primary btn-sm">➕ Add Certification</button>
          </div>
          <% if (!certs.isEmpty()) { %>
            <div style="display: flex; flex-direction: column; gap: 10px;">
              <% for (Certification c : certs) { %>
                <div style="padding: 12px 14px; border-left: 3px solid var(--warning); background: var(--bg-subtle); border-radius: 0 var(--radius-sm) var(--radius-sm) 0; display: flex; justify-content: space-between; align-items: center;">
                  <div>
                    <div style="font-weight: 600;"><%= SecurityUtil.h(c.getName()) %></div>
                    <div style="font-size: 12.5px; color: var(--text-muted);"><%= SecurityUtil.h(c.getIssuingOrg()) %> &bull; Issued <%= SecurityUtil.h(c.getIssueDate()) %> <% if (c.getCredentialId() != null && !c.getCredentialId().isEmpty()) { %>&bull; ID: <%= SecurityUtil.h(c.getCredentialId()) %><% } %></div>
                  </div>
                  <form action="<%= ctx %>/seeker/certification/delete" method="POST" onsubmit="return confirm('Remove this certification?');">
                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                    <input type="hidden" name="id" value="<%= c.getId() %>">
                    <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">🗑️</button>
                  </form>
                </div>
              <% } %>
            </div>
          <% } else { %>
            <div class="empty-state">No certifications added yet.</div>
          <% } %>
        </div>

        <!-- 6. Education & Work Experience -->
        <div id="education" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">🎓 Education</h3>
            <button type="button" onclick="openModal('addEduModal')" class="btn btn-primary btn-sm">➕ Add Education</button>
          </div>
          <% if (!eduList.isEmpty()) { for(Education ed : eduList) { %>
            <div style="padding: 12px 14px; border-left: 3px solid var(--primary); background: var(--bg-subtle); margin-bottom: 8px; display: flex; justify-content: space-between; align-items: center;">
              <div>
                <div style="font-weight: 600;"><%= SecurityUtil.h(ed.getDegree()) %> &mdash; <%= SecurityUtil.h(ed.getGrade()) %></div>
                <div style="font-size: 13px; color: var(--text-muted);"><%= SecurityUtil.h(ed.getInstitution()) %> (<%= ed.getStartYear() %> - <%= ed.getEndYear() %>)</div>
              </div>
              <form action="<%= ctx %>/seeker/education/delete" method="POST" onsubmit="return confirm('Delete this education entry?');">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <input type="hidden" name="id" value="<%= ed.getId() %>">
                <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">🗑️</button>
              </form>
            </div>
          <% } } else { %>
            <div class="empty-state">No education records added yet.</div>
          <% } %>
        </div>

        <div id="experience" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">💼 Work Experience &amp; Internships</h3>
            <button type="button" onclick="openModal('addExpModal')" class="btn btn-primary btn-sm">➕ Add Experience</button>
          </div>
          <% if (!expList.isEmpty()) { for(Experience ex : expList) { %>
            <div style="padding: 12px 14px; border-left: 3px solid var(--success); background: var(--bg-subtle); margin-bottom: 8px; display: flex; justify-content: space-between; align-items: flex-start;">
              <div>
                <div style="font-weight: 600;"><%= SecurityUtil.h(ex.getTitle()) %> at <%= SecurityUtil.h(ex.getCompanyName()) %></div>
                <div style="font-size: 13px; color: var(--text-muted);"><%= SecurityUtil.h(ex.getLocation()) %> (<%= SecurityUtil.h(ex.getStartDate()) %> to <%= SecurityUtil.h(ex.getEndDate()) %>)</div>
                <p style="font-size: 13px; margin-top: 4px;"><%= SecurityUtil.h(ex.getDescription()) %></p>
              </div>
              <form action="<%= ctx %>/seeker/experience/delete" method="POST" onsubmit="return confirm('Delete this work experience entry?');">
                <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                <input type="hidden" name="id" value="<%= ex.getId() %>">
                <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger);">🗑️</button>
              </form>
            </div>
          <% } } else { %>
            <div class="empty-state">No internships or work experience added yet.</div>
          <% } %>
        </div>

        <!-- 7. Account Security & Password Update -->
        <div id="security" class="card">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🔐 Account Security &amp; Change Password
          </h3>
          <form action="<%= ctx %>/auth/change-password" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-3">
              <div class="form-group">
                <label class="form-label">Current Password</label>
                <div class="password-wrap">
                  <input type="password" id="candCurPwd" name="currentPassword" autocomplete="current-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('candCurPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">New Strong Password</label>
                <div class="password-wrap">
                  <input type="password" id="candNewPwd" name="newPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="8+ chars (Aa1!)" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('candNewPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">Confirm New Password</label>
                <div class="password-wrap">
                  <input type="password" id="candConfNewPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('candConfNewPwd', this)">Show</button>
                </div>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Update Password</button>
          </form>
        </div>

      </main>
    </div>
  </div>

  <!-- Modals: Project, Certification, Education, Experience -->
  <div id="addProjectModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h3>Add Project</h3>
        <button onclick="closeModal('addProjectModal')" style="background:none;border:none;font-size:22px;cursor:pointer;color:var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/seeker/project/add" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="form-group"><label class="form-label">Project Title</label><input type="text" name="title" class="form-control" required></div>
        <div class="form-group"><label class="form-label">Tech Stack</label><input type="text" name="techStack" class="form-control" placeholder="Java, Servlets, MySQL, React" required></div>
        <div class="form-group"><label class="form-label">Description</label><textarea name="description" class="form-control" rows="3" required></textarea></div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">GitHub URL</label><input type="url" name="githubUrl" class="form-control"></div>
          <div class="form-group"><label class="form-label">Live URL</label><input type="url" name="projectUrl" class="form-control"></div>
        </div>
        <div style="display:flex;justify-content:flex-end;gap:10px;"><button type="button" onclick="closeModal('addProjectModal')" class="btn btn-outline">Cancel</button><button type="submit" class="btn btn-primary">Save Project</button></div>
      </form>
    </div>
  </div>

  <div id="addCertModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h3>Add Certification</h3>
        <button onclick="closeModal('addCertModal')" style="background:none;border:none;font-size:22px;cursor:pointer;color:var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/seeker/certification/add" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="form-group"><label class="form-label">Certification Name</label><input type="text" name="name" class="form-control" required></div>
        <div class="form-group"><label class="form-label">Issuing Organization</label><input type="text" name="issuingOrg" class="form-control" required></div>
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Issue Date</label><input type="text" name="issueDate" class="form-control" placeholder="2026-01"></div>
          <div class="form-group"><label class="form-label">Credential ID</label><input type="text" name="credentialId" class="form-control"></div>
        </div>
        <div style="display:flex;justify-content:flex-end;gap:10px;"><button type="button" onclick="closeModal('addCertModal')" class="btn btn-outline">Cancel</button><button type="submit" class="btn btn-primary">Save Certification</button></div>
      </form>
    </div>
  </div>

  <div id="addEduModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h3>Add Education</h3>
        <button onclick="closeModal('addEduModal')" style="background:none;border:none;font-size:22px;cursor:pointer;color:var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/seeker/education/add" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="form-group"><label class="form-label">Degree</label><input type="text" name="degree" class="form-control" placeholder="B.Tech in Computer Science" required></div>
        <div class="form-group"><label class="form-label">Institution</label><input type="text" name="institution" class="form-control" required></div>
        <div class="grid grid-3">
          <div class="form-group"><label class="form-label">Start Year</label><input type="number" name="startYear" class="form-control" value="2022"></div>
          <div class="form-group"><label class="form-label">End Year</label><input type="number" name="endYear" class="form-control" value="2026"></div>
          <div class="form-group"><label class="form-label">Grade / CGPA</label><input type="text" name="grade" class="form-control" placeholder="8.9 CGPA"></div>
        </div>
        <div style="display:flex;justify-content:flex-end;gap:10px;"><button type="button" onclick="closeModal('addEduModal')" class="btn btn-outline">Cancel</button><button type="submit" class="btn btn-primary">Save Education</button></div>
      </form>
    </div>
  </div>

  <div id="addExpModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px;">
        <h3>Add Work Experience</h3>
        <button onclick="closeModal('addExpModal')" style="background:none;border:none;font-size:22px;cursor:pointer;color:var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/seeker/experience/add" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="grid grid-2">
          <div class="form-group"><label class="form-label">Role Title</label><input type="text" name="title" class="form-control" required></div>
          <div class="form-group"><label class="form-label">Company</label><input type="text" name="companyName" class="form-control" required></div>
        </div>
        <div class="grid grid-3">
          <div class="form-group"><label class="form-label">Location</label><input type="text" name="location" class="form-control" placeholder="Remote"></div>
          <div class="form-group"><label class="form-label">Start Date</label><input type="text" name="startDate" class="form-control" placeholder="2025-05"></div>
          <div class="form-group"><label class="form-label">End Date</label><input type="text" name="endDate" class="form-control" placeholder="2025-08"></div>
        </div>
        <div class="form-group"><label class="form-label">Description</label><textarea name="description" class="form-control" rows="3" required></textarea></div>
        <div style="display:flex;justify-content:flex-end;gap:10px;"><button type="button" onclick="closeModal('addExpModal')" class="btn btn-outline">Cancel</button><button type="submit" class="btn btn-primary">Save Experience</button></div>
      </form>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
