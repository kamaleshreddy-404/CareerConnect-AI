# CareerConnect AI – AI-Powered Career Guidance & Job Recommendation Platform

CareerConnect AI is a full-stack **Java MVC** (JSP → Servlet → Service → DAO → JDBC → MySQL) career intelligence, college placement, and enterprise recruitment platform designed for **Apache Tomcat 11 (Jakarta EE 11)**, **JDK 17+**, and **MySQL 8.0+**.

---

## 🚀 Complete Platform Modules

### 1. Public & Job Discovery Portal
- **Home Page (`index.jsp`)**: Hero search bar, live database platform counters, AI Career Intelligence showcase, Popular Placement Categories, Featured Jobs, Top Hiring Partners, Quick ATS Resume Scanner widget, and Admin Contact/Feedback form.
- **Browse Jobs (`jobs.jsp` / `/jobs/browse`)**: Keyword, Category, Location, Employment Type, and Featured-Only filtering backed by `JobService` & `JobDAO`.
- **Job Details (`job-detail.jsp` / `/jobs/detail`)**: Role overview, required technical skills tags, live Candidate Match % indicator, Save/Bookmark toggle, Duplicate Application guard, and resume-attached application modal.

### 2. Candidate Portal & Career Intelligence Modules
- **Candidate Dashboard (`user-dashboard.jsp`)**: Profile completion strength bar, application workflow tracker, scheduled interviews list, recruiter notifications with Mark-All-Read, and top personalized job matches.
- **AI Career Guidance (`career-guidance.jsp` / `/career/guidance`)**: Evaluates education, technical skills, and career interests to generate Career Suitability Score, Recommended Track, Target Roles, Skills to Learn, Certifications, and a 4-month roadmap.
- **Advanced AI Resume Analyzer (`resume-analyzer.jsp` / `/api/ai-resume`)**:
  - Upload real PDF resumes (`@MultipartConfig` with `.pdf` extension, 5 MB size, and `%PDF-` magic-byte validation + pure-Java text extraction for compressed streams) or paste resume text.
  - Supports optional `GEMINI_API_KEY` / `OPENAI_API_KEY` environment variable integration with transparent fallback labeling (`GEMINI_AI` vs `RULE_BASED_ATS`).
  - Outputs ATS score, matched & missing keywords, technical skills extraction, section-wise feedback, suggestions, downloadable `.txt` / printable PDF report, and persistent **Analysis History**.
- **Personalized Job Recommendations (`recommendations.jsp`)**: Skill-weighted match percentage against all active jobs, matched vs missing skills breakdown, human-readable recommendation explanation, Save & Apply actions.
- **Skill Gap Analysis (`skill-gap.jsp` / `/career/skill-gap`)**: Compares candidate skills with specific job openings or target roles, displays readiness progress bar and week-by-week learning roadmap.
- **Interview Preparation Hub (`interview-prep.jsp` / `/career/interview-prep/toggle`)**: Categorized practice bank (Java, SQL, Technical, HR, Aptitude) with collapsible model answers, interview tips, and DB-tracked completion progress.
- **Saved Jobs (`saved-jobs.jsp`)**: Bookmark, inspect, remove, or apply directly from saved openings.
- **Comprehensive Profile Manager (`profile.jsp` / `/seeker/*`)**: Personal details, Headline, Location, LinkedIn, GitHub, PDF Resume upload & management, Technical Skills, Projects, Certifications, Education, Work Experience, and dynamic Profile Completion %.

### 3. Recruiter Portal (`recruiter-dashboard.jsp` / `/recruiter/*`)
- **Company Profile Management**: Edit company name, website, industry, location, and description.
- **Full Job Management (`/jobs/*`)**: Create, Edit, Close/Reopen, Delete postings with required skills CSV and Featured toggle.
- **Candidate Screening & Complete Workflow**:
  `APPLIED` → `UNDER_REVIEW` → `SHORTLISTED` → `INTERVIEW_SCHEDULED` → `SELECTED` / `REJECTED` → `OFFER_RELEASED`
  with automatic candidate notifications on every update.
