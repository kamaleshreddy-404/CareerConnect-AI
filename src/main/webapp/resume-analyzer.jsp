<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.careerconnect.model.*, com.careerconnect.util.SecurityUtil, java.util.*"%>
<%
    String ctx = request.getContextPath();
    User user = (User) session.getAttribute("user");
    if (user == null) { response.sendRedirect(ctx + "/login.jsp"); return; }

    @SuppressWarnings("unchecked")
    List<ResumeAnalysis> history = (List<ResumeAnalysis>) request.getAttribute("analysisHistory");
    if (history == null) history = Collections.emptyList();
    ResumeAnalysis latest = (ResumeAnalysis) request.getAttribute("latestAnalysis");
    String csrfToken = SecurityUtil.getOrCreateCsrfToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Advanced AI Resume Analyzer - CareerConnect AI</title>
  <link rel="stylesheet" href="<%= ctx %>/css/style.css">
  <script src="<%= ctx %>/js/app.js"></script>
</head>
<body>
  <jsp:include page="/includes/navbar.jsp" />

  <div class="container" style="padding: 36px 24px;">
    <div class="dashboard-layout">
      <jsp:include page="/includes/sidebar.jsp" />

      <main>
        <div style="margin-bottom: 24px;">
          <h1 style="font-size: 28px;">✨ Advanced AI Resume &amp; PDF ATS Analyzer</h1>
          <p style="color: var(--text-muted);">Upload a PDF resume or paste content for keyword scoring, technical skills extraction, section feedback &amp; history</p>
        </div>

        <!-- Upload & Scan Form with Tab Switcher -->
        <div class="card no-print" style="margin-bottom: 28px;">
          <div style="display: flex; gap: 8px; margin-bottom: 18px; background: var(--bg-subtle); padding: 4px; border-radius: var(--radius-md); max-width: 420px;">
            <button type="button" id="tabUploadPdf" onclick="switchAnalyzerMode('pdf')" class="btn btn-primary btn-sm" style="flex: 1;">📄 Upload PDF Resume</button>
            <button type="button" id="tabPasteText" onclick="switchAnalyzerMode('text')" class="btn btn-outline btn-sm" style="flex: 1;">📝 Paste Resume Text</button>
          </div>

          <form id="analyzerForm" action="<%= ctx %>/api/ai-resume" method="POST" enctype="multipart/form-data" onsubmit="const btn = document.getElementById('analyzeSubmitBtn'); if (btn) { btn.disabled = true; btn.textContent = 'Analyzing Resume...'; }">
            <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
            <input type="hidden" name="mode" value="jsp">

            <div class="grid grid-2">
              <div class="form-group">
                <label class="form-label">Target Placement Role</label>
                <select name="targetRole" class="form-control">
                  <option value="Software Engineer">Software Engineer (Java / Full-Stack)</option>
                  <option value="Data Scientist">Data Scientist / Analyst</option>
                  <option value="AI / ML Engineer">AI / Machine Learning Engineer</option>
                  <option value="Cloud DevOps">Cloud Computing / DevOps</option>
                  <option value="Web Developer">Web Developer (React / JS)</option>
                </select>
              </div>
              <div id="pdfUploadGroup" class="form-group">
                <label class="form-label">Upload PDF Resume (Max 5 MB, %PDF- validated)</label>
                <input type="file" id="resumeFileInput" name="resumeFile" accept="application/pdf,.pdf" class="form-control">
              </div>
            </div>

            <div id="pasteTextGroup" class="form-group" style="display: none;">
              <label class="form-label">Paste Resume Text / Skills / Summary</label>
              <textarea id="resumeTextInput" name="resumeText" class="form-control" rows="5" placeholder="Paste your skills, projects, education, and work experience here..."></textarea>
            </div>

            <div class="form-group">
              <label class="form-label">Optional Target Job Description (Improves Custom Keyword Matching)</label>
              <textarea name="jobDescription" class="form-control" rows="2" placeholder="Paste target job requirements (optional)..."></textarea>
            </div>

            <button id="analyzeSubmitBtn" type="submit" class="btn btn-primary btn-lg">Analyze Resume &amp; Save Report</button>
          </form>
        </div>

        <script>
          function switchAnalyzerMode(mode) {
            const pdfGrp = document.getElementById('pdfUploadGroup');
            const txtGrp = document.getElementById('pasteTextGroup');
            const tabPdf = document.getElementById('tabUploadPdf');
            const tabTxt = document.getElementById('tabPasteText');
            const fileIn = document.getElementById('resumeFileInput');
            if (mode === 'pdf') {
              pdfGrp.style.display = 'block';
              txtGrp.style.display = 'none';
              tabPdf.className = 'btn btn-primary btn-sm';
              tabTxt.className = 'btn btn-outline btn-sm';
            } else {
              pdfGrp.style.display = 'none';
              txtGrp.style.display = 'block';
              if (fileIn) fileIn.value = '';
              tabPdf.className = 'btn btn-outline btn-sm';
              tabTxt.className = 'btn btn-primary btn-sm';
            }
          }
        </script>

        <!-- Latest Report Display -->
        <% if (latest != null) { %>
          <div class="card" style="border-top: 4px solid var(--primary); margin-bottom: 28px;">
            <div style="display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 16px; margin-bottom: 20px;">
              <div>
                <span class="tag tag-primary"><%= SecurityUtil.h(latest.getTargetRole()) %></span>
                <span class="tag">Source: <%= SecurityUtil.h(latest.getAnalysisSource()) %></span>
                <h2 style="font-size: 22px; margin-top: 6px;">ATS Report: <%= SecurityUtil.h(latest.getFileName()) %></h2>
              </div>
              <div style="display: flex; align-items: center; gap: 14px;">
                <div style="width: 68px; height: 68px; border-radius: 50%; background: <%= latest.getAtsScore() >= 80 ? "#10b981" : (latest.getAtsScore() >= 60 ? "#f59e0b" : "#ef4444") %>; color: white; display: flex; align-items: center; justify-content: center; font-size: 20px; font-weight: 800;">
                  <%= latest.getAtsScore() %>%
                </div>
                <div class="no-print" style="display: flex; flex-direction: column; gap: 6px;">
                  <% if (latest.getId() > 0) { %>
                    <a href="<%= ctx %>/career/download-analysis-pdf?id=<%= latest.getId() %>" class="btn btn-primary btn-sm">📥 Download Report (.pdf)</a>
                    <a href="<%= ctx %>/career/download-analysis?id=<%= latest.getId() %>" class="btn btn-outline btn-sm">📥 Download Report (.txt)</a>
                  <% } %>
                  <button type="button" onclick="window.print()" class="btn btn-outline btn-sm">🖨️ Print View</button>
                </div>
              </div>
            </div>

            <div class="grid grid-2" style="margin-bottom: 18px;">
              <div>
                <h4 style="font-size: 14.5px; color: var(--success); margin-bottom: 8px;">✔ Matched Keywords</h4>
                <div style="display: flex; flex-wrap: wrap; gap: 6px;">
                  <% if (latest.getMatchedKeywords() != null && !latest.getMatchedKeywords().isBlank()) {
                       for (String kw : latest.getMatchedKeywords().split(",")) { %>
                    <span class="tag tag-success"><%= SecurityUtil.h(kw.trim()) %></span>
                  <% } } else { %><span class="text-muted">None matched</span><% } %>
                </div>
              </div>
              <div>
                <h4 style="font-size: 14.5px; color: var(--danger); margin-bottom: 8px;">⚠ Missing Keywords</h4>
                <div style="display: flex; flex-wrap: wrap; gap: 6px;">
                  <% if (latest.getMissingKeywords() != null && !latest.getMissingKeywords().isBlank()) {
                       for (String kw : latest.getMissingKeywords().split(",")) { %>
                    <span class="tag tag-danger"><%= SecurityUtil.h(kw.trim()) %></span>
                  <% } } else { %><span class="tag tag-success">All core keywords covered!</span><% } %>
                </div>
              </div>
            </div>

            <div style="margin-bottom: 18px;">
              <h4 style="font-size: 14.5px; margin-bottom: 8px;">⚡ Technical Skills Detected</h4>
              <p style="font-size: 13.5px; color: var(--text-muted);"><%= SecurityUtil.h(latest.getTechnicalSkills() != null && !latest.getTechnicalSkills().isBlank() ? latest.getTechnicalSkills() : "No explicit tech stack keywords parsed.") %></p>
            </div>

            <div class="grid grid-2">
              <div style="background: var(--bg-subtle); padding: 14px; border-radius: var(--radius-md);">
                <h4 style="font-size: 14.5px; margin-bottom: 8px;">📑 Section-Wise Feedback</h4>
                <ul style="padding-left: 18px; font-size: 13px;">
                  <% if (latest.getSectionFeedback() != null) { for (String sf : latest.getSectionFeedback().split("\\|")) { %>
                    <li style="margin-bottom: 4px;"><%= SecurityUtil.h(sf) %></li>
                  <% } } %>
                </ul>
              </div>
              <div style="background: var(--bg-subtle); padding: 14px; border-radius: var(--radius-md);">
                <h4 style="font-size: 14.5px; margin-bottom: 8px;">💡 Improvement Suggestions</h4>
                <ul style="padding-left: 18px; font-size: 13px;">
                  <% if (latest.getSuggestions() != null) { for (String s : latest.getSuggestions().split("\\|")) { %>
                    <li style="margin-bottom: 4px;"><%= SecurityUtil.h(s) %></li>
                  <% } } %>
                </ul>
              </div>
            </div>
          </div>
        <% } %>

        <!-- Analysis History -->
        <div class="card">
          <h3 style="font-size: 19px; margin-bottom: 16px; padding-bottom: 10px; border-bottom: 1px solid var(--border-color);">
            📜 Resume Analysis History
          </h3>
          <% if (!history.isEmpty()) { %>
            <div class="table-wrap">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Resume / Input</th>
                    <th>Target Role</th>
                    <th>ATS Score</th>
                    <th>Engine</th>
                    <th>Date</th>
                    <th>Report</th>
                  </tr>
                </thead>
                <tbody>
                  <% for (ResumeAnalysis ra : history) { %>
                    <tr>
                      <td style="font-weight: 600;"><%= SecurityUtil.h(ra.getFileName()) %></td>
                      <td><%= SecurityUtil.h(ra.getTargetRole()) %></td>
                      <td><span class="tag tag-primary"><%= ra.getAtsScore() %>/100</span></td>
                      <td><span class="tag"><%= SecurityUtil.h(ra.getAnalysisSource()) %></span></td>
                      <td><%= ra.getAnalyzedAt() != null ? ra.getAnalyzedAt().toString().substring(0, 10) : "" %></td>
                      <td style="display: flex; gap: 6px; flex-wrap: wrap;">
                        <a href="<%= ctx %>/resume-analyzer.jsp?viewId=<%= ra.getId() %>" class="btn btn-outline btn-sm">View</a>
                        <a href="<%= ctx %>/career/download-analysis-pdf?id=<%= ra.getId() %>" class="btn btn-outline btn-sm">PDF</a>
                        <a href="<%= ctx %>/career/download-analysis?id=<%= ra.getId() %>" class="btn btn-outline btn-sm">TXT</a>
                        <form action="<%= ctx %>/career/analysis/delete" method="POST" style="display: inline;" onsubmit="return confirm('Delete this saved analysis report?');">
                          <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                          <input type="hidden" name="analysisId" value="<%= ra.getId() %>">
                          <button type="submit" class="btn btn-danger btn-sm">Delete</button>
                        </form>
                      </td>
                    </tr>
                  <% } %>
                </tbody>
              </table>
            </div>
          <% } else { %>
            <div class="empty-state">No previous scans recorded yet. Run your first scan above!</div>
          <% } %>
        </div>

      </main>
    </div>
  </div>
  <jsp:include page="/includes/footer.jsp" />
</body>
</html>
