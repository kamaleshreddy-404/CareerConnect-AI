<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    String category = (String) request.getAttribute("prepCategory");
    if (category == null || category.isBlank()) category = "ALL";
    String difficulty = (String) request.getAttribute("prepDifficulty");
    if (difficulty == null || difficulty.isBlank()) difficulty = "ALL";

    @SuppressWarnings("unchecked")
    List<InterviewQuestion> questions = (List<InterviewQuestion>) request.getAttribute("prepQuestions");
    if (questions == null) questions = Collections.emptyList();
    @SuppressWarnings("unchecked")
    List<String> categories = (List<String>) request.getAttribute("prepCategories");
    if (categories == null) categories = Arrays.asList("ALL", "JAVA", "OOP", "SQL", "JDBC", "SERVLETS", "JSP", "HTML", "CSS", "JAVASCRIPT", "REACT", "APTITUDE", "HR");
    int prepPct = request.getAttribute("prepPct") instanceof Integer ? (Integer) request.getAttribute("prepPct") : 0;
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
        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 20px;">
          <div>
            <h1 style="font-size: 28px;">🎤 Interview Preparation Hub</h1>
            <p style="color: var(--text-muted);">12 technical &amp; HR tracks with model answers, difficulty levels, and interactive MCQ practice mode</p>
          </div>
          <div class="card" style="padding: 14px 20px; min-width: 230px;">
            <div style="display: flex; justify-content: space-between; font-size: 13px; margin-bottom: 6px;">
              <strong>Overall Progress</strong>
              <span style="color: var(--success); font-weight: 800;"><%= prepPct %>%</span>
            </div>
            <div class="progress-track">
              <div class="progress-fill" style="width: <%= prepPct %>%; background: var(--success);"></div>
            </div>
          </div>
        </div>

        <!-- Category & Difficulty Filters -->
        <div style="display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 14px;">
          <% for (String cat : categories) { %>
            <a href="<%= ctx %>/interview-prep.jsp?category=<%= cat %>&amp;difficulty=<%= SecurityUtil.h(difficulty) %>" class="btn <%= cat.equalsIgnoreCase(category) ? "btn-primary" : "btn-outline" %> btn-sm">
              <%= "ALL".equals(cat) ? "All Topics" : cat %>
            </a>
          <% } %>
        </div>

        <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 20px;">
          <div style="display: flex; gap: 8px; flex-wrap: wrap;">
            <% for (String diff : new String[]{"ALL", "EASY", "MEDIUM", "HARD"}) { %>
              <a href="<%= ctx %>/interview-prep.jsp?category=<%= SecurityUtil.h(category) %>&amp;difficulty=<%= diff %>" class="btn <%= diff.equalsIgnoreCase(difficulty) ? "btn-primary" : "btn-outline" %> btn-sm">
                <%= "ALL".equals(diff) ? "All Levels" : ("EASY".equals(diff) ? "Beginner" : ("MEDIUM".equals(diff) ? "Intermediate" : "Advanced")) %>
              </a>
            <% } %>
          </div>
          <div id="mcqScoreBanner" class="tag tag-primary" style="font-size: 13px; padding: 6px 12px;">
            Interactive MCQ Score: <strong id="mcqCorrectCount">0</strong> / <strong id="mcqAttemptedCount">0</strong> answered
          </div>
        </div>

        <% if (!questions.isEmpty()) { %>
        <div style="display: flex; flex-direction: column; gap: 16px;">
          <% int qIdx = 0; for (InterviewQuestion q : questions) { qIdx++; %>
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
                  <input type="hidden" name="difficulty" value="<%= SecurityUtil.h(difficulty) %>">
                  <button type="submit" class="btn <%= q.isCompleted() ? "btn-outline" : "btn-success" %> btn-sm">
                    <%= q.isCompleted() ? "Mark Unpracticed" : "✔ Mark Practiced" %>
                  </button>
                </form>
              </div>

              <h3 style="font-size: 17px; margin-bottom: 12px;"><%= qIdx %>. <%= SecurityUtil.h(q.getQuestion()) %></h3>

              <% if (q.getOptions() != null && !q.getOptions().isEmpty()) { %>
                <div class="mcq-block" data-correct="<%= q.getCorrectOptionIndex() %>" style="margin-bottom: 12px; display: flex; flex-direction: column; gap: 6px;">
                  <% for (int oi = 0; oi < q.getOptions().size(); oi++) { %>
                    <button type="button" onclick="checkMcqOption(this, <%= oi %>, <%= q.getCorrectOptionIndex() %>)" class="btn btn-outline btn-sm" style="justify-content: flex-start; text-align: left; white-space: normal;">
                      <strong><%= (char)('A' + oi) %>.</strong> <%= SecurityUtil.h(q.getOptions().get(oi)) %>
                    </button>
                  <% } %>
                  <div class="mcq-feedback" style="font-size: 13px; margin-top: 4px; display: none;"></div>
                </div>
              <% } %>

              <details style="background: var(--bg-subtle); padding: 12px 14px; border-radius: var(--radius-sm);">
                <summary style="cursor: pointer; font-weight: 600; color: var(--primary); font-size: 13.5px;">Show Model Interview Answer &amp; Tip</summary>
                <p style="font-size: 14px; margin-top: 10px; line-height: 1.65;"><%= SecurityUtil.h(q.getAnswer()) %></p>
                <p style="font-size: 13px; color: var(--success); margin-top: 8px;"><strong>💡 Interview Tip:</strong> <%= SecurityUtil.h(q.getTip()) %></p>
              </details>
            </div>
          <% } %>
        </div>
        <script>
          let mcqAttempted = 0, mcqCorrect = 0;
          function checkMcqOption(btn, chosen, correct) {
            const box = btn.closest('.mcq-block');
            if (!box || box.dataset.answered === '1') return;
            box.dataset.answered = '1';
            mcqAttempted++;
            const btns = box.querySelectorAll('button');
            btns.forEach((b, i) => {
              b.disabled = true;
              if (i === correct) { b.className = 'btn btn-success btn-sm'; b.style.justifyContent = 'flex-start'; b.style.whiteSpace = 'normal'; }
              else if (i === chosen && chosen !== correct) { b.className = 'btn btn-danger btn-sm'; b.style.justifyContent = 'flex-start'; b.style.whiteSpace = 'normal'; }
            });
            const fb = box.querySelector('.mcq-feedback');
            fb.style.display = 'block';
            if (chosen === correct) {
              mcqCorrect++;
              fb.style.color = 'var(--success)';
              fb.textContent = '✔ Correct! Click "Mark Practiced" to save progress.';
            } else {
              fb.style.color = 'var(--danger)';
              fb.textContent = '✘ Incorrect. Correct answer is Option ' + String.fromCharCode(65 + correct) + '.';
            }
            document.getElementById('mcqCorrectCount').textContent = mcqCorrect;
            document.getElementById('mcqAttemptedCount').textContent = mcqAttempted;
          }
        </script>
        <% } else { %>
          <div class="card empty-state">
            <h3>No questions match that category &amp; difficulty filter.</h3>
            <a href="<%= ctx %>/interview-prep.jsp" class="btn btn-primary" style="margin-top: 12px;">Show All Questions</a>
          </div>
        <% } %>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