- **Candidate Inspection**: View full candidate profile modal (skills, education, experience, projects) and authorized Resume PDF download (`/download-resume`).
- **Interview Scheduling & Feedback**: Schedule VIDEO/IN_PERSON/PHONE rounds and submit technical/communication ratings & hiring recommendations.
- **Recruitment Analytics & CSV Export**: Live pipeline breakdown + RFC-safe CSV export (`/recruiter/export-applicants`).

### 4. Administrator Control Center (`admin-dashboard.jsp` / `/admin/*`)
- **Live Database Analytics**: Monthly candidate registrations, monthly job postings, and application pipeline charts from real DB queries.
- **Recruiter Verification Queue**: Approve or Reject pending recruiter registrations with audit logging and notifications.
- **Job Moderation & Anti-Fraud Control**: Heuristic fraud indicator (`pay fee`, `telegram`, etc.), Flag/Restore suspicious postings.
- **User Management**: Filter directory and Activate/Disable accounts safely.
- **Job Categories, Contact/Feedback Management, Audit Logs, CSV Reports & System Settings**.

---

## 🛡️ Security Architecture

- **BCrypt Password Hashing** (`jbcrypt 0.4`, cost factor 10) for all user credentials and database seed users.
- **Role-Based Access Control** via `AuthFilter` (`JOB_SEEKER`, `RECRUITER`, `ADMIN`) plus per-user resume download authorization in `FileServlet`.
- **CSRF Protection & Security Headers** via `SecurityHeaderFilter` (`X-Content-Type-Options: nosniff`, `X-Frame-Options: SAMEORIGIN`, per-session `csrfToken` validation on POST).
- **Login Rate Limiting** via `LoginRateLimiter` (locks after 5 consecutive failed attempts for 15 minutes).
- **Tokenized Password Recovery** via SHA-256 hashed expiring tokens stored in `password_reset_tokens`.
- **XSS & SQL Injection Prevention**: PreparedStatements across every DAO + HTML output escaping (`SecurityUtil.h(...)`) + CSV formula neutralization (`SecurityUtil.sanitizeCsvCell`).
- **Secure PDF Upload Validation**: Extension, size limit (5 MB), and `%PDF-` magic-byte header verification.

---

## 🏗️ Application Architecture Diagram

```mermaid
flowchart LR
    Browser["Browser UI (JSP + CSS + JS + React)"] --> Filters["SecurityHeaderFilter (CSRF/Headers) -> AuthFilter (RBAC)"]
    Filters --> Servlets["Controllers (Auth, Job, JobSeeker, Recruiter, Admin, AIResume, CareerFeature, File)"]
    Servlets --> Services["Service Layer (AuthService, JobService, CandidateService, AiCareerService, RecruiterService, AdminService)"]
    Services --> DAOs["DAO Layer (JDBC PreparedStatement + Mock Fallback)"]
    DAOs --> MySQL["MySQL 8.0+ (careerconnect_db)"]
    Services --> AI["AiIntegrationClient (GEMINI_API_KEY Env Var / Rule-Based ATS Fallback)"]
```

---

## 🗄️ Database Schema Overview (`schema.sql`)

