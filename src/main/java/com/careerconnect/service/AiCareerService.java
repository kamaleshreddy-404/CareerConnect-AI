package com.careerconnect.service;

import com.careerconnect.dao.*;
import com.careerconnect.model.*;
import com.careerconnect.util.AiIntegrationClient;
import com.google.gson.Gson;

import java.util.*;

public class AiCareerService {
    private final UserDAO userDAO = new UserDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final ResumeDAO resumeDAO = new ResumeDAO();
    private final CareerIntelligenceDAO ciDAO = new CareerIntelligenceDAO();
    private final Gson gson = new Gson();

    private static final Map<String, List<String>> ROLE_SKILLS_MAP = new LinkedHashMap<>();
    private static final List<InterviewQuestion> QUESTION_BANK = new ArrayList<>();

    static {
        ROLE_SKILLS_MAP.put("Software Engineer", Arrays.asList("java", "spring boot", "react", "mysql", "sql", "rest api", "git", "data structures", "oops", "servlets", "javascript", "docker"));
        ROLE_SKILLS_MAP.put("Data Scientist", Arrays.asList("python", "sql", "mysql", "machine learning", "data analysis", "pandas", "tableau", "statistics", "scikit-learn", "git"));
        ROLE_SKILLS_MAP.put("AI / ML Engineer", Arrays.asList("python", "machine learning", "deep learning", "nlp", "pytorch", "tensorflow", "rest api", "sql", "git", "statistics"));
        ROLE_SKILLS_MAP.put("Cloud DevOps", Arrays.asList("aws", "docker", "kubernetes", "linux", "ci/cd", "terraform", "python", "git", "mysql", "bash"));
        ROLE_SKILLS_MAP.put("Web Developer", Arrays.asList("html/css/js", "html", "css", "javascript", "react", "rest api", "java", "servlets", "mysql", "git"));

        // Curated Interview Preparation Question Bank (12 Categories, Beginner/Intermediate/Advanced + MCQs)
        QUESTION_BANK.add(new InterviewQuestion("JAVA_1", "JAVA", "MEDIUM",
                "How does HashMap work internally in Java 8+, and what happens when collisions occur?",
                "HashMap hashes the key's hashCode() using a spread function to compute a bucket index. On collisions, entries are stored in a linked list; in Java 8+, when a bucket exceeds TREEIFY_THRESHOLD (8) and capacity >= 64, the list converts into a balanced Red-Black tree (O(log n) lookup).",
                "Always mention equals() and hashCode() contract + Java 8 treeification.",
                Arrays.asList("Buckets convert to Red-Black tree at threshold 8 (capacity >= 64)", "Keys are always sorted automatically by Comparator", "HashMap rejects null keys completely", "Lookup is always O(n) worst case in Java 8"), 0));
        QUESTION_BANK.add(new InterviewQuestion("JAVA_2", "JAVA", "EASY",
                "What is the difference between String, StringBuilder, and StringBuffer?",
                "String is immutable and thread-safe. StringBuilder is mutable and faster for single-threaded string concatenation. StringBuffer is mutable and synchronized (thread-safe).",
                "Give a real example like building dynamic SQL or CSV strings inside loops.",
                Arrays.asList("String is mutable; StringBuilder is immutable", "StringBuilder is unsynchronized & fast; StringBuffer is synchronized", "StringBuffer is only for numeric conversion", "String and StringBuilder share the same constant pool"), 1));
        QUESTION_BANK.add(new InterviewQuestion("JAVA_3", "JAVA", "MEDIUM",
                "Explain Servlet lifecycle methods and how Session Management works in Java EE / Jakarta EE.",
                "Servlet container calls init() once, service()/doGet()/doPost() per request on worker threads, and destroy() on shutdown. HttpSession tracks state via JSESSIONID HttpOnly cookies.",
                "Mention thread-safety: never store mutable request state in Servlet instance fields.",
                Arrays.asList("init(), service(), destroy() managed by container", "compile(), link(), free() managed by JVM", "doStart(), doLoop(), doExit()", "start(), execute(), finalize()"), 0));
        QUESTION_BANK.add(new InterviewQuestion("JAVA_4", "JAVA", "HARD",
                "How do JDBC PreparedStatements prevent SQL Injection compared to Statement?",
                "PreparedStatement pre-compiles the SQL structure on the database server and sends parameter values separately as typed literals, preventing injected quotes or SQL operators from altering query syntax.",
                "Reference your own DAO layer implementation in CareerConnect AI.",
                Arrays.asList("By encrypting table names in XML", "By compiling SQL separately from bound parameters", "By escaping only double quotes on the browser", "By disabling SELECT queries"), 1));

        QUESTION_BANK.add(new InterviewQuestion("OOP_1", "OOP", "EASY",
                "What is the difference between Method Overloading and Method Overriding in Java OOP?",
                "Overloading (compile-time polymorphism) uses the same method name with different parameter lists within a class. Overriding (runtime polymorphism) redefines an inherited method with the same signature in a subclass.",
                "Mention dynamic method dispatch and @Override annotation.",
                Arrays.asList("Overloading is runtime; Overriding is compile-time", "Overloading changes parameter signature; Overriding redefines inherited behavior at runtime", "Private methods can be overridden in subclasses", "Static methods participate in dynamic overriding"), 1));
        QUESTION_BANK.add(new InterviewQuestion("OOP_2", "OOP", "MEDIUM",
                "When should you prefer an Interface over an Abstract Class in Java?",
                "Use an Interface to define a capability contract across unrelated classes (supports multiple implementation). Use an Abstract Class when subclasses share common state, constructors, or partial default implementation.",
                "Tie to DAO / Service / Servlet Filter interfaces.",
                Arrays.asList("A class can extend multiple abstract classes but implement one interface", "Interfaces support multiple inheritance of type/behavior contracts", "Abstract classes cannot declare constructors", "Interfaces automatically hold mutable instance state"), 1));

        QUESTION_BANK.add(new InterviewQuestion("SQL_1", "SQL", "EASY",
                "Difference between INNER JOIN, LEFT JOIN, and self-join in MySQL?",
                "INNER JOIN returns rows matching in both tables. LEFT JOIN returns all rows from the left table and matched rows (or NULL) from the right table. Self-join joins a table to itself using aliases.",
                "Draw or explain using jobs + applications tables.",
                Arrays.asList("INNER JOIN keeps unmatched rows from both sides", "LEFT JOIN preserves all rows from the left table even without matches", "Self-join requires two physically separate schemas", "INNER JOIN cannot join on foreign keys"), 1));
        QUESTION_BANK.add(new InterviewQuestion("SQL_2", "SQL", "MEDIUM",
                "How do database indexes improve SELECT performance and what is their trade-off?",
                "B-Tree indexes speed up WHERE, JOIN, and ORDER BY lookups from O(n) table scans to O(log n). Trade-offs are extra disk storage and slightly slower INSERT/UPDATE/DELETE operations.",
                "Cite composite indexes like (user_id, is_read) on notifications.",
                Arrays.asList("Indexes speed up reads (O(log n)) while adding slight write/storage overhead", "Indexes speed up INSERTs and eliminate disk usage", "Every column should always be indexed individually", "B-Tree indexes cannot be used for range queries"), 0));
        QUESTION_BANK.add(new InterviewQuestion("SQL_3", "SQL", "HARD",
                "Explain ACID properties and how UNIQUE constraints + transactions enforce data integrity.",
                "Atomicity, Consistency, Isolation, Durability guarantee reliable DB transactions. Composite UNIQUE constraints (e.g., unique_application(job_id, user_id)) prevent duplicate rows even under concurrent requests.",
                "Highlight how CareerConnect AI prevents duplicate job applications at both service & DB levels.",
                Arrays.asList("ACID stands for Asynchronous, Cached, Indexed, Distributed", "Atomicity ensures all statements in a transaction commit or rollback together", "Transactions automatically replace primary keys", "UNIQUE constraints allow unlimited duplicate pairs"), 1));

        QUESTION_BANK.add(new InterviewQuestion("JDBC_1", "JDBC", "MEDIUM",
                "What are the standard steps to execute a parameterized query safely in JDBC?",
                "Obtain Connection -> create PreparedStatement -> bind typed parameters (`setString`/`setInt`) -> executeQuery/executeUpdate -> map ResultSet -> close resources using try-with-resources.",
                "Mention connection leakage prevention via try-with-resources and finally blocks.",
                Arrays.asList("Concatenate user strings inside Statement.executeQuery()", "Use PreparedStatement with placeholders (?) and try-with-resources", "Keep a single global ResultSet open across HTTP threads", "Skip closing Connections to improve speed"), 1));
        QUESTION_BANK.add(new InterviewQuestion("JDBC_2", "JDBC", "HARD",
                "How do you handle multi-table atomic writes in JDBC?",
                "Disable auto-commit via `conn.setAutoCommit(false)`, execute the dependent statements inside try, call `conn.commit()` on success, and `conn.rollback()` on any SQLException.",
                "Cite saving primary resumes or recording interview feedback in CareerConnect AI.",
                Arrays.asList("setAutoCommit(false), execute updates, then commit() or rollback()", "Run separate connections with sleep() between queries", "Ignore SQLException until the next request", "Use Statement batching without rollback"), 0));

        QUESTION_BANK.add(new InterviewQuestion("SERVLETS_1", "SERVLETS", "MEDIUM",
                "What is the difference between `RequestDispatcher.forward()` and `HttpServletResponse.sendRedirect()`?",
                "`forward()` performs a server-side handoff keeping the same HTTP request, attributes, and URL. `sendRedirect()` sends a 302 response telling the browser to make a new GET request (Post/Redirect/Get pattern).",
                "Explain Post/Redirect/Get (PRG) to avoid duplicate form submissions.",
                Arrays.asList("forward() preserves request attributes server-side; sendRedirect() triggers a new browser request", "sendRedirect() keeps all request attributes automatically", "forward() can redirect directly to external domains", "Both require client-side JavaScript"), 0));
        QUESTION_BANK.add(new InterviewQuestion("SERVLETS_2", "SERVLETS", "MEDIUM",
                "How does `@WebFilter` work for Authentication and Security Headers in Jakarta Servlet 6?",
                "A Filter intercepts matching URL patterns before the target Servlet/JSP (`chain.doFilter()`). AuthFilter verifies the logged-in user and role; SecurityHeaderFilter sets response headers and validates CSRF tokens.",
                "Reference AuthFilter and SecurityHeaderFilter in this codebase.",
                Arrays.asList("Filters only run after JSP compilation completes", "Filter intercepts requests before Servlets/JSPs via FilterChain.doFilter()", "Filters replace HttpServlet completely", "Filters disable cookies"), 1));

        QUESTION_BANK.add(new InterviewQuestion("JSP_1", "JSP", "EASY",
                "What happens internally when Tomcat serves a JSP page for the first time?",
                "Tomcat translates the `.jsp` file into a Java HttpServlet source file, compiles it into bytecode (`.class`), initializes it, and caches it for subsequent requests.",
                "Contrast JSP presentation responsibility vs Servlet controller responsibility (MVC Rule).",
                Arrays.asList("JSP is executed purely in the user browser like JS", "Container translates JSP into a Java Servlet, compiles it, and executes it", "JSP directly replaces JDBC drivers", "Every HTML file is compiled to a Servlet"), 1));
        QUESTION_BANK.add(new InterviewQuestion("JSP_2", "JSP", "MEDIUM",
                "Why should JSP pages avoid direct SQL/DAO logic and always escape dynamic output?",
                "Keeping business/DB logic in Services/Servlets preserves MVC separation of concerns and testability, while HTML-escaping user values (`SecurityUtil.h(...)`) prevents Cross-Site Scripting (XSS).",
                "Mention MVC cleanly and XSS defense-in-depth.",
                Arrays.asList("Scriptlets run faster when mixed with SQL connections", "MVC separation makes layers maintainable and HTML-escaping prevents XSS", "JSP automatically encrypts all SQL strings", "Escaping prevents CSS from loading"), 1));

        QUESTION_BANK.add(new InterviewQuestion("HTML_1", "HTML", "EASY",
                "Why are semantic HTML5 landmarks (`header`, `nav`, `main`, `section`, `footer`) important?",
                "Semantic tags convey document structure to screen readers, accessibility tools, and search engines, improving SEO and maintainability over nested `<div>` tags.",
                "Mention ARIA labels and accessible form `<label>` associations.",
                Arrays.asList("They are strictly required for CSS Grid to compile", "They improve accessibility (a11y), SEO, and code readability", "They replace JavaScript event listeners", "Browsers refuse to render divs inside main"), 1));
        QUESTION_BANK.add(new InterviewQuestion("CSS_1", "CSS", "MEDIUM",
                "How do CSS Custom Properties (`--primary`, `[data-theme=\"dark\"]`) enable instant Dark/Light theming?",
                "Defining color tokens under `:root` and overriding them under `[data-theme=\"dark\"]` updates the whole UI instantly when the root attribute changes, alongside `color-scheme` for native controls.",
                "Cite how `--bg-main` and `color-scheme: dark` style cards and `<select>` dropdowns.",
                Arrays.asList("CSS variables allow instant runtime theme switching without reloading stylesheets", "CSS variables must be recompiled by Maven on each toggle", "Dark mode requires duplicating every CSS file", "`color-scheme` has no effect on form controls"), 0));

        QUESTION_BANK.add(new InterviewQuestion("JAVASCRIPT_1", "JAVASCRIPT", "MEDIUM",
                "Explain Event Loop, Promises, and `async/await` when calling backend APIs with `fetch()`.",
                "`fetch()` returns a Promise handled asynchronously via microtasks without blocking the UI thread. `async/await` provides synchronous-looking error handling (`try/catch`) while checking `response.ok`.",
                "Mention checking `response.ok` because HTTP 404/500 does not reject `fetch()`.",
                Arrays.asList("fetch() blocks the main thread until TCP closes", "fetch() returns a Promise resolved asynchronously; check response.ok for HTTP errors", "async/await runs JavaScript inside MySQL", "Promises skip microtask queues"), 1));
        QUESTION_BANK.add(new InterviewQuestion("REACT_1", "REACT", "MEDIUM",
                "How do `React.useState` and `React.useEffect` manage UI state in component-driven widgets?",
                "`useState` stores reactive component state triggering re-renders on update, while `useEffect` handles side effects like initial API fetches with a dependency array to prevent infinite loops.",
                "Reference the React ATS Resume & Analytics widgets in `js/components.js`.",
                Arrays.asList("useState mutates variables without triggering re-render", "useEffect with `[]` dependency runs once on mount; useState triggers re-renders", "React replaces HTTP REST endpoints completely", "Props are mutable inside child components"), 1));

        QUESTION_BANK.add(new InterviewQuestion("HR_1", "HR", "EASY",
                "Tell me about a challenging technical bug you solved in your project.",
                "Use the STAR method (Situation, Task, Action, Result). Example: Fixing static vs dynamic resume download routing, dark-mode contrast accessibility, and adding %PDF- magic byte validation + ownership checks.",
                "Keep answers structured to ~90 seconds with measurable outcome.",
                Arrays.asList("Blame external libraries without explaining root cause", "Use STAR format highlighting root cause analysis, security/architecture fix, and test verification", "Read source code line-by-line for 10 minutes", "Skip describing how you tested the fix"), 1));
        QUESTION_BANK.add(new InterviewQuestion("HR_2", "HR", "EASY",
                "Where do you see yourself in 2-3 years as a Software Engineer?",
                "Focus on deepening backend/cloud architecture skills, mentoring junior peers, and shipping reliable, scalable customer-facing products.",
                "Align your growth goals with the company's engineering stack.",
                Arrays.asList("Focus only on switching roles immediately", "Connect your technical mastery (Java, SQL, Cloud) and ownership with team growth", "Say you have no career goals", "Claim you already know everything"), 1));

        QUESTION_BANK.add(new InterviewQuestion("APT_1", "APTITUDE", "EASY",
                "A server handles 120 requests/sec. After query indexing improves latency by 40%, how many requests/sec can the same worker pool handle proportionally?",
                "Time per request drops to 60% (0.6x) of original. Throughput becomes 120 / 0.6 = 200 requests/sec (+66.7% throughput).",
                "Watch out for inverse relationship between latency and throughput!",
                Arrays.asList("160 requests/sec", "168 requests/sec", "200 requests/sec", "240 requests/sec"), 2));
        QUESTION_BANK.add(new InterviewQuestion("APT_2", "APTITUDE", "MEDIUM",
                "If 3 developers complete a module in 8 days, how many days will 4 developers take at the same pace?",
                "Total work = 3 * 8 = 24 developer-days. With 4 developers: 24 / 4 = 6 days.",
                "Always convert to total person-days first.",
                Arrays.asList("5 days", "6 days", "7 days", "10.5 days"), 1));
    }

