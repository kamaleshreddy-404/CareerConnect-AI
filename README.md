# CareerConnect AI – AI-Powered Career Guidance & Recruitment Platform

**CareerConnect AI** is an enterprise-ready full-stack **Java 17 / Jakarta EE 11 MVC** (`JSP → Servlet → Service → DAO → JDBC → MySQL`) career intelligence, college placement, and recruitment platform built for **Apache Tomcat 11** and **MySQL 8.0+**.

---

## 🌐 Live Environments & Deployment Separation

| Environment | URL / Target | Purpose & Execution Model |
|---|---|---|
| **Static UI Preview (GitHub Pages)** | `https://kamaleshreddy-404.github.io/CareerConnect-AI/src/main/webapp/index.html` | Serves **static HTML, CSS, JavaScript, and React demo previews only**. GitHub Pages cannot execute JSP pages, Java Servlets, or MySQL queries. |
| **Full-Stack Dynamic Backend** | `http://localhost:8080/CareerConnectAI/` *(Apache Tomcat 11 WAR deployment)* | Executes `PortalViewFilter`, Jakarta Servlets, JSTL/EL JSP views, BCrypt authentication, CSRF protection, file uploads/downloads, and MySQL 8.0+ persistence via JDBC (`target/CareerConnectAI.war`). |
| **Source Repository** | `https://github.com/kamaleshreddy-404/CareerConnect-AI` | Complete Java source, JSPs, static preview pages, `schema.sql`, `migration.sql`, `pom.xml`, and JUnit 5 suite. |

---

## 🎯 Problem Statement & Objectives

Campus placement cells, students, and enterprise recruiters often rely on fragmented spreadsheets, manual resume screening, and unverified job boards. **CareerConnect AI** unifies:
1. **Candidates**: Personalized career guidance roadmaps, transparent AI/rule-based ATS resume analysis, weighted skill-matched job recommendations, skill-gap tracking, 12-topic MCQ & Q&A interview prep, and real-time application status notifications.
2. **Recruiters**: Approved employer portals with job lifecycle management (`ACTIVE` / `CLOSED`), ATS-ranked applicant pipelines, authorized PDF resume downloads, interview scheduling, structured interview feedback, and RFC-safe CSV exports.
3. **Administrators**: Live DB analytics, recruiter approval queue, fraud heuristic moderation, category management (with active-job deletion guard), user account governance, contact feedback resolution, audit logs, and system settings.

---

## 🚀 Complete Feature Modules

### 1. Public Portal & Job Discovery
- **Home Page (`index.jsp`)**: Hero smart search, live database statistics, Popular Placement Categories, Featured Campus & Entry-Level Jobs, Top Hiring Partners, How CareerConnect AI Works, Interactive Quick ATS Scanner widget, FAQ, Sample Demo Stories, and persistent Admin Feedback/Contact form.
- **Browse Jobs (`jobs.jsp` / `/jobs/browse`)**: Keyword, Category, Location, Employment Type, Featured-Only filter, Saved status indicator, and Application Deadline display.
- **Job Details (`job-detail.jsp` / `/jobs/detail`)**: Complete role description, requirements, deadline, candidate match % badge, Bookmark toggle, duplicate-application guard, and resume-attached Apply modal.

