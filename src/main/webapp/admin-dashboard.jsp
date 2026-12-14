<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.AdminService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User adminUser = (User) session.getAttribute("user");
    if (adminUser == null || !"ADMIN".equals(adminUser.getRole())) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    AdminService adminService = new AdminService();
    Map<String, Object> analytics = adminService.getDetailedAnalytics();
    @SuppressWarnings("unchecked")
    Map<String, Integer> stats = (Map<String, Integer>) analytics.get("stats");
    @SuppressWarnings("unchecked")
    Map<String, Integer> monthlyUsers = (Map<String, Integer>) analytics.get("monthlyRegistrations");
    @SuppressWarnings("unchecked")
    Map<String, Integer> monthlyJobs = (Map<String, Integer>) analytics.get("monthlyJobs");
    @SuppressWarnings("unchecked")
    Map<String, Integer> appStatusMap = (Map<String, Integer>) analytics.get("applicationsByStatus");

    List<User> allUsers = adminService.getAllUsers();
    List<Recruiter> recruiters = adminService.getAllRecruiters();
    List<Job> allJobs = adminService.getAllJobs();
    List<Category> categories = adminService.getAllCategories();
    List<ContactMessage> messages = adminService.getContactMessages();
    List<AuditLog> auditLogs = adminService.getAuditLogs(20);
    Map<String, String> settings = adminService.getSystemSettings();

    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Admin Control Center - CareerConnect AI</title>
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
            <h1 style="font-size: 28px;">System Administrator Control Center</h1>
            <p style="color: var(--text-muted);">Live database analytics, user &amp; recruiter management, fraud control, audit logs &amp; system settings</p>
          </div>
          <div style="display: flex; gap: 8px; flex-wrap: wrap;">
            <a href="<%= ctx %>/admin/export?type=users" class="btn btn-outline btn-sm">📥 Users CSV</a>
            <a href="<%= ctx %>/admin/export?type=jobs" class="btn btn-outline btn-sm">📥 Jobs CSV</a>
            <a href="<%= ctx %>/admin/export?type=applications" class="btn btn-primary btn-sm">📥 Applications CSV</a>
          </div>
        </div>

        <!-- Live DB Platform Stats -->
        <div id="analytics" class="grid grid-4" style="margin-bottom: 24px;">
          <div class="stat-card">
            <div class="stat-icon">👥</div>
            <div><div class="stat-val"><%= stats.getOrDefault("totalUsers", 0) %></div><div class="stat-label">Candidates</div></div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">🏢</div>
            <div><div class="stat-val"><%= stats.getOrDefault("totalRecruiters", 0) %></div><div class="stat-label">Recruiters (<%= analytics.get("pendingRecruiters") %> Pending)</div></div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">💼</div>
            <div><div class="stat-val"><%= stats.getOrDefault("totalJobs", 0) %></div><div class="stat-label">Jobs (<%= analytics.get("flaggedJobs") %> Flagged)</div></div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">📄</div>
            <div><div class="stat-val"><%= stats.getOrDefault("totalApplications", 0) %></div><div class="stat-label">Total Applications</div></div>
          </div>
        </div>

        <!-- Monthly & Pipeline Analytics Charts -->
        <div class="grid grid-3" style="margin-bottom: 28px;">
          <div class="card">
            <h4 style="font-size: 16px; margin-bottom: 12px;">📅 Monthly Registrations</h4>
            <% for (Map.Entry<String, Integer> e : monthlyUsers.entrySet()) { %>
              <div style="margin-bottom: 10px;">
                <div style="display: flex; justify-content: space-between; font-size: 12.5px; margin-bottom: 4px;">
                  <span><%= SecurityUtil.h(e.getKey()) %></span><strong><%= e.getValue() %></strong>
                </div>
                <div class="progress-track"><div class="progress-fill" style="width: <%= Math.min(100, e.getValue() * 12) %>%;"></div></div>
              </div>
            <% } %>
          </div>

          <div class="card">
            <h4 style="font-size: 16px; margin-bottom: 12px;">📌 Monthly Job Postings</h4>
            <% for (Map.Entry<String, Integer> e : monthlyJobs.entrySet()) { %>
              <div style="margin-bottom: 10px;">
                <div style="display: flex; justify-content: space-between; font-size: 12.5px; margin-bottom: 4px;">
                  <span><%= SecurityUtil.h(e.getKey()) %></span><strong><%= e.getValue() %></strong>
                </div>
                <div class="progress-track"><div class="progress-fill" style="width: <%= Math.min(100, e.getValue() * 15) %>%; background: var(--success);"></div></div>
              </div>
            <% } %>
          </div>

          <div class="card">
            <h4 style="font-size: 16px; margin-bottom: 12px;">📊 Application Pipeline</h4>
            <% for (Map.Entry<String, Integer> e : appStatusMap.entrySet()) { %>
              <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; font-size: 13px;">
                <span class="badge badge-<%= e.getKey().toLowerCase() %>"><%= SecurityUtil.h(e.getKey().replace("_", " ")) %></span>
                <strong><%= e.getValue() %></strong>
              </div>
            <% } %>
          </div>
        </div>

        <!-- Recruiter Verification Queue -->
        <div id="recruiters" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🏢 Recruiter Verification &amp; Approvals
          </h3>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr><th>Recruiter</th><th>Company</th><th>Designation</th><th>Email</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                <% for(Recruiter r : recruiters) { %>
                  <tr>
                    <td style="font-weight: 600;"><%= SecurityUtil.h(r.getUserName()) %></td>
                    <td><%= SecurityUtil.h(r.getCompanyName()) %></td>
                    <td style="color: var(--text-muted);"><%= SecurityUtil.h(r.getPosition()) %></td>
                    <td><%= SecurityUtil.h(r.getUserEmail()) %></td>
                    <td><span class="badge badge-<%= "APPROVED".equals(r.getStatus()) ? "accepted" : ("REJECTED".equals(r.getStatus()) ? "rejected" : "review") %>"><%= SecurityUtil.h(r.getStatus()) %></span></td>
                    <td>
                      <div style="display: flex; gap: 6px;">
                        <form action="<%= ctx %>/admin/approve-recruiter" method="POST" style="display: inline;">
                          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                          <input type="hidden" name="recruiterId" value="<%= r.getId() %>">
                          <input type="hidden" name="status" value="APPROVED">
                          <button type="submit" class="btn btn-success btn-sm">Approve</button>
                        </form>
                        <form action="<%= ctx %>/admin/approve-recruiter" method="POST" style="display: inline;">
                          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                          <input type="hidden" name="recruiterId" value="<%= r.getId() %>">
                          <input type="hidden" name="status" value="REJECTED">
                          <button type="submit" class="btn btn-danger btn-sm">Reject</button>
                        </form>
                      </div>
                    </td>
                  </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Job Moderation & Anti-Fraud Control -->
        <div id="fraud-control" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🛡️ Job Moderation &amp; Anti-Fraud Control
          </h3>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr><th>Job Title</th><th>Company</th><th>Type</th><th>Fraud Check</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                <% for(Job j : allJobs) { boolean suspicious = adminService.isSuspiciousJob(j); %>
                  <tr>
                    <td style="font-weight: 600;"><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></td>
                    <td><%= SecurityUtil.h(j.getCompanyName()) %></td>
                    <td><span class="tag tag-primary"><%= SecurityUtil.h(j.getJobType()) %></span></td>
                    <td>
                      <% if (suspicious) { %>
                        <span class="tag tag-danger">⚠️ Suspicious Pattern</span>
                      <% } else { %>
                        <span class="tag tag-success">✔ Clean</span>
                      <% } %>
                    </td>
                    <td><span class="badge badge-<%= "ACTIVE".equals(j.getStatus()) ? "accepted" : "flagged" %>"><%= SecurityUtil.h(j.getStatus()) %></span></td>
                    <td>
                      <form action="<%= ctx %>/admin/flag-job" method="POST" style="display: inline;">
                        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                        <input type="hidden" name="jobId" value="<%= j.getId() %>">
                        <input type="hidden" name="status" value="<%= "ACTIVE".equals(j.getStatus()) ? "FLAGGED" : "ACTIVE" %>">
                        <button type="submit" class="btn btn-outline btn-sm"><%= "ACTIVE".equals(j.getStatus()) ? "🚩 Flag" : "✔ Restore" %></button>
                      </form>
                    </td>
                  </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Category Manager -->
        <div id="categories" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">📁 Job Category Management</h3>
            <button type="button" onclick="openModal('addCatModal')" class="btn btn-primary btn-sm">➕ Add Category</button>
          </div>
          <div class="grid grid-3">
            <% for(Category cat : categories) { %>
              <div style="padding: 14px; border: 1px solid var(--border-color); border-radius: var(--radius-md); display: flex; justify-content: space-between; align-items: center;">
                <div>
                  <h4 style="font-size: 15px;"><%= SecurityUtil.h(cat.getName()) %></h4>
                  <p style="font-size: 12px; color: var(--text-muted);"><%= SecurityUtil.h(cat.getDescription()) %></p>
                </div>
                <form action="<%= ctx %>/admin/delete-category" method="POST" onsubmit="return confirm('Delete category?');">
                  <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                  <input type="hidden" name="categoryId" value="<%= cat.getId() %>">
                  <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger); border: none;">🗑️</button>
                </form>
              </div>
            <% } %>
          </div>
        </div>

        <!-- User Management -->
        <div id="users" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">👥 User Management Directory</h3>
            <input type="text" id="userSearchInput" oninput="filterAdminUsers()" class="form-control" style="max-width: 240px;" placeholder="Filter users by name, email or role...">
          </div>
          <div class="table-wrap">
            <table id="adminUsersTable" class="data-table">
              <thead>
                <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                <% for(User u : allUsers) { %>
                  <tr data-search="<%= SecurityUtil.h((u.getName() + " " + u.getEmail() + " " + u.getRole()).toLowerCase()) %>">
                    <td><%= u.getId() %></td>
                    <td style="font-weight: 600;"><%= SecurityUtil.h(u.getName()) %></td>
                    <td><%= SecurityUtil.h(u.getEmail()) %></td>
                    <td><span class="badge badge-applied"><%= SecurityUtil.h(u.getRole()) %></span></td>
                    <td><span class="badge badge-<%= u.isActive() ? "accepted" : "rejected" %>"><%= u.isActive() ? "ACTIVE" : "DISABLED" %></span></td>
                    <td>
                      <% if (u.getId() != adminUser.getId()) { %>
                        <form action="<%= ctx %>/admin/toggle-user" method="POST" style="display: inline;">
                          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                          <input type="hidden" name="userId" value="<%= u.getId() %>">
                          <input type="hidden" name="active" value="<%= !u.isActive() %>">
                          <button type="submit" class="btn btn-outline btn-sm"><%= u.isActive() ? "Disable" : "Activate" %></button>
                        </form>
                      <% } else { %>
                        <span style="font-size: 12px; color: var(--text-muted);">Current Admin</span>
                      <% } %>
                    </td>
                  </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <!-- Feedback & Contact Messages -->
        <div id="feedback" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            💬 User Feedback &amp; Contact Messages
          </h3>
          <% if (!messages.isEmpty()) { %>
            <div class="table-wrap">
              <table class="data-table">
                <thead><tr><th>Sender</th><th>Subject &amp; Message</th><th>Status</th><th>Reply &amp; Update</th></tr></thead>
                <tbody>
                  <% for (ContactMessage m : messages) { %>
                    <tr>
                      <td><strong><%= SecurityUtil.h(m.getName()) %></strong><br/><small><%= SecurityUtil.h(m.getEmail()) %></small></td>
                      <td>
                        <strong><%= SecurityUtil.h(m.getSubject()) %></strong>
                        <p style="font-size: 12.5px; color: var(--text-muted); margin-top: 2px;"><%= SecurityUtil.h(m.getMessage()) %></p>
                      </td>
                      <td><span class="badge badge-<%= "RESOLVED".equals(m.getStatus()) ? "accepted" : "review" %>"><%= SecurityUtil.h(m.getStatus()) %></span></td>
                      <td>
                        <form action="<%= ctx %>/admin/reply-message" method="POST" style="display: flex; gap: 6px; align-items: center;">
                          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                          <input type="hidden" name="messageId" value="<%= m.getId() %>">
                          <input type="text" name="adminReply" value="<%= SecurityUtil.h(m.getAdminReply()) %>" placeholder="Reply note..." class="form-control" style="padding: 5px 8px; font-size: 12px; min-width: 140px;">
                          <select name="status" class="form-control" style="padding: 5px 6px; font-size: 12px;">
                            <option value="IN_PROGRESS" <%= "IN_PROGRESS".equals(m.getStatus()) ? "selected" : "" %>>In Progress</option>
                            <option value="RESOLVED" <%= "RESOLVED".equals(m.getStatus()) ? "selected" : "" %>>Resolved</option>
                          </select>
                          <button type="submit" class="btn btn-primary btn-sm">Update</button>
                        </form>
                      </td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">No feedback messages received yet.</div>
          <% } %>
        </div>

        <!-- Audit Logs -->
        <div id="audit" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            📜 Security &amp; System Audit Logs
          </h3>
          <div class="table-wrap">
            <table class="data-table">
              <thead><tr><th>Timestamp</th><th>Action</th><th>Entity</th><th>Details</th><th>IP</th></tr></thead>
              <tbody>
                <% for (AuditLog log : auditLogs) { %>
                  <tr>
                    <td style="font-size: 12px; white-space: nowrap;"><%= log.getCreatedAt() %></td>
                    <td><span class="tag tag-primary"><%= SecurityUtil.h(log.getAction()) %></span></td>
                    <td style="font-size: 12.5px;"><%= SecurityUtil.h(log.getEntityType()) %> <%= log.getEntityId() != null ? "#" + log.getEntityId() : "" %></td>
                    <td style="font-size: 12.5px; color: var(--text-muted);"><%= SecurityUtil.h(log.getDetails()) %></td>
                    <td style="font-size: 12px;"><%= SecurityUtil.h(log.getIpAddress()) %></td>
                  </tr>
                <% } %>
              </tbody>
            </table>
          </div>
        </div>

        <!-- System Settings -->
        <div id="settings" class="card">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            ⚙️ System Configuration Settings
          </h3>
          <form action="<%= ctx %>/admin/update-settings" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Platform Name</label>
                <input type="text" name="platform_name" value="<%= SecurityUtil.h(settings.getOrDefault("platform_name", "CareerConnect AI")) %>" class="form-control">
              </div>
              <div class="form-group">
                <label class="form-label">Max Resume PDF Size (MB)</label>
                <input type="number" name="max_resume_size_mb" value="<%= SecurityUtil.h(settings.getOrDefault("max_resume_size_mb", "5")) %>" class="form-control">
              </div>
            </div>
            <div class="grid grid-3">
              <div class="form-group">
                <label class="form-label">Auto-Approve Recruiters</label>
                <select name="auto_approve_recruiters" class="form-control">
                  <option value="false" <%= "false".equals(settings.get("auto_approve_recruiters")) ? "selected" : "" %>>Require Admin Verification (false)</option>
                  <option value="true" <%= "true".equals(settings.get("auto_approve_recruiters")) ? "selected" : "" %>>Auto-Approve (true)</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">AI Provider Mode</label>
                <select name="ai_provider_mode" class="form-control">
                  <option value="AUTO" <%= "AUTO".equals(settings.get("ai_provider_mode")) ? "selected" : "" %>>AUTO (Env API Key + Fallback)</option>
                  <option value="RULE_BASED_ATS" <%= "RULE_BASED_ATS".equals(settings.get("ai_provider_mode")) ? "selected" : "" %>>Rule-Based ATS Only</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">Maintenance Mode</label>
                <select name="maintenance_mode" class="form-control">
                  <option value="false" <%= "false".equals(settings.get("maintenance_mode")) ? "selected" : "" %>>Live (false)</option>
                  <option value="true" <%= "true".equals(settings.get("maintenance_mode")) ? "selected" : "" %>>Maintenance (true)</option>
                </select>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Save System Settings</button>
          </form>
        </div>

      </main>
    </div>
  </div>

  <!-- Add Category Modal -->
  <div id="addCatModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Add New Job Category</h3>
        <button onclick="closeModal('addCatModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/admin/add-category" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <div class="form-group"><label class="form-label">Category Name</label><input type="text" name="name" class="form-control" required></div>
        <div class="form-group"><label class="form-label">Icon Key</label><input type="text" name="icon" class="form-control" value="code"></div>
        <div class="form-group"><label class="form-label">Description</label><textarea name="description" class="form-control" rows="3" required></textarea></div>
        <div style="display: flex; gap: 10px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('addCatModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Save Category</button>
        </div>
      </form>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
  <script>
    function filterAdminUsers() {
      const q = document.getElementById('userSearchInput').value.toLowerCase().trim();
      document.querySelectorAll('#adminUsersTable tbody tr').forEach(tr => {
        tr.style.display = !q || tr.getAttribute('data-search').includes(q) ? '' : 'none';
      });
    }
  </script>
</body>
</html>