    public ResumeAnalysis analyzeResume(int userId, Integer resumeId, String fileName, String resumeText, String targetRole) {
        return analyzeResume(userId, resumeId, fileName, resumeText, targetRole, null);
    }

    public ResumeAnalysis analyzeResume(int userId, Integer resumeId, String fileName, String resumeText, String targetRole, String jobDescription) {
        if (targetRole == null || targetRole.trim().isEmpty()) {
            targetRole = "Software Engineer";
        }
        String textToScan = (resumeText == null) ? "" : resumeText.trim();
        if (textToScan.isEmpty()) {
            // Pull skills/projects from user profile if text wasn't extracted
            List<String> profileSkills = userDAO.getUserSkills(userId);
            textToScan = String.join(", ", profileSkills);
        }
        String lowerText = textToScan.toLowerCase();

        LinkedHashSet<String> expectedSet = new LinkedHashSet<>(resolveKeywordsForRole(targetRole));
        if (jobDescription != null && !jobDescription.isBlank()) {
            String jdLower = jobDescription.toLowerCase();
            List<String> extraCatalog = Arrays.asList("java", "spring boot", "servlets", "jsp", "jdbc", "react", "javascript",
                    "html", "css", "mysql", "sql", "python", "machine learning", "aws", "docker", "kubernetes", "git", "rest api", "junit", "maven", "figma", "flutter", "tableau");
            for (String token : extraCatalog) {
                if (jdLower.contains(token)) expectedSet.add(token);
            }
        }
        List<String> expectedKeywords = new ArrayList<>(expectedSet);
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String kw : expectedKeywords) {
            if (lowerText.contains(kw.toLowerCase())) {
                matched.add(kw);
            } else {
                missing.add(kw);
            }
        }