### 2. Candidate Portal (`JOB_SEEKER`)
- **Candidate Dashboard (`user-dashboard.jsp`)**: Dynamic profile completion strength meter, KPI cards (total applications, under review, shortlisted, scheduled interviews, average ATS score), notification inbox with Mark Read / Mark All Read, application withdrawal (`APPLIED` / `UNDER_REVIEW`), and top personalized matches.
- **AI Career Guidance (`career-guidance.jsp` / `/career/guidance`)**: Generates target career path, suitability score, recommended roles, skills to learn, certifications, learning resources, and a 4-month roadmap persisted in `career_guidance_reports`, with progress milestone tracking (`/career/guidance/progress`).
- **Advanced AI Resume Analyzer (`resume-analyzer.jsp` / `/api/ai-resume`)**:
  - Supports real `.pdf` upload (`@MultipartConfig`, 5 MB max, `%PDF-` magic-byte verification, pure-Java stream extraction via `PdfTextExtractor`) or pasted text, plus optional Target Job Description matching.
  - Strictly rejects invalid, corrupted, or empty inputs with HTTP `400` / validation redirects (never fabricates fallback scores).
  - Supports optional `GEMINI_API_KEY` or `OPENAI_API_KEY` via `AiIntegrationClient`, transparently distinguishing `GEMINI_AI` / `OPENAI_AI` from `RULE_BASED_ATS` fallback.
  - Produces downloadable **PDF** (`/career/download-analysis-pdf`) via `SimplePdfWriter` and **TXT** (`/career/download-analysis`) reports, printable view, and DB-backed history (`/career/analysis/delete`).
- **Personalized Job Recommendations (`recommendations.jsp`)**: Deterministic skill + experience + preferred-location weighted matching showing Match %, matched/missing skills, clear explanation text, Save, and Apply actions.
- **Skill Gap Analysis (`skill-gap.jsp` / `/career/skill-gap`)**: Compares candidate profile skills against target roles or live job openings, tracks per-skill learning statuses (`Not Started`, `In Progress`, `Completed`), and recalculates readiness percentage in MySQL.
- **Interview Preparation Hub (`interview-prep.jsp`)**: Covers all **12 topics** (`JAVA`, `OOP`, `SQL`, `JDBC`, `SERVLETS`, `JSP`, `HTML`, `CSS`, `JAVASCRIPT`, `REACT`, `APTITUDE`, `HR`), filterable by difficulty (`BEGINNER`, `INTERMEDIATE`, `ADVANCED`), featuring Q&A model answers, interactive MCQs, and persisted progress toggle.
- **Saved Jobs (`saved-jobs.jsp`)** & **Profile Management (`profile.jsp`)**: Manage personal headline, LinkedIn/GitHub links, education, experience, projects, certifications, technical skills, primary resume selection, and resume uploads.

### 3. Recruiter Control Center (`RECRUITER`)
- **Company & Job Management**: Approved recruiters can create, edit, close/reopen, and delete job postings (`deadline` included) and update company branding/details. Unapproved (`PENDING`) recruiters are prevented from publishing or mutating jobs.
- **Applicant Workflow & Screening**: Enforces recruiter ownership before viewing candidate profiles (`/recruiter/candidate-profile`), downloading resumes (`/download-resume`), updating status across `APPLIED → UNDER_REVIEW → SHORTLISTED → INTERVIEW_SCHEDULED → SELECTED / REJECTED → OFFER_RELEASED`, scheduling/rescheduling/cancelling interviews, recording feedback ratings, viewing pipeline analytics (`/recruiter/analytics`), and exporting formula-safe CSVs (`/recruiter/export-applicants`).

### 4. Administrator Control Center (`ADMIN`)
- Live DB dashboard overview & monthly registration/job/application analytics (`/admin/analytics`).
- Recruiter approval/rejection queue & verification history log.
- User search & role filter (`ADMIN`, `RECRUITER`, `JOB_SEEKER`) with account activation/deactivation.
- Job moderation & heuristic fraud detection with explicit reason explanations (`Pay fee`, `Telegram`, suspicious emails, missing details).
- Category CRUD preventing deletion when referenced by active/existing jobs (`category_in_use`).
- Feedback/contact reply management (automatically notifies registered users), audit log viewer, and system settings.

---

