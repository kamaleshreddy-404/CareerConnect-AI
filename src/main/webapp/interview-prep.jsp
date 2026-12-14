<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.service.AiCareerService, com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.List"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    String category = request.getParameter("category");
    if (category == null || category.trim().isEmpty()) category = "ALL";

    AiCareerService aiService = new AiCareerService();
    List<InterviewQuestion> questions = aiService.getInterviewQuestions(user.getId(), category);
    int prepPct = aiService.getPrepCompletionPercentage(user.getId());
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Interview Preparation Hub - CareerConnect AI</title>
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
            <h1 style="font-size: 28px;">🎤 Interview Preparation Hub</h1>
            <p style="color: var(--text-muted);">Practice Java, SQL, Technical, HR &amp; Aptitude questions and track readiness progress</p>
          </div>
          <div class="card" style="padding: 14px 20px; min-width: 230px;">
            <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
              <strong>Prep Progress</strong>
              <span style="color: var(--success); font-weight: 800;"><%= prepPct %>%</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width: <%= prepPct %>%; background: var(--success);"></div>
            </div>
          </div>
        </div>

        <!-- Category Tabs -->
        <div style="display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 24px;">
          <% for (String cat : new String[]{"ALL", "JAVA", "SQL", "TECHNICAL", "HR", "APTITUDE"}) { %>
            <a href="<%= ctx %>/interview-prep.jsp?category=<%= cat %>" class="btn <%= cat.equalsIgnoreCase(category) ? "btn-primary" : "btn-outline" %> btn-sm">
              <%= "ALL".equals(cat) ? "All Topics" : cat %>
            </a>
          <% } %>
        </div>

        <div style="display: flex; flex-direction: column; gap: 16px;">
          <% for (InterviewQuestion q : questions) { %>
            <div class="card" style="border-left: 4px solid <%= q.isCompleted() ? "var(--success)" : "var(--primary)" %>;">
              <div style="display: flex; justify-content: space-between; align-items: flex-start; gap: 12px; flex-wrap: wrap; margin-bottom: 10px;">
                <div style="display: flex; gap: 8px; align-items: center;">
                  <span class="tag tag-primary"><%= SecurityUtil.h(q.getCategory()) %></span>
                  <span class="tag"><%= SecurityUtil.h(q.getDifficulty()) %></span>
                  <% if (q.isCompleted()) { %><span class="badge badge-accepted">Practiced</span><% } %>
                </div>

                <form action="<%= ctx %>/career/interview-prep/toggle" method="POST">
                  <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                  <input type="hidden" name="category" value="<%= SecurityUtil.h(q.getCategory()) %>">
                  <input type="hidden" name="questionKey" value="<%= SecurityUtil.h(q.getKey()) %>">
                  <input type="hidden" name="completed" value="<%= !q.isCompleted() %>">
                  <input type="hidden" name="filter" value="<%= SecurityUtil.h(category) %>">
                  <button type="submit" class="btn <%= q.isCompleted() ? "btn-outline" : "btn-success" %> btn-sm">
                    <%= q.isCompleted() ? "Mark Unpracticed" : "✔ Mark Practiced" %>
                  </button>
                </form>
              </div>

              <h3 style="font-size: 17px; margin-bottom: 10px;"><%= SecurityUtil.h(q.getQuestion()) %></h3>

              <details style="background: var(--bg-subtle); padding: 12px 14px; border-radius: var(--radius-sm);">
                <summary style="cursor: pointer; font-weight: 600; color: var(--primary); font-size: 13.5px;">Show Model Interview Answer &amp; Tip</summary>
                <p style="font-size: 14px; margin-top: 10px; line-height: 1.65;"><%= SecurityUtil.h(q.getAnswer()) %></p>
                <p style="font-size: 13px; color: var(--success); margin-top: 8px;"><strong>💡 Interview Tip:</strong> <%= SecurityUtil.h(q.getTip()) %></p>
              </details>
            </div>
          <% } %>
        </div>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