        // Detect all technical skills present in resume text
        List<String> techVocab = Arrays.asList("Java", "Spring Boot", "Servlets", "JSP", "JDBC", "React", "JavaScript",
                "HTML", "CSS", "MySQL", "SQL", "Python", "Machine Learning", "AWS", "Docker", "Kubernetes", "Git", "REST API", "JUnit", "Maven");
        List<String> detectedSkills = new ArrayList<>();
        for (String skill : techVocab) {
            if (lowerText.contains(skill.toLowerCase())) {
                detectedSkills.add(skill);
            }
        }

        int keywordScore = expectedKeywords.isEmpty() ? 50 : (int) Math.round(((double) matched.size() / expectedKeywords.size()) * 75.0);
        int sectionBonus = 0;
        List<String> sectionFeedback = new ArrayList<>();
        if (lowerText.contains("education") || lowerText.contains("b.tech") || lowerText.contains("cgpa") || lowerText.contains("university")) {
            sectionBonus += 7;
            sectionFeedback.add("Education: Present with academic credentials.");
        } else {
            sectionFeedback.add("Education: Add degree, institution, graduation year, and CGPA.");
        }
        if (lowerText.contains("experience") || lowerText.contains("intern") || lowerText.contains("developer")) {
            sectionBonus += 7;
            sectionFeedback.add("Experience: Work/internship history detected.");
        } else {
            sectionFeedback.add("Experience: Highlight internships, open-source contributions, or relevant roles.");
        }
        if (lowerText.contains("project") || lowerText.contains("github") || lowerText.contains("built") || lowerText.contains("developed")) {
            sectionBonus += 6;
            sectionFeedback.add("Projects: Technical project implementation evidence found.");
        } else {
            sectionFeedback.add("Projects: Include 2-3 technical projects with live/GitHub links.");
        }
        if (lowerText.matches(".*\\d+%.*") || lowerText.contains("reduced") || lowerText.contains("improved") || lowerText.contains("increased")) {
            sectionBonus += 5;
            sectionFeedback.add("Impact Metrics: Quantified achievements detected.");
        } else {
            sectionFeedback.add("Impact Metrics: Quantify results (e.g., 'Reduced SQL latency by 35%').");
        }