## 🛠️ Technology Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 17+, Jakarta Servlet API 6.1, Jakarta JSP 4.0, JSTL 3.0, JDBC |
| **Container & Build** | Apache Tomcat 11, Maven (`pom.xml` -> `CareerConnectAI.war`) |
| **Database** | MySQL 8.0+, MySQL Connector/J 8.3.0 |
| **Security & Utilities** | jBCrypt 0.4, SHA-256 Reset Tokens, `SecurityHeaderFilter` (CSRF + Headers), `AuthFilter` (RBAC), Gson 2.10.1, `SimplePdfWriter` |
| **Frontend** | Semantic JSP (zero DAO/Service scriptlets via `PortalViewFilter` + `PortalDataLoader`), HTML5, CSS3 (Dark `#0B1020`/`#171F31` & Light `#FFFFFF` themes), Vanilla JS, React 17 ATS Preview Widget |
| **Testing** | JUnit 5 (`5.12.2`) |

---

## 🏗️ MVC System Architecture

```mermaid
flowchart LR
    Browser["Browser (JSP / Static HTML + CSS + JS + React)"] --> SecFilter["SecurityHeaderFilter (Security Headers + CSRF)"]
    SecFilter --> AuthFilter["AuthFilter (Session & Role Access Control)"]
    AuthFilter --> PortalFilter["PortalViewFilter -> PortalDataLoader (Preloads JSP View Attributes)"]
    PortalFilter --> Controllers["Servlets (Auth, Job, JobSeeker, Recruiter, Admin, AIResume, CareerFeature, File)"]
    Controllers --> Services["Services (AuthService, JobService, CandidateService, AiCareerService, RecruiterService, AdminService)"]
    Services --> DAOs["DAOs (JDBC PreparedStatements + Mock Fallback)"]
    DAOs --> MySQL[("MySQL 8.0+ (28 Tables)")]
    Services --> AI["AiIntegrationClient (GEMINI_API_KEY / OPENAI_API_KEY / Rule-Based Fallback)"]
```

---

## 🗄️ Database Schema (`schema.sql` & `migration.sql` – 28 Tables)

- **14 Core Preserved Tables**: `users`, `companies`, `recruiters`, `job_categories`, `jobs`, `applications`, `saved_jobs`, `notifications`, `skills`, `user_skills`, `education`, `experience`, `resume`, `admin`.
- **14 Enhancement Tables**: `projects`, `certifications`, `job_skills`, `resume_analysis`, `job_recommendations`, `skill_gap_analysis`, `interviews`, `interview_feedback`, `password_reset_tokens`, `audit_logs`, `contact_messages`, `interview_prep_progress`, `system_settings`, `career_guidance_reports`.

```mermaid
erDiagram
    users ||--o{ recruiters : "is"
    companies ||--o{ recruiters : "employs"
    companies ||--o{ jobs : "posts"
    recruiters ||--o{ jobs : "manages"
    job_categories ||--o{ jobs : "categorizes"
    jobs ||--o{ applications : "receives"
    users ||--o{ applications : "submits"
    applications ||--o{ interviews : "schedules"
    interviews ||--o{ interview_feedback : "evaluates"
    users ||--o{ resume : "uploads"
    users ||--o{ resume_analysis : "analyzes"
    users ||--o{ career_guidance_reports : "tracks"
    users ||--o{ skill_gap_analysis : "evaluates"
    users ||--o{ job_recommendations : "receives"
    users ||--o{ saved_jobs : "bookmarks"
    users ||--o{ notifications : "reads"
    users ||--o{ audit_logs : "records"
```

> **Note**: Apply `schema.sql` for fresh installations, or run `migration.sql` to safely upgrade an existing database without dropping tables or losing data.

---

## 📂 Project Folder Structure