Preserves all **14 core tables** (`users`, `companies`, `recruiters`, `job_categories`, `jobs`, `applications`, `saved_jobs`, `notifications`, `skills`, `user_skills`, `education`, `experience`, `resume`, `admin`) with added `unique_application (job_id, user_id)` constraint, expanded workflow statuses, indexes, and BCrypt hashes, plus **new enhancement tables**:
`projects`, `certifications`, `job_skills`, `resume_analysis`, `job_recommendations`, `skill_gap_analysis`, `interviews`, `interview_feedback`, `password_reset_tokens`, `audit_logs`, `contact_messages`, `interview_prep_progress`, `system_settings`.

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
    users ||--o{ education : "has"
    users ||--o{ experience : "has"
    users ||--o{ projects : "builds"
    users ||--o{ certifications : "earns"
    users ||--o{ resume : "uploads"
    users ||--o{ resume_analysis : "analyzes"
    users ||--o{ saved_jobs : "bookmarks"
    users ||--o{ notifications : "receives"
```

---

## 📂 Project Folder Structure

```
CareerConnect AI/
├── pom.xml                                 # Maven config (Java 17+, Jakarta EE 11 / Tomcat 11, jBCrypt, MySQL, Gson)
├── schema.sql                              # Complete MySQL 8.0+ schema, indexes & BCrypt seed data
├── README.md                               # Documentation
└── src/
    ├── main/
    │   ├── java/com/careerconnect/
    │   │   ├── controller/                 # Jakarta Servlets (Auth, Job, JobSeeker, Recruiter, Admin, AIResume, CareerFeature, File)
    │   │   ├── service/                    # Business Logic Layer (AuthService, JobService, CandidateService, AiCareerService, RecruiterService, AdminService)
    │   │   ├── dao/                        # JDBC Data Access Objects & DBConnection
    │   │   ├── filter/                     # AuthFilter & SecurityHeaderFilter (CSRF + Headers)
    │   │   ├── model/                      # Domain POJOs & DTOs
    │   │   └── util/                       # PasswordUtil (BCrypt), SecurityUtil, LoginRateLimiter, PdfTextExtractor, AiIntegrationClient
    │   └── webapp/
    │       ├── WEB-INF/web.xml             # Jakarta EE 6.0 descriptor with HttpOnly session cookies
    │       ├── css/style.css               # Responsive Light & Dark Navy theme
    │       ├── js/                         # app.js & components.js (React ATS widget)
    │       ├── includes/                   # navbar.jsp, sidebar.jsp, footer.jsp
    │       ├── *.jsp                       # Dynamic MVC Views (Home, Jobs, Candidate AI Modules, Profile, Recruiter, Admin)
    │       └── uploads/resumes/            # PDF resume upload storage & sample PDFs
    └── test/java/com/careerconnect/        # JUnit 5 Unit & Integration Tests
```

---

## ⚙️ Installation, MySQL, Maven & Tomcat 11 Deployment

### 1. MySQL 8.0+ Setup
```sql
SOURCE D:/CareerConnect AI/schema.sql;
```
Optionally set environment variables before starting Tomcat (defaults fall back to `localhost:3306/careerconnect_db`, `root` / `root`):
- `CAREERCONNECT_DB_URL`
- `CAREERCONNECT_DB_USER`
- `CAREERCONNECT_DB_PASSWORD`
- `GEMINI_API_KEY` *(optional: enables Gemini LLM resume insights alongside rule-based ATS scoring)*

### 2. Maven Build (JDK 17+ / 21 / 22)
```bash
mvn clean package
```
This runs the JUnit 5 test suite and outputs `target/CareerConnectAI.war`.

### 3. Deploy to Apache Tomcat 11
1. Copy `target/CareerConnectAI.war` into `<TOMCAT_HOME>/webapps/`.
2. Start Tomcat (`bin/startup.bat` on Windows or `bin/startup.sh` on Linux/macOS).
3. Open `http://localhost:8080/CareerConnectAI/`.

---

## 🔑 Demo Login Credentials

All seeded demo accounts use password: **`password123`** *(BCrypt hashed in `schema.sql` & fallback store)*:

| Role | Email | Portal |
|---|---|---|
| **Candidate (CS / Java)** | `alex.student@college.edu` | Candidate Dashboard, AI Modules & Profile |
| **Candidate (AI / Data)** | `sarah.m@college.edu` | Candidate Dashboard & Interview Schedule |
| **Recruiter (Approved)** | `recruiter@techcorp.com` | Recruiter Control Center |
| **Recruiter (Pending)** | `talent@nexusai.com` | Pending Verification Demo |
| **System Administrator** | `admin@careerconnect.ai` | Admin Control Center |
