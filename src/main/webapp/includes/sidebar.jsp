<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.User, com.careerconnect.util.SecurityUtil"%>
<%
    User sidebarUser = (User) session.getAttribute("user");
    String role = (sidebarUser != null) ? sidebarUser.getRole() : "";
    String ctx = request.getContextPath();
    String uri = request.getRequestURI();
%>
<div class="sidebar">
  <div style="text-align: center; margin-bottom: 20px; padding-bottom: 18px; border-bottom: 1px solid var(--border-color);">
    <div style="width: 60px; height: 60px; border-radius: 50%; background: var(--primary-light); color: var(--primary); display: flex; align-items: center; justify-content: center; font-size: 22px; font-weight: 800; margin: 0 auto 10px;">
      <%= (sidebarUser != null && sidebarUser.getName() != null && !sidebarUser.getName().isEmpty()) ? SecurityUtil.h(sidebarUser.getName().substring(0, 1).toUpperCase()) : "U" %>
    </div>
    <h4 style="font-size: 16px;"><%= (sidebarUser != null) ? SecurityUtil.h(sidebarUser.getName()) : "Guest User" %></h4>
    <% if (sidebarUser != null && sidebarUser.getHeadline() != null && !sidebarUser.getHeadline().isEmpty()) { %>
      <p style="font-size: 12px; color: var(--text-muted); margin-top: 2px;"><%= SecurityUtil.h(sidebarUser.getHeadline()) %></p>
    <% } %>
    <span class="badge badge-applied" style="margin-top: 6px;"><%= SecurityUtil.h(role) %></span>
  </div>

  <ul class="sidebar-menu">
    <% if ("ADMIN".equals(role)) { %>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp" class="sidebar-link <%= uri.contains("admin-dashboard") ? "active" : "" %>">📊 Control Panel</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#analytics" class="sidebar-link">📈 Analytics & Reports</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#recruiters" class="sidebar-link">🏢 Recruiter Approvals</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#fraud-control" class="sidebar-link">🛡️ Fraud Control & Jobs</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#categories" class="sidebar-link">📁 Job Categories</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#users" class="sidebar-link">👥 User Management</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#feedback" class="sidebar-link">💬 User Feedback</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#audit" class="sidebar-link">📜 Audit Logs</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/admin-dashboard.jsp#settings" class="sidebar-link">⚙️ System Settings</a></li>
    <% } else if ("RECRUITER".equals(role)) { %>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp" class="sidebar-link <%= uri.contains("recruiter-dashboard") ? "active" : "" %>">📊 Recruiter Overview</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp#applicants" class="sidebar-link">📄 Candidate Screening</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp#interviews" class="sidebar-link">📅 Interview Schedule</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp#postings" class="sidebar-link">💼 Manage Job Postings</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp#company" class="sidebar-link">🏢 Company Profile</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recruiter-dashboard.jsp" onclick="openModal('postJobModal'); return false;" class="sidebar-link">➕ Post New Job</a></li>
    <% } else { %>
      <li class="sidebar-item"><a href="<%= ctx %>/user-dashboard.jsp" class="sidebar-link <%= uri.contains("user-dashboard") ? "active" : "" %>">🚀 Candidate Overview</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/career-guidance.jsp" class="sidebar-link <%= uri.contains("career-guidance") ? "active" : "" %>">🧭 AI Career Guidance</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/resume-analyzer.jsp" class="sidebar-link <%= uri.contains("resume-analyzer") ? "active" : "" %>">✨ AI Resume Analyzer</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/recommendations.jsp" class="sidebar-link <%= uri.contains("recommendations") ? "active" : "" %>">🎯 Recommended Jobs</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/skill-gap.jsp" class="sidebar-link <%= uri.contains("skill-gap") ? "active" : "" %>">📊 Skill Gap Analysis</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/interview-prep.jsp" class="sidebar-link <%= uri.contains("interview-prep") ? "active" : "" %>">🎤 Interview Prep</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/saved-jobs.jsp" class="sidebar-link <%= uri.contains("saved-jobs") ? "active" : "" %>">🔖 Saved Jobs</a></li>
      <li class="sidebar-item"><a href="<%= ctx %>/profile.jsp" class="sidebar-link <%= uri.contains("profile") ? "active" : "" %>">👤 Profile & Resume</a></li>
    <% } %>
    <li class="sidebar-item" style="margin-top: 14px; border-top: 1px solid var(--border-color); padding-top: 14px;">
      <form action="<%= ctx %>/auth/logout" method="POST" style="margin: 0;">
        <input type="hidden" name="csrfToken" value="<%= SecurityUtil.h(SecurityUtil.getOrCreateCsrfToken(session)) %>">
        <button type="submit" class="sidebar-link" style="color: var(--danger); background: none; border: none; width: 100%; text-align: left; cursor: pointer;">🚪 Sign Out</button>
      </form>
    </li>
  </ul>
</div>