```text
CareerConnect AI/
├── index.html                                # GitHub Pages root redirector (theme-aware)
├── 404.html                                  # GitHub Pages route/PDF fallback resolver
├── pom.xml                                   # Maven WAR config (JDK 17, Jakarta EE 11, Tomcat 11)
├── schema.sql                                # Complete 28-table MySQL 8 schema & BCrypt seed data
├── migration.sql                             # Non-destructive schema migration script
├── README.md                                 # Project documentation
├── target/CareerConnectAI.war                # Deployable Java WAR (gitignored via /target/)
└── src/
    ├── main/
    │   ├── java/com/careerconnect/
    │   │   ├── controller/                   # AuthServlet, JobServlet, JobSeekerServlet, RecruiterServlet, AdminServlet, AIResumeServlet, CareerFeatureServlet, FileServlet
    │   │   ├── service/                      # AuthService, JobService, CandidateService, AiCareerService, RecruiterService, AdminService, PortalDataLoader, AiIntegrationClient
    │   │   ├── dao/                          # DBConnection + 12 JDBC DAOs with PreparedStatements & Transactions
    │   │   ├── filter/                       # SecurityHeaderFilter, AuthFilter, PortalViewFilter
    │   │   ├── model/                        # 23 Domain POJOs / DTOs
    │   │   └── util/                         # PasswordUtil, DemoAccountInitializer, SecurityUtil, LoginRateLimiter, PdfTextExtractor, SimplePdfWriter
    │   └── webapp/
    │       ├── WEB-INF/web.xml               # Jakarta EE 6.0 descriptor, HttpOnly session cookie, welcome files
    │       ├── css/style.css                 # Responsive Dark Navy & Clean White Light CSS variables
    │       ├── js/                           # app.js (theme, mobile nav, toasts) & components.js (React ATS demo/live widget)
    │       ├── includes/                     # navbar.jsp, sidebar.jsp, footer.jsp
    │       ├── uploads/resumes/              # Uploaded & sample single-page candidate resume PDFs
    │       ├── *.jsp                         # Dynamic MVC views (zero business logic/DAO calls)
    │       └── *.html                        # Static GitHub Pages UI preview files
    └── test/java/com/careerconnect/            # 10 JUnit 5 test classes (109 tests)
```

---

## ⚙️ Installation, Eclipse, MySQL & Apache Tomcat 11 Setup

### 1. MySQL 8.0+ Configuration
```sql
SOURCE D:/CareerConnect AI/schema.sql;
```
*(Or execute `SOURCE D:/CareerConnect AI/migration.sql;` if upgrading an existing instance.)*

Configure optional environment variables before starting Tomcat (defaults: `jdbc:mysql://localhost:3306/careerconnect_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`, `root` / `root`):
- `CAREERCONNECT_DB_URL`
- `CAREERCONNECT_DB_USER`
- `CAREERCONNECT_DB_PASSWORD`
- `GEMINI_API_KEY` or `OPENAI_API_KEY` *(optional; falls back transparently to rule-based ATS scoring when unset)*

### 2. Running in Eclipse IDE (Enterprise Java & Web Developers)
1. **File → Import → Maven → Existing Maven Projects** → select `D:\CareerConnect AI`.
2. Verify Project Facets / Build Path use **JDK 17+** and Maven dependencies resolve (`Jakarta Servlet 6.1`, `jBCrypt`, `MySQL Connector/J`, `Gson`).
3. Open the **Servers** view → **New → Server → Apache → Tomcat v11.0 Server** → point to your Tomcat 11 installation.
4. Right-click project → **Run As → Run on Server** → choose Tomcat 11.
5. Access `http://localhost:8080/CareerConnectAI/index.jsp`.

### 3. Maven Build & Manual Tomcat Deployment
```bash
mvn clean package
```
1. Copy `target/CareerConnectAI.war` to `<TOMCAT_HOME>/webapps/`.
2. Start Tomcat (`bin\startup.bat` on Windows or `bin/startup.sh` on Linux/macOS).
3. Visit `http://localhost:8080/CareerConnectAI/`.

---

## 🔑 Local Demo Account Initialization & Security

