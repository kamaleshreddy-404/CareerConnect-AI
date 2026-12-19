<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User adminUser = (User) session.getAttribute("user");
    if (adminUser == null || !"ADMIN".equals(adminUser.getRole())) {
        response.sendRedirect(ctx + "/login.jsp");
        return;
    }

    @SuppressWarnings("unchecked")
    Map<String, Object> analytics = (Map<String, Object>) request.getAttribute("analytics");
    if (analytics == null) analytics = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    if (stats == null) stats = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    Map<String, Integer> monthlyUsers = (Map<String, Integer>) analytics.get("monthlyRegistrations");
    if (monthlyUsers == null) monthlyUsers = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    Map<String, Integer> monthlyJobs = (Map<String, Integer>) analytics.get("monthlyJobs");
    if (monthlyJobs == null) monthlyJobs = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    Map<String, Integer> appStatusMap = (Map<String, Integer>) analytics.get("applicationsByStatus");
    if (appStatusMap == null) appStatusMap = Collections.emptyMap();

    @SuppressWarnings("unchecked")
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
    if (allUsers == null) allUsers = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Recruiter> recruiters = (List<Recruiter>) request.getAttribute("recruiters");
    if (recruiters == null) recruiters = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<AuditLog> verificationHistory = (List<AuditLog>) request.getAttribute("verificationHistory");
    if (verificationHistory == null) verificationHistory = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<Job> allJobs = (List<Job>) request.getAttribute("allJobs");
    if (allJobs == null) allJobs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Map<Integer, List<String>> fraudReasonsMap = (Map<Integer, List<String>>) request.getAttribute("fraudReasonsMap");
    if (fraudReasonsMap == null) fraudReasonsMap = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    if (categories == null) categories = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Map<Integer, Integer> categoryJobCounts = (Map<Integer, Integer>) request.getAttribute("categoryJobCounts");
    if (categoryJobCounts == null) categoryJobCounts = Collections.emptyMap();
    @SuppressWarnings("unchecked")
    List<ContactMessage> messages = (List<ContactMessage>) request.getAttribute("contactMessages");
    if (messages == null) messages = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<AuditLog> auditLogs = (List<AuditLog>) request.getAttribute("auditLogs");
    if (auditLogs == null) auditLogs = Collections.emptyList();
    @SuppressWarnings("unchecked")
    Map<String, String> settings = (Map<String, String>) request.getAttribute("systemSettings");
    if (settings == null) settings = Collections.emptyMap();

    String userKeyword = (String) request.getAttribute("userKeyword");
    if (userKeyword == null) userKeyword = "";
    String userRoleFilter = (String) request.getAttribute("userRoleFilter");
    if (userRoleFilter == null) userRoleFilter = "ALL";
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
            <% if (!monthlyUsers.isEmpty()) { for (Map.Entry<String, Integer> e : monthlyUsers.entrySet()) { %>
              <div style="margin-bottom: 10px;">
                <div style="display: flex; justify-content: space-between; font-size: 12.5px; margin-bottom: 4px;">
                  <span><%= SecurityUtil.h(e.getKey()) %></span><strong><%= e.getValue() %></strong>
                </div>
                <div class="progress-track"><div class="progress-fill" style="width: <%= Math.min(100, e.getValue() * 12) %>%;"></div></div>
              </div>
            <% } } else { %><div class="empty-state">No registration data yet.</div><% } %>
          </div>

          <div class="card">
            <h4 style="font-size: 16px; margin-bottom: 12px;">📌 Monthly Job Postings</h4>
            <% if (!monthlyJobs.isEmpty()) { for (Map.Entry<String, Integer> e : monthlyJobs.entrySet()) { %>
              <div style="margin-bottom: 10px;">
                <div style="display: flex; justify-content: space-between; font-size: 12.5px; margin-bottom: 4px;">
                  <span><%= SecurityUtil.h(e.getKey()) %></span><strong><%= e.getValue() %></strong>
                </div>
                <div class="progress-track"><div class="progress-fill" style="width: <%= Math.min(100, e.getValue() * 15) %>%; background: var(--success);"></div></div>
              </div>
            <% } } else { %><div class="empty-state">No job posting data yet.</div><% } %>
          </div>

          <div class="card">
            <h4 style="font-size: 16px; margin-bottom: 12px;">📊 Application Pipeline</h4>
            <% if (!appStatusMap.isEmpty()) { for (Map.Entry<String, Integer> e : appStatusMap.entrySet()) { %>
              <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; font-size: 13px;">
                <span class="badge badge-<%= e.getKey().toLowerCase() %>"><%= SecurityUtil.h(e.getKey().replace("_", " ")) %></span>
                <strong><%= e.getValue() %></strong>
              </div>
            <% } } else { %><div class="empty-state">No application pipeline data yet.</div><% } %>
          </div>
        </div>

        <!-- Recruiter Verification Queue -->
        <div id="recruiters" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🏢 Recruiter Verification &amp; Approvals
          </h3>
          <% if (!recruiters.isEmpty()) { %>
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
                        <form action="<%= ctx %>/admin/approve-recruiter" method="POST" style="display: inline;" onsubmit="return confirm('Reject recruiter account <%= SecurityUtil.h(r.getUserName()) %>?');">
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
          <% } else { %><div class="empty-state">No recruiters registered yet.</div><% } %>

          <% if (!verificationHistory.isEmpty()) { %>
            <div style="margin-top: 18px; padding-top: 14px; border-top: 1px solid var(--border-color);">
              <h4 style="font-size: 14.5px; margin-bottom: 10px;">Recent Recruiter Verification History</h4>
              <div style="display: flex; flex-direction: column; gap: 6px; font-size: 12.5px; color: var(--text-muted);">
                <% for (AuditLog vh : verificationHistory) { %>
                  <div><span class="tag tag-primary"><%= SecurityUtil.h(vh.getAction()) %></span> Recruiter #<%= vh.getEntityId() %> &mdash; <%= SecurityUtil.h(vh.getDetails()) %> (<%= vh.getCreatedAt() %>)</div>
                <% } %>
              </div>
            </div>
          <% } %>
        </div>

        <!-- Job Moderation & Anti-Fraud Control -->
        <div id="fraud-control" class="card" style="margin-bottom: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🛡️ Job Moderation &amp; Anti-Fraud Control
          </h3>
          <% if (!allJobs.isEmpty()) { %>
          <div class="table-wrap">
            <table class="data-table">
              <thead>
                <tr><th>Job Title</th><th>Company</th><th>Type</th><th>Fraud Heuristic Check</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                <% for(Job j : allJobs) {
                    List<String> reasons = fraudReasonsMap.get(j.getId());
                    boolean suspicious = reasons != null && !reasons.isEmpty();
                %>
                  <tr>
                    <td style="font-weight: 600;"><a href="<%= ctx %>/jobs/detail?id=<%= j.getId() %>"><%= SecurityUtil.h(j.getTitle()) %></a></td>
                    <td><%= SecurityUtil.h(j.getCompanyName()) %></td>
                    <td><span class="tag tag-primary"><%= SecurityUtil.h(j.getJobType()) %></span></td>
                    <td>
                      <% if (suspicious) { %>
                        <span class="tag tag-danger">⚠️ Review: <%= SecurityUtil.h(String.join(", ", reasons)) %></span>
                      <% } else { %>
                        <span class="tag tag-success">✔ Clean</span>
                      <% } %>
                    </td>
                    <td><span class="badge badge-<%= "ACTIVE".equals(j.getStatus()) ? "accepted" : "flagged" %>"><%= SecurityUtil.h(j.getStatus()) %></span></td>
                    <td>
                      <form action="<%= ctx %>/admin/flag-job" method="POST" style="display: inline;" onsubmit="<%= "ACTIVE".equals(j.getStatus()) ? "return confirm('Flag this job posting for moderation review?');" : "return true;" %>">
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
          <% } else { %><div class="empty-state">No job postings in platform database.</div><% } %>
        </div>

        <!-- Category Manager -->
        <div id="categories" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">📁 Job Category Management</h3>
            <button type="button" onclick="openModal('addCatModal')" class="btn btn-primary btn-sm">➕ Add Category</button>
          </div>
          <% if (!categories.isEmpty()) { %>
          <div class="grid grid-3">
            <% for(Category cat : categories) { int jobCnt = categoryJobCounts.getOrDefault(cat.getId(), 0); %>
              <div style="padding: 14px; border: 1px solid var(--border-color); border-radius: var(--radius-md); display: flex; justify-content: space-between; align-items: flex-start; gap: 10px;">
                <div>
                  <h4 style="font-size: 15px;"><%= SecurityUtil.h(cat.getName()) %> <span class="tag" style="font-size: 11px;"><%= jobCnt %> jobs</span></h4>
                  <p style="font-size: 12px; color: var(--text-muted); margin-top: 4px;"><%= SecurityUtil.h(cat.getDescription()) %></p>
                </div>
                <div style="display: flex; gap: 4px;">
                  <button type="button" class="btn btn-outline btn-sm" style="border: none;"
                    onclick="openEditCatModal(<%= cat.getId() %>, '<%= SecurityUtil.h(cat.getName()) %>', '<%= SecurityUtil.h(cat.getIcon()) %>', '<%= SecurityUtil.h(cat.getDescription()) %>')">✏️</button>
                  <form action="<%= ctx %>/admin/delete-category" method="POST" onsubmit="return confirm('Delete category <%= SecurityUtil.h(cat.getName()) %>? (Blocked if jobs reference it)');">
                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                    <input type="hidden" name="categoryId" value="<%= cat.getId() %>">
                    <button type="submit" class="btn btn-outline btn-sm" style="color: var(--danger); border: none;">🗑️</button>
                  </form>
                </div>
              </div>
            <% } %>
          </div>
          <% } else { %><div class="empty-state">No categories configured.</div><% } %>
        </div>

        <!-- User Management -->
        <div id="users" class="card" style="margin-bottom: 28px;">
          <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 18px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            <h3 style="font-size: 19px;">👥 User Management Directory</h3>
            <form action="<%= ctx %>/admin-dashboard.jsp#users" method="GET" style="display: flex; gap: 8px; flex-wrap: wrap; align-items: center;">
              <input type="text" name="userKeyword" value="<%= SecurityUtil.h(userKeyword) %>" class="form-control" style="max-width: 200px;" placeholder="Search name/email...">
              <select name="userRole" class="form-control" style="width: auto;">
                <option value="ALL" <%= "ALL".equalsIgnoreCase(userRoleFilter) ? "selected" : "" %>>All Roles</option>
                <option value="JOB_SEEKER" <%= "JOB_SEEKER".equalsIgnoreCase(userRoleFilter) ? "selected" : "" %>>Candidates</option>
                <option value="RECRUITER" <%= "RECRUITER".equalsIgnoreCase(userRoleFilter) ? "selected" : "" %>>Recruiters</option>
                <option value="ADMIN" <%= "ADMIN".equalsIgnoreCase(userRoleFilter) ? "selected" : "" %>>Admins</option>
              </select>
              <button type="submit" class="btn btn-primary btn-sm">Filter</button>
            </form>
          </div>
          <% if (!allUsers.isEmpty()) { %>
          <div class="table-wrap">
            <table id="adminUsersTable" class="data-table">
              <thead>
                <tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th>Action</th></tr>
              </thead>
              <tbody>
                <% for(User u : allUsers) { %>
                  <tr>
                    <td><%= u.getId() %></td>
                    <td style="font-weight: 600;"><%= SecurityUtil.h(u.getName()) %></td>
                    <td><%= SecurityUtil.h(u.getEmail()) %></td>
                    <td><span class="badge badge-applied"><%= SecurityUtil.h(u.getRole()) %></span></td>
                    <td><span class="badge badge-<%= u.isActive() ? "accepted" : "rejected" %>"><%= u.isActive() ? "ACTIVE" : "DISABLED" %></span></td>
                    <td>
                      <% if (u.getId() != adminUser.getId()) { %>
                        <form action="<%= ctx %>/admin/toggle-user" method="POST" style="display: inline;" onsubmit="<%= u.isActive() ? "return confirm('Deactivate user " + SecurityUtil.h(u.getEmail()) + "?');" : "return true;" %>">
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
          <% } else { %><div class="empty-state">No users matched your search filter.</div><% } %>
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
          <% if (!auditLogs.isEmpty()) { %>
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
          <% } else { %><div class="empty-state">No audit logs recorded yet.</div><% } %>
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

        <!-- Admin Security & Change Password -->
        <div id="security" class="card" style="margin-top: 28px;">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            🔐 Admin Security &amp; Change Password
          </h3>
          <form action="<%= ctx %>/auth/change-password" method="POST">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <div class="grid grid-3">
              <div class="form-group">
                <label class="form-label">Current Password</label>
                <div class="password-wrap">
                  <input type="password" id="admCurPwd" name="currentPassword" autocomplete="current-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('admCurPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">New Strong Password</label>
                <div class="password-wrap">
                  <input type="password" id="admNewPwd" name="newPassword" minlength="8" autocomplete="new-password" class="form-control" placeholder="8+ chars (Aa1!)" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('admNewPwd', this)">Show</button>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label">Confirm New Password</label>
                <div class="password-wrap">
                  <input type="password" id="admConfNewPwd" name="confirmPassword" minlength="8" autocomplete="new-password" class="form-control" required>
                  <button type="button" class="password-toggle-btn" onclick="togglePasswordVisibility('admConfNewPwd', this)">Show</button>
                </div>
              </div>
            </div>
            <button type="submit" class="btn btn-primary">Update Admin Password</button>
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

  <!-- Edit Category Modal -->
  <div id="editCatModal" class="modal-overlay">
    <div class="modal">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px;">
        <h3>Edit Job Category</h3>
        <button onclick="closeModal('editCatModal')" style="background: none; border: none; font-size: 24px; cursor: pointer; color: var(--text-muted);">&times;</button>
      </div>
      <form action="<%= ctx %>/admin/edit-category" method="POST">
        <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
        <input type="hidden" name="categoryId" id="editCatId">
        <div class="form-group"><label class="form-label">Category Name</label><input type="text" name="name" id="editCatName" class="form-control" required></div>
        <div class="form-group"><label class="form-label">Icon Key</label><input type="text" name="icon" id="editCatIcon" class="form-control"></div>
        <div class="form-group"><label class="form-label">Description</label><textarea name="description" id="editCatDesc" class="form-control" rows="3" required></textarea></div>
        <div style="display: flex; gap: 10px; justify-content: flex-end;">
          <button type="button" onclick="closeModal('editCatModal')" class="btn btn-outline">Cancel</button>
          <button type="submit" class="btn btn-primary">Save Category</button>
        </div>
      </form>
    </div>
  </div>

  <jsp:include page="/includes/footer.jsp" />
  <script>
    function openEditCatModal(id, name, icon, desc) {
      document.getElementById('editCatId').value = id;
      document.getElementById('editCatName').value = name;
      document.getElementById('editCatIcon').value = icon || 'code';
      document.getElementById('editCatDesc').value = desc || '';
      openModal('editCatModal');
    }
  </script>
</body>
</html>