        int ruleScore = Math.max(25, Math.min(98, keywordScore + sectionBonus));
        String analysisSource = "RULE_BASED_ATS";
        List<String> suggestions = new ArrayList<>();

        if (!missing.isEmpty()) {
            suggestions.add("Add missing role keywords where truthful to your experience: " + String.join(", ", missing));
        }
        suggestions.add("Place core technical skills near the top in a single-column ATS-friendly layout.");
        if (textToScan.length() < 250) {
            suggestions.add("Provide full project descriptions and responsibilities (current input is short).");
        }

        // Optional external Gemini AI augmentation if GEMINI_API_KEY env var is present
        Map<String, Object> aiResult = AiIntegrationClient.generateResumeInsights(textToScan, targetRole);
        if (aiResult != null) {
            analysisSource = String.valueOf(aiResult.getOrDefault("analysisSource", "GEMINI_AI"));
            Object aiScoreObj = aiResult.get("score");
            if (aiScoreObj instanceof Number) {
                ruleScore = Math.max(10, Math.min(100, ((Number) aiScoreObj).intValue()));
            }
            if (aiResult.get("suggestions") instanceof List<?>) {
                suggestions.clear();
                for (Object s : (List<?>) aiResult.get("suggestions")) {
                    suggestions.add(String.valueOf(s));
                }
            }
        }

