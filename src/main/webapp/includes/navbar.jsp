<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.User, com.careerconnect.util.SecurityUtil"%>
<%
    User currentUser = (User) session.getAttribute("user");
    String ctx = request.getContextPath();
    String uri = request.getRequestURI();
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
    Integer unreadObj = (Integer) request.getAttribute("unreadNotifs");
    int unreadNotifs = (unreadObj != null) ? unreadObj : 0;
    boolean isFeaturedView = "true".equalsIgnoreCase(request.getParameter("featured"));
%>
<meta name="ctx" content="<%= ctx %>">
<meta name="csrf-token" content="<%= SecurityUtil.h(csrfToken) %>">
<nav class="navbar">
  <div class="container nav-container">
    <a href="<%= ctx %>/index.jsp" class="logo">
      <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
        <path d="M16 20V4a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16"/>
        <rect x="2" y="6" width="20" height="14" rx="2"/>
      </svg>
      CareerConnect <span class="logo-badge">AI</span>
    </a>

    <ul id="primaryNavLinks" class="nav-links">
      <li><a href="<%= ctx %>/index.jsp" class="nav-link <%= uri.endsWith("/index.jsp") || uri.equals(ctx + "/") ? "active" : "" %>">Home</a></li>
      <li><a href="<%= ctx %>/jobs/browse" class="nav-link <%= uri.contains("jobs") && !isFeaturedView ? "active" : "" %>">Browse Jobs</a></li>
      <li><a href="<%= ctx %>/jobs/browse?featured=true" class="nav-link <%= uri.contains("jobs") && isFeaturedView ? "active" : "" %>">Featured Jobs</a></li>
      <% if (currentUser != null) { %>
        <% if ("ADMIN".equals(currentUser.getRole())) { %>
          <li><a href="<%= ctx %>/admin-dashboard.jsp" class="nav-link <%= uri.contains("admin-dashboard") ? "active" : "" %>">Admin Center</a></li>
        <% } else if ("RECRUITER".equals(currentUser.getRole())) { %>
          <li><a href="<%= ctx %>/recruiter-dashboard.jsp" class="nav-link <%= uri.contains("recruiter-dashboard") ? "active" : "" %>">Recruiter Portal</a></li>
        <% } else { %>
          <li><a href="<%= ctx %>/user-dashboard.jsp" class="nav-link <%= uri.contains("user-dashboard") ? "active" : "" %>">Dashboard</a></li>
          <li><a href="<%= ctx %>/recommendations.jsp" class="nav-link <%= uri.contains("recommendations") ? "active" : "" %>">AI Matches</a></li>
          <li><a href="<%= ctx %>/resume-analyzer.jsp" class="nav-link <%= uri.contains("resume-analyzer") ? "active" : "" %>">Resume AI</a></li>
        <% } %>
      <% } %>
    </ul>

    <div class="nav-actions">
      <button class="theme-toggle" onclick="toggleTheme()" title="Toggle Dark/Light Mode" type="button">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/></svg>
      </button>

      <% if (currentUser == null) { %>
        <a href="<%= ctx %>/login.jsp" class="btn btn-outline btn-sm">Log In</a>
        <a href="<%= ctx %>/register.jsp" class="btn btn-primary btn-sm">Register</a>
      <% } else { %>
        <% if ("JOB_SEEKER".equals(currentUser.getRole())) { %>
          <a href="<%= ctx %>/user-dashboard.jsp#notifications" title="Notifications" style="position: relative; padding: 6px; color: var(--text-main);">
            🔔
            <% if (unreadNotifs > 0) { %>
              <span style="position: absolute; top: 0; right: 0; background: var(--danger); color: white; font-size: 10px; font-weight: 700; width: 16px; height: 16px; border-radius: 50%; display: flex; align-items: center; justify-content: center;"><%= unreadNotifs %></span>
            <% } %>
          </a>
        <% } %>
        <a href="<%= ctx %>/profile.jsp" style="display: flex; align-items: center; gap: 8px; font-weight: 600; font-size: 14px;">
          <div style="width: 34px; height: 34px; border-radius: 50%; background: var(--primary-light); color: var(--primary); display: flex; align-items: center; justify-content: center; font-weight: 700;">
            <%= (currentUser.getName() != null && !currentUser.getName().isEmpty()) ? SecurityUtil.h(currentUser.getName().substring(0, 1).toUpperCase()) : "U" %>
          </div>
          <span style="max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;"><%= SecurityUtil.h(currentUser.getName()) %></span>
        </a>
        <form action="<%= ctx %>/auth/logout" method="POST" style="display: inline; margin: 0;">
          <input type="hidden" name="csrfToken" value="<%= SecurityUtil.h(csrfToken) %>">
          <button type="submit" class="btn btn-outline btn-sm">Logout</button>
        </form>
      <% } %>

      <button type="button" class="mobile-menu-btn" onclick="toggleMobileNav()" aria-label="Toggle Menu">☰</button>
    </div>
  </div>
</nav>