> **Security Architecture**: Seed records in `schema.sql` contain **distinct, unguessable random BCrypt placeholder hashes** (never weak or shared passwords). Strong password validation (8+ characters including uppercase, lowercase, digit, and special character, rejecting leaked/common passwords) is enforced on registration, password reset, and authenticated password updates (`/auth/change-password`). No credentials are committed to Git or exposed in JSP/HTML/JS.

### Initialize Demo Passwords Locally
Set **three completely distinct strong passwords** via environment variables before starting Tomcat (or run `scripts/setup-demo-accounts.ps1`):

```powershell
$env:CAREERCONNECT_DEMO_CANDIDATE_PASSWORD="<unique-strong-candidate-password>"
$env:CAREERCONNECT_DEMO_RECRUITER_PASSWORD="<unique-strong-recruiter-password>"
$env:CAREERCONNECT_DEMO_ADMIN_PASSWORD="<unique-strong-admin-password>"
```

Or run the interactive/random local setup helper (writes only to gitignored `.env.local` and updates MySQL via `DemoAccountInitializer`):

```powershell
.\scripts\setup-demo-accounts.ps1 -GenerateRandom
```

On startup (`@WebListener` in `DemoAccountInitializer`) or CLI execution, each account is individually BCrypt-hashed (`cost=10`) with a unique salt in `users`:

| Role | Email | Status / Notes |
|---|---|---|
| **System Administrator** | `admin@careerconnect.ai` | Full Admin Control Center (`ADMIN`) |
| **Recruiter (Approved)** | `recruiter@techcorp.com` | Approved employer — TechCorp Innovations (`RECRUITER`) |
| **Candidate (CS / Java)** | `alex.student@college.edu` | Candidate portal, AI modules, applications (`JOB_SEEKER`) |

*(Additional seed users such as `hr@globalsoft.com`, `talent@nexusai.com`, and `sarah.m@college.edu` remain safely isolated with unique BCrypt hashes.)*

### Preparing a Clean Chrome Profile for Screen Recording
1. Create a dedicated Chrome demonstration profile (e.g., **CareerConnect Demo**) separate from your personal Google profile and personal passwords.
2. Keep **Google Password Manager** and its breach/safety protection **enabled**.
3. Open **Chrome Settings → Autofill and passwords → Google Password Manager**, delete any legacy saved `localhost` / `github.io` demo entries that used old compromised passwords, and save your new unique strong local credentials (one distinct password per role).
4. Verify logins cleanly in sequence: Candidate → Dashboard → Logout, Recruiter → Dashboard → Logout, Admin → Dashboard → Logout.

---

## ✅ Latest Verified Build & JUnit 5 Test Results

- **Main Java Compilation**: **61** main `.java` files compiled cleanly (`javac --release 17`).
- **Test Java Compilation**: **10** test `.java` files compiled cleanly.
- **JSP MVC Hygiene Check**: **0** DAO or Service instantiations in any `.jsp` file.
- **JUnit 5 Execution (`junit-platform-console-standalone`)**:
  - **109** tests found, **109** started, **109** successful, **0** failed, **0** skipped.
- **WAR Packaging**: `target/CareerConnectAI.war` (`8,592,360` bytes), zero legacy `javax.servlet` references.

---

## ⚠️ Known Limitations

1. **GitHub Pages Hosting**: GitHub Pages is a static file host (`HTML`/`CSS`/`JS`) and does not run JSPs, Java Servlets, or MySQL; full interactive persistence requires Apache Tomcat 11 + MySQL 8.
2. **Local Maven CLI (`mvn`)**: If `mvn` is not installed on the local system `PATH`, run via Eclipse M2E or direct `javac` + JAR packaging.
3. **Database-Unreachable Mode in Unit Tests**: Tests verify offline DAO/Service fallback behavior alongside servlet mocks when local MySQL is not running; end-to-end SQL persistence should additionally be exercised against a live MySQL 8 instance with `schema.sql` loaded.