        ResumeAnalysis ra = new ResumeAnalysis();
        ra.setUserId(userId);
        ra.setResumeId(resumeId);
        ra.setFileName(fileName != null ? fileName : "Pasted Resume Text");
        ra.setTargetRole(targetRole);
        ra.setAtsScore(ruleScore);
        ra.setMatchedKeywords(String.join(",", matched));
        ra.setMissingKeywords(String.join(",", missing));
        ra.setTechnicalSkills(String.join(", ", detectedSkills));
        ra.setSectionFeedback(String.join("|", sectionFeedback));
        ra.setSuggestions(String.join("|", suggestions));
        ra.setAnalysisSource(analysisSource);

        if (userId > 0) {
            resumeDAO.saveResumeAnalysis(ra);
        }
        return ra;
    }

    public List<ResumeAnalysis> getAnalysisHistory(int userId) {
        return resumeDAO.getAnalysisHistory(userId);
    }

    public ResumeAnalysis getAnalysisById(int id, int userId) {
        return resumeDAO.getAnalysisById(id, userId);
    }

    public boolean deleteAnalysis(int id, int userId) {
        return resumeDAO.deleteAnalysis(id, userId);
    }

    public List<String> buildAnalysisReportLines(ResumeAnalysis ra) {
        List<String> lines = new ArrayList<>();
        lines.add("Target Role: " + ra.getTargetRole());
        lines.add("File Scanned: " + ra.getFileName());
        lines.add("ATS Score: " + ra.getAtsScore() + "/100");
        lines.add("Analysis Engine: " + ra.getAnalysisSource());
        lines.add("Analyzed At: " + ra.getAnalyzedAt());
        lines.add("");
        lines.add("Matched Keywords: " + ra.getMatchedKeywords());
        lines.add("Missing Keywords: " + ra.getMissingKeywords());
        lines.add("Technical Skills Detected: " + ra.getTechnicalSkills());
        lines.add("");
        lines.add("Section-wise Feedback:");
        if (ra.getSectionFeedback() != null) {
            for (String s : ra.getSectionFeedback().split("\\|")) {
                if (!s.isBlank()) lines.add("  - " + s.trim());
            }
        }
        lines.add("");
        lines.add("Improvement Suggestions:");
        if (ra.getSuggestions() != null) {
            for (String s : ra.getSuggestions().split("\\|")) {
                if (!s.isBlank()) lines.add("  * " + s.trim());
            }
        }
        return lines;
    }

    public int calculateJobMatchScore(int userId, Job job) {
        if (job == null) return 60;
        List<String> userSkills = userDAO.getUserSkills(userId);
        Resume primary = resumeDAO.getPrimaryResume(userId);
        String resumeText = primary != null && primary.getExtractedText() != null ? primary.getExtractedText().toLowerCase() : "";

        Set<String> candidateTokens = new HashSet<>();
        for (String s : userSkills) candidateTokens.add(s.toLowerCase().trim());

        List<String> required = extractJobRequiredSkills(job);
        if (required.isEmpty()) return 72;

        int hits = 0;
        for (String req : required) {
            String low = req.toLowerCase();
            if (candidateTokens.stream().anyMatch(c -> c.contains(low) || low.contains(c)) || resumeText.contains(low)) {
                hits++;
            }
        }
        int pct = (int) Math.round(((double) hits / required.size()) * 100.0);
        return Math.max(25, Math.min(98, pct));
    }

    public List<JobRecommendation> getPersonalizedRecommendations(int userId) {
        List<Job> activeJobs = jobDAO.getAllJobs();
        List<String> userSkills = userDAO.getUserSkills(userId);
        User user = userDAO.getUserById(userId);
        Resume primary = resumeDAO.getPrimaryResume(userId);
        String resumeText = primary != null && primary.getExtractedText() != null ? primary.getExtractedText().toLowerCase() : "";
        String bio = (user != null && user.getBio() != null) ? user.getBio().toLowerCase() : "";

        List<JobRecommendation> recommendations = new ArrayList<>();
        for (Job job : activeJobs) {
            List<String> reqSkills = extractJobRequiredSkills(job);
            List<String> matched = new ArrayList<>();
            List<String> missing = new ArrayList<>();

            for (String req : reqSkills) {
                String low = req.toLowerCase();
                boolean has = userSkills.stream().anyMatch(u -> u.equalsIgnoreCase(req) || u.toLowerCase().contains(low) || low.contains(u.toLowerCase()))
                        || resumeText.contains(low)
                        || bio.contains(low);
                if (has) matched.add(req);
                else missing.add(req);
            }

            int matchPct = reqSkills.isEmpty() ? 50 : (int) Math.round(((double) matched.size() / reqSkills.size()) * 100.0);
            if (!bio.isEmpty() && job.getCategoryName() != null && bio.contains(job.getCategoryName().toLowerCase().split(" ")[0])) {
                matchPct = Math.min(99, matchPct + 8);
            }
            if (user != null && user.getLocation() != null && !user.getLocation().isBlank() && job.getLocation() != null) {
                String uLoc = user.getLocation().toLowerCase();
                String jLoc = job.getLocation().toLowerCase();
                if (jLoc.contains("remote") || jLoc.contains(uLoc.split(",")[0].trim())) {
                    matchPct = Math.min(99, matchPct + 5);
                }
            }

            String explanation = matched.isEmpty()
                    ? "Matches your engineering domain (" + job.getCategoryName() + "); learning " + String.join(", ", missing) + " will raise readiness."
                    : "Matched " + matched.size() + " of " + reqSkills.size() + " core skills (" + String.join(", ", matched) + ") for " + job.getTitle() + ".";

            JobRecommendation rec = new JobRecommendation();
            rec.setUserId(userId);
            rec.setJobId(job.getId());
            rec.setMatchPercentage(matchPct);
            rec.setMatchedSkills(String.join(", ", matched));
            rec.setMissingSkills(String.join(", ", missing));
            rec.setExplanation(explanation);
            rec.setJob(job);
            rec.setMatchedSkillList(matched);
            rec.setMissingSkillList(missing);
            recommendations.add(rec);
        }

        recommendations.sort((a, b) -> Integer.compare(b.getMatchPercentage(), a.getMatchPercentage()));
        if (userId > 0 && !recommendations.isEmpty()) {
            ciDAO.saveRecommendations(userId, recommendations);
        }
        return recommendations;
    }

    public SkillGapReport analyzeSkillGap(int userId, String targetRole, Integer jobId) {
        List<String> userSkills = userDAO.getUserSkills(userId);
        List<String> requiredSkills;
        String resolvedRole = targetRole;

        if (jobId != null && jobId > 0) {
            Job job = jobDAO.getJobById(jobId);
            if (job != null) {
                resolvedRole = job.getTitle() + " @ " + job.getCompanyName();
                requiredSkills = extractJobRequiredSkills(job);
            } else {
                requiredSkills = resolveKeywordsForRole(targetRole);
            }
        } else {
            if (resolvedRole == null || resolvedRole.trim().isEmpty()) resolvedRole = "Software Engineer";
            requiredSkills = resolveKeywordsForRole(resolvedRole);
        }

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String req : requiredSkills) {
            boolean has = userSkills.stream().anyMatch(u -> u.equalsIgnoreCase(req) || u.toLowerCase().contains(req.toLowerCase()) || req.toLowerCase().contains(u.toLowerCase()));
            if (has) matched.add(req);
            else missing.add(req);
        }

        int progress = requiredSkills.isEmpty() ? 100 : (int) Math.round(((double) matched.size() / requiredSkills.size()) * 100.0);
        List<Map<String, String>> roadmap = new ArrayList<>();
        int week = 1;
        for (String miss : missing) {
            Map<String, String> step = new LinkedHashMap<>();
            step.put("week", "Week " + week++);
            step.put("skill", miss.toUpperCase());
            step.put("action", "Build a mini-project & complete core exercises in " + miss + " and update GitHub.");
            roadmap.add(step);
        }
        if (roadmap.isEmpty()) {
            Map<String, String> step = new LinkedHashMap<>();
            step.put("week", "Ready");
            step.put("skill", "Interview Readiness");
            step.put("action", "All core target skills matched! Focus on mock interviews and system design.");
            roadmap.add(step);
        }

        SkillGapReport report = new SkillGapReport();
        report.setUserId(userId);
        report.setTargetRole(resolvedRole);
        report.setExistingSkills(String.join(", ", userSkills));
        report.setMatchedSkills(String.join(", ", matched));
        report.setMissingSkills(String.join(", ", missing));
        report.setProgressPercentage(progress);
        report.setRoadmapJson(gson.toJson(roadmap));

        if (userId > 0) {
            ciDAO.saveSkillGapReport(report);
        }
        return report;
    }

    public List<SkillGapReport> getSkillGapHistory(int userId) {
        return ciDAO.getSkillGapHistory(userId);
    }

    public boolean updateSkillGapRoadmap(int reportId, int userId, String roadmapJson, int progressPercentage) {
        return ciDAO.updateSkillGapRoadmap(reportId, userId, roadmapJson, Math.max(0, Math.min(100, progressPercentage)));
    }

    public CareerGuidanceReport generateCareerGuidance(int userId, String educationInput, String skillsInput, String interestInput) {
        return generateCareerGuidance(userId, educationInput, skillsInput, interestInput, "Entry Level / Fresher", "Any / Remote");
    }

    public CareerGuidanceReport generateCareerGuidance(int userId, String educationInput, String skillsInput, String interestInput, String experienceLevel, String preferredLocation) {
        List<String> dbSkills = userDAO.getUserSkills(userId);
        List<Education> edus = userDAO.getUserEducation(userId);

        String combinedSkills = (skillsInput != null && !skillsInput.isBlank()) ? skillsInput : String.join(", ", dbSkills);
        String combinedEdu = (educationInput != null && !educationInput.isBlank()) ? educationInput : (edus.isEmpty() ? "B.Tech Computer Science" : edus.get(0).getDegree());
        String combinedInterest = (interestInput != null && !interestInput.isBlank()) ? interestInput : "Full Stack Software Development";
        String cleanExp = (experienceLevel != null && !experienceLevel.isBlank()) ? experienceLevel : "Entry Level / Fresher";
        String cleanLoc = (preferredLocation != null && !preferredLocation.isBlank()) ? preferredLocation : "Flexible / Remote";

        String corpus = (combinedSkills + " " + combinedEdu + " " + combinedInterest).toLowerCase();

        CareerGuidanceReport report = new CareerGuidanceReport();
        report.setUserId(userId);
        report.setEducation(combinedEdu);
        report.setSkillsCsv(combinedSkills);
        report.setExperienceLevel(cleanExp);
        report.setPreferredLocation(cleanLoc);
        report.setProgressPercentage(0);
        report.setAnalysisSource("RULE_BASED_GUIDANCE");

        if (corpus.contains("data") || corpus.contains("python") || corpus.contains("ml") || corpus.contains("ai") || corpus.contains("analytics")) {
            report.setPrimaryTrack("AI / Machine Learning & Data Engineering");
            report.setSuitabilityScore(Math.min(96, 70 + countHits(corpus, Arrays.asList("python", "sql", "machine learning", "data", "tableau", "pandas")) * 5));
            report.setRecommendedRoles(Arrays.asList("Junior Data Analyst", "AI Systems Developer Trainee", "MLOps Associate", "Business Intelligence Engineer"));
            report.setSkillsToLearn(Arrays.asList("PyTorch / TensorFlow", "SQL Window Functions", "MLflow Model Deployment", "FastAPI / REST Microservices"));
            report.setRecommendedCertifications(Arrays.asList("DeepLearning.AI Machine Learning Specialization", "AWS Certified Machine Learning - Specialty", "Google Data Analytics Professional"));
            report.setLearningResources(Arrays.asList("Kaggle Learn (Python, Pandas, ML)", "Mode SQL Window Functions Tutorial", "Fast.ai Practical Deep Learning"));
            report.setRoadmapSteps(Arrays.asList(
                    "Month 1: Master SQL aggregations, window functions, and Python Pandas data cleaning.",
                    "Month 2: Build 2 end-to-end supervised ML models with feature engineering & evaluation metrics.",
                    "Month 3: Deploy an ML inference API using Docker + REST and document architecture on GitHub.",
                    "Month 4: Complete SQL + ML case-study interview prep and apply to campus Data/AI drives."
            ));
        } else if (corpus.contains("cloud") || corpus.contains("aws") || corpus.contains("docker") || corpus.contains("devops")) {
            report.setPrimaryTrack("Cloud & DevOps Infrastructure Engineering");
            report.setSuitabilityScore(Math.min(95, 68 + countHits(corpus, Arrays.asList("aws", "docker", "linux", "git", "ci/cd", "kubernetes")) * 5));
            report.setRecommendedRoles(Arrays.asList("Cloud DevOps Associate Engineer", "Site Reliability Engineer (Jr)", "AWS Cloud Support Engineer"));
            report.setSkillsToLearn(Arrays.asList("Kubernetes Orchestration", "Terraform Infrastructure as Code", "GitHub Actions CI/CD", "Prometheus & Grafana"));
            report.setRecommendedCertifications(Arrays.asList("AWS Certified Solutions Architect - Associate", "Certified Kubernetes Administrator (CKA)", "HashiCorp Terraform Associate"));
            report.setLearningResources(Arrays.asList("AWS Skill Builder Cloud Practitioner Path", "Play with Docker & Kubernetes Official Labs", "KodeKloud Linux & CI/CD Track"));
            report.setRoadmapSteps(Arrays.asList(
                    "Month 1: Solidify Linux administration, networking fundamentals, and shell scripting.",
                    "Month 2: Containerize a Java/MySQL multi-tier app using Docker Compose.",
                    "Month 3: Automate build-test-deploy pipelines with GitHub Actions & AWS EC2/RDS.",
                    "Month 4: Practice scenario-based outage debugging & cloud architecture interviews."
            ));
        } else {
            report.setPrimaryTrack("Full-Stack Java & Modern Web Engineering");
            report.setSuitabilityScore(Math.min(96, 72 + countHits(corpus, Arrays.asList("java", "react", "mysql", "sql", "servlets", "spring", "git", "javascript")) * 4));
            report.setRecommendedRoles(Arrays.asList("Graduate Software Engineer (Java & React)", "Java Backend Developer", "Full-Stack Web Engineer", "Frontend React Developer"));
            report.setSkillsToLearn(Arrays.asList("Spring Boot & Spring Security", "Docker Containerization", "System Design & Caching (Redis)", "Automated Unit & Integration Testing (JUnit 5)"));
            report.setRecommendedCertifications(Arrays.asList("Oracle Certified Professional: Java SE Developer", "AWS Certified Developer - Associate", "Meta Front-End Developer Certificate"));
            report.setLearningResources(Arrays.asList("Spring Guides & Baeldung Java/Spring Track", "Jakarta EE 11 & Tomcat Servlet Documentation", "React Official Docs + SQLBolt Practice"));
            report.setRoadmapSteps(Arrays.asList(
                    "Month 1: Strengthen Core Java (Collections, Concurrency, Streams) and Data Structures.",
                    "Month 2: Build RESTful microservices with Spring Boot + MySQL + BCrypt security.",
                    "Month 3: Pair backend APIs with a responsive React frontend and deploy on cloud/Tomcat.",
                    "Month 4: Solve 100+ DSA problems and practice Java + SQL system design questions."
            ));
        }

        report.setSummary("Based on your background (" + combinedEdu + ", " + cleanExp + "), current skills (" + combinedSkills + "), preferred location (" + cleanLoc + "), and focus on " + combinedInterest + ", you align strongly with " + report.getPrimaryTrack() + ".");
        if (userId > 0) {
            ciDAO.saveCareerGuidanceReport(report);
        }
        return report;
    }

    public List<CareerGuidanceReport> getGuidanceHistory(int userId) {
        return ciDAO.getCareerGuidanceHistory(userId);
    }

    public boolean updateGuidanceProgress(int reportId, int userId, int progressPercentage) {
        return ciDAO.updateCareerGuidanceProgress(reportId, userId, progressPercentage);
    }

    public List<InterviewQuestion> getInterviewQuestions(int userId, String categoryFilter) {
        return getInterviewQuestions(userId, categoryFilter, "ALL");
    }

    public List<InterviewQuestion> getInterviewQuestions(int userId, String categoryFilter, String difficultyFilter) {
        Set<String> completedKeys = ciDAO.getCompletedPrepKeys(userId);
        List<InterviewQuestion> out = new ArrayList<>();
        for (InterviewQuestion q : QUESTION_BANK) {
            boolean matchesCat = categoryFilter == null || categoryFilter.isBlank() || "ALL".equalsIgnoreCase(categoryFilter) || q.getCategory().equalsIgnoreCase(categoryFilter);
            boolean matchesDiff = difficultyFilter == null || difficultyFilter.isBlank() || "ALL".equalsIgnoreCase(difficultyFilter) || q.getDifficulty().equalsIgnoreCase(difficultyFilter);
            if (matchesCat && matchesDiff) {
                InterviewQuestion copy = new InterviewQuestion(q.getKey(), q.getCategory(), q.getDifficulty(), q.getQuestion(), q.getAnswer(), q.getTip(), q.getOptions(), q.getCorrectOptionIndex());
                copy.setCompleted(completedKeys.contains(q.getKey()));
                out.add(copy);
            }
        }
        return out;
    }

    public boolean togglePrepProgress(int userId, String category, String questionKey, boolean completed) {
        return ciDAO.togglePrepQuestion(userId, category, questionKey, completed);
    }

    public int getPrepCompletionPercentage(int userId) {
        Set<String> completed = ciDAO.getCompletedPrepKeys(userId);
        if (QUESTION_BANK.isEmpty()) return 0;
        return (int) Math.round(((double) completed.size() / QUESTION_BANK.size()) * 100.0);
    }

    private List<String> resolveKeywordsForRole(String targetRole) {
        String lower = targetRole.toLowerCase();
        for (Map.Entry<String, List<String>> entry : ROLE_SKILLS_MAP.entrySet()) {
            if (lower.contains(entry.getKey().toLowerCase().split(" ")[0])) {
                return entry.getValue();
            }
        }
        return ROLE_SKILLS_MAP.get("Software Engineer");
    }

    private List<String> extractJobRequiredSkills(Job job) {
        if (job.getSkillsCsv() != null && !job.getSkillsCsv().isBlank()) {
            List<String> list = new ArrayList<>();
            for (String s : job.getSkillsCsv().split(",")) {
                if (!s.trim().isEmpty()) list.add(s.trim());
            }
            if (!list.isEmpty()) return list;
        }
        List<String> extracted = new ArrayList<>();
        String source = ((job.getRequirements() != null ? job.getRequirements() : "") + " " + (job.getTitle() != null ? job.getTitle() : "")).toLowerCase();
        List<String> catalog = Arrays.asList("Java", "Spring Boot", "React", "Python", "MySQL", "AWS", "Docker", "Machine Learning", "Data Analysis", "HTML/CSS/JS", "REST API", "Git", "Data Structures", "Tableau");
        for (String skill : catalog) {
            if (source.contains(skill.toLowerCase())) extracted.add(skill);
        }
        return extracted.isEmpty() ? Arrays.asList("Java", "SQL", "Git") : extracted;
    }

    private int countHits(String text, List<String> terms) {
        int c = 0;
        for (String t : terms) {
            if (text.contains(t)) c++;
        }
        return c;
    }
}
