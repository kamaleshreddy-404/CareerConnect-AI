-- ============================================================
-- CareerConnect AI Database Schema & Initial Seed Data
-- Database Engine: MySQL 8.0+
-- Project: CareerConnect AI - AI Career Guidance & Recruitment Platform
-- ============================================================

CREATE DATABASE IF NOT EXISTS careerconnect_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE careerconnect_db;

-- ============================================================
-- CORE 14 TABLES (Preserved & Enhanced)
-- ============================================================

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    role ENUM('JOB_SEEKER', 'RECRUITER', 'ADMIN') NOT NULL DEFAULT 'JOB_SEEKER',
    bio TEXT,
    headline VARCHAR(180),
    location VARCHAR(120),
    linkedin_url VARCHAR(255),
    github_url VARCHAR(255),
    profile_pic VARCHAR(255) DEFAULT 'default_avatar.png',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INT NOT NULL DEFAULT 0,
    locked_until TIMESTAMP NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_users_role (role),
    INDEX idx_users_created (created_at)
);

-- 2. Companies Table
CREATE TABLE IF NOT EXISTS companies (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    website VARCHAR(255),
    logo VARCHAR(255) DEFAULT 'default_company.png',
    description TEXT,
    location VARCHAR(150),
    industry VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Recruiters Table
CREATE TABLE IF NOT EXISTS recruiters (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    company_id INT NOT NULL,
    position VARCHAR(100),
    status ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_recruiter_user (user_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    INDEX idx_recruiters_status (status)
);

-- 4. Job Categories Table
CREATE TABLE IF NOT EXISTS job_categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE,
    icon VARCHAR(50) DEFAULT 'code',
    description TEXT
);

-- 5. Jobs Table
CREATE TABLE IF NOT EXISTS jobs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    company_id INT NOT NULL,
    recruiter_id INT NOT NULL,
    category_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT NOT NULL,
    requirements TEXT,
    location VARCHAR(100) NOT NULL,
    job_type ENUM('FULL_TIME', 'PART_TIME', 'INTERNSHIP', 'REMOTE', 'CONTRACT') NOT NULL DEFAULT 'FULL_TIME',
    salary_range VARCHAR(80),
    experience_level VARCHAR(80),
    status ENUM('ACTIVE', 'CLOSED', 'FLAGGED') DEFAULT 'ACTIVE',
    is_featured BOOLEAN DEFAULT FALSE,
    deadline DATE NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE,
    FOREIGN KEY (category_id) REFERENCES job_categories(id) ON DELETE CASCADE,
    INDEX idx_jobs_status (status),
    INDEX idx_jobs_category (category_id),
    INDEX idx_jobs_recruiter (recruiter_id),
    INDEX idx_jobs_created (created_at)
);

-- 6. Applications Table (Full Recruitment Workflow + Duplicate Prevention)
CREATE TABLE IF NOT EXISTS applications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    job_id INT NOT NULL,
    user_id INT NOT NULL,
    resume_path VARCHAR(255),
    cover_letter TEXT,
    status ENUM('APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'INTERVIEW_SCHEDULED', 'SELECTED', 'ACCEPTED', 'REJECTED', 'OFFER_RELEASED') DEFAULT 'APPLIED',
    ai_score INT DEFAULT 0,
    recruiter_notes TEXT,
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_application (job_id, user_id),
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_apps_user (user_id),
    INDEX idx_apps_job (job_id),
    INDEX idx_apps_status (status)
);

-- 7. Saved Jobs Table
CREATE TABLE IF NOT EXISTS saved_jobs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    job_id INT NOT NULL,
    saved_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    UNIQUE KEY unique_user_job (user_id, job_id)
);

-- 8. Notifications Table
CREATE TABLE IF NOT EXISTS notifications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_read (user_id, is_read)
);

-- 9. Skills Table
CREATE TABLE IF NOT EXISTS skills (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL UNIQUE
);

-- 10. User Skills Table
CREATE TABLE IF NOT EXISTS user_skills (
    user_id INT NOT NULL,
    skill_id INT NOT NULL,
    proficiency ENUM('BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT') DEFAULT 'INTERMEDIATE',
    PRIMARY KEY (user_id, skill_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 11. Education Table
CREATE TABLE IF NOT EXISTS education (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    degree VARCHAR(100) NOT NULL,
    institution VARCHAR(150) NOT NULL,
    field_of_study VARCHAR(100),
    start_year INT,
    end_year INT,
    grade VARCHAR(30),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_edu_user (user_id)
);

-- 12. Experience Table
CREATE TABLE IF NOT EXISTS experience (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    company_name VARCHAR(100) NOT NULL,
    location VARCHAR(100),
    start_date VARCHAR(30),
    end_date VARCHAR(30),
    description TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_exp_user (user_id)
);

-- 13. Resume Table
CREATE TABLE IF NOT EXISTS resume (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(255) NOT NULL,
    is_primary BOOLEAN DEFAULT TRUE,
    extracted_text MEDIUMTEXT,
    uploaded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ai_score INT DEFAULT 0,
    ai_feedback TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_resume_user (user_id)
);

-- 14. Admin Table
CREATE TABLE IF NOT EXISTS admin (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL UNIQUE,
    permissions VARCHAR(255) DEFAULT 'ALL',
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ============================================================
-- ADDITIONAL ENHANCEMENT TABLES
-- ============================================================

-- 15. Projects Table
CREATE TABLE IF NOT EXISTS projects (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    tech_stack VARCHAR(255),
    project_url VARCHAR(255),
    github_url VARCHAR(255),
    start_date VARCHAR(30),
    end_date VARCHAR(30),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_projects_user (user_id)
);

-- 16. Certifications Table
CREATE TABLE IF NOT EXISTS certifications (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    issuing_org VARCHAR(150) NOT NULL,
    issue_date VARCHAR(30),
    expiry_date VARCHAR(30),
    credential_id VARCHAR(100),
    credential_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_certs_user (user_id)
);

-- 17. Job Skills Table
CREATE TABLE IF NOT EXISTS job_skills (
    job_id INT NOT NULL,
    skill_id INT NOT NULL,
    is_required BOOLEAN DEFAULT TRUE,
    PRIMARY KEY (job_id, skill_id),
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    FOREIGN KEY (skill_id) REFERENCES skills(id) ON DELETE CASCADE
);

-- 18. Resume Analysis History Table
CREATE TABLE IF NOT EXISTS resume_analysis (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    resume_id INT NULL,
    file_name VARCHAR(255),
    target_role VARCHAR(120) NOT NULL,
    ats_score INT NOT NULL,
    matched_keywords TEXT,
    missing_keywords TEXT,
    technical_skills TEXT,
    section_feedback TEXT,
    suggestions TEXT,
    analysis_source VARCHAR(50) DEFAULT 'RULE_BASED_ATS',
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (resume_id) REFERENCES resume(id) ON DELETE SET NULL,
    INDEX idx_ra_user (user_id, analyzed_at)
);

-- 19. Job Recommendations History Table
CREATE TABLE IF NOT EXISTS job_recommendations (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    job_id INT NOT NULL,
    match_percentage INT NOT NULL,
    matched_skills TEXT,
    missing_skills TEXT,
    explanation TEXT,
    recommended_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_rec (user_id, job_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

-- 20. Skill Gap Analysis Table
CREATE TABLE IF NOT EXISTS skill_gap_analysis (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    target_role VARCHAR(150) NOT NULL,
    existing_skills TEXT,
    matched_skills TEXT,
    missing_skills TEXT,
    progress_percentage INT DEFAULT 0,
    roadmap_json TEXT,
    analyzed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_sga_user (user_id, analyzed_at)
);

-- 21. Interviews Table
CREATE TABLE IF NOT EXISTS interviews (
    id INT PRIMARY KEY AUTO_INCREMENT,
    application_id INT NOT NULL,
    job_id INT NOT NULL,
    candidate_id INT NOT NULL,
    recruiter_id INT NOT NULL,
    scheduled_at DATETIME NOT NULL,
    mode ENUM('VIDEO', 'IN_PERSON', 'PHONE') DEFAULT 'VIDEO',
    meeting_link VARCHAR(255),
    location VARCHAR(255),
    status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED', 'RESCHEDULED') DEFAULT 'SCHEDULED',
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (application_id) REFERENCES applications(id) ON DELETE CASCADE,
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE,
    FOREIGN KEY (candidate_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE,
    INDEX idx_int_cand (candidate_id),
    INDEX idx_int_rec (recruiter_id)
);

-- 22. Interview Feedback Table
CREATE TABLE IF NOT EXISTS interview_feedback (
    id INT PRIMARY KEY AUTO_INCREMENT,
    interview_id INT NOT NULL,
    recruiter_id INT NOT NULL,
    rating INT NOT NULL,
    technical_score INT NOT NULL,
    communication_score INT NOT NULL,
    feedback_text TEXT,
    recommendation ENUM('STRONG_HIRE', 'HIRE', 'HOLD', 'NO_HIRE') DEFAULT 'HIRE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (interview_id) REFERENCES interviews(id) ON DELETE CASCADE,
    FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE
);

-- 23. Password Reset Tokens Table
CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_prt_user (user_id)
);

-- 24. Audit Logs Table
CREATE TABLE IF NOT EXISTS audit_logs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(80),
    entity_id INT NULL,
    details TEXT,
    ip_address VARCHAR(60),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_audit_created (created_at),
    INDEX idx_audit_action (action)
);

-- 25. Contact Messages / User Feedback Table
CREATE TABLE IF NOT EXISTS contact_messages (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NULL,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    subject VARCHAR(200) NOT NULL,
    message TEXT NOT NULL,
    status ENUM('NEW', 'IN_PROGRESS', 'RESOLVED') DEFAULT 'NEW',
    admin_reply TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_contact_status (status)
);

-- 26. Interview Preparation Progress Table
CREATE TABLE IF NOT EXISTS interview_prep_progress (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    category VARCHAR(60) NOT NULL,
    question_key VARCHAR(80) NOT NULL,
    is_completed BOOLEAN DEFAULT TRUE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY unique_user_prep (user_id, question_key),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- 27. System Settings Table
CREATE TABLE IF NOT EXISTS system_settings (
    setting_key VARCHAR(100) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255),
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 28. Career Guidance Roadmaps & Progress Persistence
CREATE TABLE IF NOT EXISTS career_guidance_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    education VARCHAR(200),
    skills_csv TEXT,
    experience_level VARCHAR(80),
    preferred_location VARCHAR(120),
    primary_track VARCHAR(150) NOT NULL,
    suitability_score INT NOT NULL,
    progress_percentage INT DEFAULT 0,
    recommended_roles TEXT,
    skills_to_learn TEXT,
    recommended_certifications TEXT,
    learning_resources TEXT,
    roadmap_steps TEXT,
    summary TEXT,
    analysis_source VARCHAR(50) DEFAULT 'RULE_BASED_GUIDANCE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_cg_user (user_id, created_at)
);

-- ============================================================
-- INITIAL SEED DATA
-- Security Note: Seed rows use distinct unguessable BCrypt placeholder hashes
-- (zero shared or leaked demo passwords stored in SQL).
-- Initialize local demo passwords via environment variables + DemoAccountInitializer
-- (see README.md or run scripts/setup-demo-accounts.ps1).
-- ============================================================

INSERT INTO job_categories (id, name, icon, description) VALUES
(1, 'Software Engineering', 'code', 'Frontend, Backend, and Full Stack Engineering roles'),
(2, 'Data Science', 'database', 'Data Analytics, Big Data, and Business Intelligence'),
(3, 'AI / Machine Learning', 'cpu', 'Machine Learning Models, NLP, and Computer Vision'),
(4, 'Cloud Computing', 'cloud', 'AWS, Azure, DevOps, and Infrastructure Systems'),
(5, 'Cyber Security', 'shield', 'Information Security, Ethical Hacking, and Auditing'),
(6, 'Web Development', 'globe', 'HTML, CSS, JavaScript, React, and Java Web Applications'),
(7, 'Mobile Development', 'smartphone', 'Android, iOS, Flutter, and React Native'),
(8, 'UI UX Design', 'layout', 'Product Design, Wireframing, and User Experience'),
(9, 'Digital Marketing', 'trending-up', 'SEO, Content Strategy, and Growth Marketing'),
(10, 'Finance', 'dollar-sign', 'Financial Planning, Investment, and Accounting'),
(11, 'HR', 'users', 'Talent Acquisition, Placement, and Campus Relations'),
(12, 'Sales', 'shopping-bag', 'B2B Sales, Business Development, and Account Management')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO users (id, name, email, password, phone, role, bio, headline, location, linkedin_url, github_url, is_active) VALUES
(1, 'System Administrator', 'admin@careerconnect.ai', '$2a$10$xYrlgXeCUj.Aa8yRLLQyeuG7S8E71fy1iwuU88VTew3Rsazg3Qokm', '9876543210', 'ADMIN', 'CareerConnect AI System Administrator', 'Platform Administrator', 'Bangalore, India', 'https://linkedin.com/in/careerconnect-admin', 'https://github.com/careerconnect-ai', TRUE),
(2, 'TechCorp Recruiter', 'recruiter@techcorp.com', '$2a$10$.LuEDOzEp/sM9/3BiqOVnec1gZxjMJvs/RIejZfi5BjfCoIUaih0W', '9876543211', 'RECRUITER', 'Senior Technical Recruiter at TechCorp Innovations', 'Lead Technical Recruiter', 'Bangalore, India', 'https://linkedin.com/in/techcorp-recruiter', '', TRUE),
(3, 'GlobalSoft HR', 'hr@globalsoft.com', '$2a$10$AInJ.b8UwmKmwd19gWluqOACaOdPTwGZ324R5O8sAfFnd7oN6Ni.O', '9876543212', 'RECRUITER', 'Campus Placement Manager at GlobalSoft Solutions', 'Campus Placement Manager', 'Hyderabad, India', 'https://linkedin.com/in/globalsoft-hr', '', TRUE),
(4, 'Alex Johnson', 'alex.student@college.edu', '$2a$10$JyZJxRXIlUFdlqLpNVrz2OmZPKb2JTqnihVYeft0td7XYAsMAbPN2', '9876543213', 'JOB_SEEKER', 'Final year Computer Science student specializing in Java Full-Stack & React Web Dev', 'Aspiring Java Full-Stack Developer', 'Bangalore, India', 'https://linkedin.com/in/alexjohnson-dev', 'https://github.com/alexjohnson-dev', TRUE),
(5, 'Sarah Miller', 'sarah.m@college.edu', '$2a$10$1lU3oSMJtDh/elFbHzL0buAF4vETxrKSpSCajMLY0PlJlPDwVrBrG', '9876543214', 'JOB_SEEKER', 'Data Science & AI enthusiast looking for Entry-Level ML & Analytics roles', 'B.Tech AI & Data Science Final Year', 'Pune, India', 'https://linkedin.com/in/sarahmiller-ai', 'https://github.com/sarahmiller-ai', TRUE),
(6, 'Nexus Talent Lead', 'talent@nexusai.com', '$2a$10$..Nzu/ZxvSQ.czxtfaeoq.NBefLnZL9V0sj9nl3cgFL0vVDngUeyO', '9876543215', 'RECRUITER', 'AI Research Hiring Manager at Nexus AI Labs', 'AI Talent Acquisition Lead', 'Pune, India', '', '', TRUE)
ON DUPLICATE KEY UPDATE
  email = VALUES(email),
  password = IF(password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m', VALUES(password), password);

INSERT INTO admin (user_id, permissions) VALUES (1, 'FULL_CONTROL')
ON DUPLICATE KEY UPDATE permissions=VALUES(permissions);

INSERT INTO companies (id, name, website, logo, description, location, industry) VALUES
(1, 'TechCorp Innovations', 'https://techcorp.com', 'techcorp_logo.png', 'Leading Cloud & Enterprise Software Solutions Company', 'Bangalore, India', 'IT & Software'),
(2, 'GlobalSoft Solutions', 'https://globalsoft.com', 'globalsoft_logo.png', 'Global Product Engineering & Digital Transformation Leader', 'Hyderabad, India', 'Information Technology'),
(3, 'Nexus AI Labs', 'https://nexusai.com', 'nexus_logo.png', 'Cutting edge Artificial Intelligence & Machine Learning Research', 'Pune, India', 'Artificial Intelligence')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO recruiters (id, user_id, company_id, position, status) VALUES
(1, 2, 1, 'Lead Technical Recruiter', 'APPROVED'),
(2, 3, 2, 'Campus Placement Manager', 'APPROVED'),
(3, 6, 3, 'AI Talent Acquisition Lead', 'PENDING')
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO skills (id, name) VALUES
(1, 'Java'), (2, 'Spring Boot'), (3, 'React'), (4, 'Python'),
(5, 'MySQL'), (6, 'AWS'), (7, 'Docker'), (8, 'Machine Learning'),
(9, 'Data Analysis'), (10, 'HTML/CSS/JS'), (11, 'Servlets & JSP'),
(12, 'REST API'), (13, 'Git'), (14, 'Data Structures'), (15, 'Tableau')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO user_skills (user_id, skill_id, proficiency) VALUES
(4, 1, 'ADVANCED'), (4, 3, 'INTERMEDIATE'), (4, 5, 'ADVANCED'), (4, 10, 'ADVANCED'), (4, 11, 'ADVANCED'), (4, 13, 'INTERMEDIATE'),
(5, 4, 'ADVANCED'), (5, 8, 'ADVANCED'), (5, 9, 'ADVANCED'), (5, 5, 'INTERMEDIATE'), (5, 15, 'INTERMEDIATE')
ON DUPLICATE KEY UPDATE proficiency=VALUES(proficiency);

INSERT INTO education (id, user_id, degree, institution, field_of_study, start_year, end_year, grade) VALUES
(1, 4, 'B.Tech in Computer Science', 'State Institute of Technology', 'Computer Science & Engineering', 2022, 2026, '8.9 CGPA'),
(2, 5, 'B.Tech in Data Science', 'National Institute of Technology', 'Artificial Intelligence & Data', 2022, 2026, '9.2 CGPA')
ON DUPLICATE KEY UPDATE degree=VALUES(degree);

INSERT INTO experience (id, user_id, title, company_name, location, start_date, end_date, description) VALUES
(1, 4, 'Software Engineer Intern', 'DevSolutions Inc', 'Remote', '2025-05', '2025-08', 'Developed REST APIs using Java Servlets, JDBC, React, and MySQL reducing query latency by 30%.'),
(2, 5, 'Data Analytics Intern', 'InsightMetrics', 'Pune, India', '2025-05', '2025-08', 'Built automated Python & SQL ETL pipelines and interactive Tableau dashboards.')
ON DUPLICATE KEY UPDATE title=VALUES(title);

INSERT INTO projects (id, user_id, title, description, tech_stack, project_url, github_url, start_date, end_date) VALUES
(1, 4, 'CareerConnect AI Portal', 'Full-stack Java MVC recruitment platform with AI ATS matching and MySQL persistence.', 'Java, Servlets, JSP, JDBC, MySQL, React', 'https://careerconnect-demo.example.com', 'https://github.com/alexjohnson-dev/careerconnect', '2025-09', '2026-02'),
(2, 4, 'Distributed Task Queue Engine', 'Thread-safe job scheduler in Core Java with priority queues and retry policies.', 'Java, Concurrency, JUnit 5, Maven', '', 'https://github.com/alexjohnson-dev/task-queue', '2025-01', '2025-04'),
(3, 5, 'Customer Churn Predictor', 'ML pipeline predicting SaaS retention with 91% ROC-AUC using scikit-learn.', 'Python, Scikit-Learn, Pandas, SQL', '', 'https://github.com/sarahmiller-ai/churn-ml', '2025-06', '2025-10')
ON DUPLICATE KEY UPDATE title=VALUES(title);

INSERT INTO certifications (id, user_id, name, issuing_org, issue_date, expiry_date, credential_id, credential_url) VALUES
(1, 4, 'Oracle Certified Associate, Java SE Programmer', 'Oracle', '2025-03', 'No Expiry', 'OCA-994821', 'https://education.oracle.com/verify'),
(2, 4, 'AWS Certified Cloud Practitioner', 'Amazon Web Services', '2025-11', '2028-11', 'AWS-CP-4421', 'https://aws.amazon.com/verification'),
(3, 5, 'Deep Learning Specialization', 'DeepLearning.AI', '2025-07', 'No Expiry', 'DL-AI-7712', 'https://coursera.org/verify/DL-AI-7712')
ON DUPLICATE KEY UPDATE name=VALUES(name);

INSERT INTO jobs (id, company_id, recruiter_id, category_id, title, description, requirements, location, job_type, salary_range, experience_level, status, is_featured) VALUES
(1, 1, 1, 1, 'Graduate Software Engineer (Java & React)',
 'We are looking for passionate graduate engineers to join our flagship cloud products team. You will build high performance web applications using Java Servlets, Spring Boot, MySQL, and React.',
 'B.Tech CS/IT graduate. Strong fundamentals in Java, Data Structures, OOPs, MySQL, REST API, React, and Git.',
 'Bangalore, India', 'FULL_TIME', '₹8,00,000 - ₹12,00,000 LPA', 'Entry Level (Freshers)', 'ACTIVE', TRUE),

(2, 1, 1, 6, 'Frontend Web Developer Intern',
 'Exciting 6-month internship opportunity for students skilled in React, HTML5, CSS3, and JavaScript. High conversion possibility to full-time.',
 'Hands-on experience with modern React, HTML/CSS/JS, REST API, responsive design, and Git.',
 'Hybrid - Bangalore', 'INTERNSHIP', '₹25,000 / month Stipend', 'Internship', 'ACTIVE', TRUE),

(3, 2, 2, 2, 'Junior Data Analyst',
 'Join GlobalSoft AI analytics group to extract business insights from complex big data streams using SQL and Python.',
 'Proficiency in MySQL, Python, Data Analysis, Tableau, and statistical modeling.',
 'Hyderabad, India', 'FULL_TIME', '₹7,50,000 - ₹10,00,000 LPA', 'Entry Level', 'ACTIVE', TRUE),

(4, 3, 1, 3, 'AI Systems Developer Trainee',
 'Build next-gen Generative AI and NLP workflows. Excellent opportunity for college graduates with strong algorithmic background.',
 'Strong mathematical background, Python, Machine Learning, REST API, and Git.',
 'Pune, India (Remote)', 'REMOTE', '₹10,00,000 - ₹15,00,000 LPA', 'Entry Level', 'ACTIVE', TRUE),

(5, 1, 1, 4, 'Cloud DevOps Associate Engineer',
 'Automate cloud deployments, manage Docker containers, and monitor production workloads on AWS.',
 'Knowledge of AWS, Docker, Linux, Git, MySQL, and CI/CD pipelines.',
 'Bangalore, India', 'FULL_TIME', '₹9,00,000 - ₹13,00,000 LPA', '0-1 Years', 'ACTIVE', FALSE),

(6, 2, 2, 5, 'Cyber Security Analyst Intern',
 'Perform OWASP security audits, vulnerability scanning, and SOC monitoring with enterprise security leads.',
 'Understanding of OWASP Top 10, network security, Linux, Python, and security auditing.',
 'Chennai, India', 'INTERNSHIP', '₹30,000 / month Stipend', 'Internship', 'ACTIVE', FALSE),

(7, 3, 1, 7, 'Flutter & Android Mobile Developer',
 'Design and ship cross-platform Flutter and native Android mobile apps integrated with AI REST APIs.',
 'Experience in Flutter/Dart or Java/Kotlin Android SDK, REST APIs, and Firebase.',
 'Pune, India', 'FULL_TIME', '₹7,00,000 - ₹11,00,000 LPA', 'Entry Level', 'ACTIVE', FALSE),

(8, 1, 1, 8, 'UI / UX Product Designer',
 'Craft intuitive SaaS user journeys, interactive Figma prototypes, and responsive dark/light design systems.',
 'Proficiency in Figma, wireframing, prototyping, user research, and HTML/CSS/JS fundamentals.',
 'Bangalore, India', 'CONTRACT', '₹55,000 / month Contract', '0-2 Years', 'ACTIVE', FALSE),

(9, 2, 2, 1, 'Java Backend Developer (Servlets & Spring)',
 'Architect scalable REST APIs, JDBC database services, and secure BCrypt authentication backends.',
 'Core Java, Servlets & JSP, Spring Boot, MySQL, JDBC, and JUnit testing.',
 'Hyderabad, India', 'CONTRACT', '₹60,000 / month Contract', 'Entry Level', 'ACTIVE', FALSE),

(10, 3, 1, 6, 'Campus Technical Support & Web Associate',
 'Flexible part-time role supporting web portal deployments, SQL reporting, and campus student onboarding.',
 'HTML/CSS/JS, MySQL basics, and clear communication skills.',
 'Pune, India', 'PART_TIME', '₹20,000 / month Part-Time', 'Student / Part-Time', 'ACTIVE', FALSE)
ON DUPLICATE KEY UPDATE title=VALUES(title);

INSERT INTO job_skills (job_id, skill_id, is_required) VALUES
(1, 1, TRUE), (1, 2, TRUE), (1, 3, TRUE), (1, 5, TRUE), (1, 12, TRUE), (1, 13, TRUE), (1, 14, TRUE),
(2, 3, TRUE), (2, 10, TRUE), (2, 12, TRUE), (2, 13, FALSE),
(3, 4, TRUE), (3, 5, TRUE), (3, 9, TRUE), (3, 15, TRUE),
(4, 4, TRUE), (4, 8, TRUE), (4, 12, FALSE), (4, 13, TRUE),
(5, 6, TRUE), (5, 7, TRUE), (5, 5, FALSE), (5, 13, TRUE)
ON DUPLICATE KEY UPDATE is_required=VALUES(is_required);

INSERT INTO resume (id, user_id, file_name, file_path, is_primary, ai_score, ai_feedback) VALUES
(1, 4, 'alex_johnson_resume.pdf', 'uploads/resumes/alex_johnson_resume.pdf', TRUE, 86, 'Strong Java, Servlets, MySQL & React base. Consider adding Spring Boot and Docker metrics.'),
(2, 5, 'sarah_miller_resume.pdf', 'uploads/resumes/sarah_miller_resume.pdf', TRUE, 92, 'Excellent Python, ML, and SQL skills with quantified project impact.')
ON DUPLICATE KEY UPDATE file_name=VALUES(file_name);

INSERT INTO applications (id, job_id, user_id, resume_path, cover_letter, status, ai_score, recruiter_notes) VALUES
(1, 1, 4, 'alex_johnson_resume.pdf', 'I am excited to apply for the Graduate Software Engineer position. I have built full stack Java MVC applications and React components.', 'SHORTLISTED', 86, 'Strong Java MVC project portfolio. Proceed to technical interview.'),
(2, 3, 5, 'sarah_miller_resume.pdf', 'I hold a 9.2 CGPA in AI & Data Science with hands-on projects in Python and MySQL analytics.', 'INTERVIEW_SCHEDULED', 92, 'Top academic score and strong analytics internship.'),
(3, 2, 4, 'alex_johnson_resume.pdf', 'Passionate about responsive UI and React hooks.', 'APPLIED', 78, NULL)
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO interviews (id, application_id, job_id, candidate_id, recruiter_id, scheduled_at, mode, meeting_link, location, status, notes) VALUES
(1, 2, 3, 5, 2, DATE_ADD(NOW(), INTERVAL 3 DAY), 'VIDEO', 'https://meet.careerconnect.ai/globalsoft-data-round1', 'Online Video Room', 'SCHEDULED', 'Technical round covering SQL window functions and Python data cleaning.')
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO saved_jobs (user_id, job_id) VALUES
(4, 4), (4, 5)
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

INSERT INTO notifications (user_id, title, message) VALUES
(4, 'Application Shortlisted!', 'Your application for Graduate Software Engineer (Java & React) at TechCorp Innovations has been SHORTLISTED.'),
(5, 'Interview Scheduled', 'GlobalSoft Solutions scheduled your VIDEO interview for Junior Data Analyst.')
ON DUPLICATE KEY UPDATE user_id=VALUES(user_id);

INSERT INTO resume_analysis (id, user_id, resume_id, file_name, target_role, ats_score, matched_keywords, missing_keywords, technical_skills, section_feedback, suggestions, analysis_source) VALUES
(1, 4, 1, 'alex_johnson_resume.pdf', 'Software Engineer', 86, 'java,react,mysql,servlets,rest api,git,html/css/js', 'spring boot,docker,data structures', 'Java, MySQL, React, HTML/CSS/JS, Servlets & JSP, Git', 'Summary: Clear goal | Skills: Well organized | Experience: Quantified internship impact | Projects: Strong full-stack proof', 'Add Spring Boot and Docker hands-on examples.|Include Big-O complexity or latency metrics in project bullets.', 'RULE_BASED_ATS')
ON DUPLICATE KEY UPDATE ats_score=VALUES(ats_score);

INSERT INTO contact_messages (id, user_id, name, email, subject, message, status) VALUES
(1, 4, 'Alex Johnson', 'alex.student@college.edu', 'Resume Analyzer Feedback', 'The skill gap analyzer helped me plan my Spring Boot learning roadmap before campus drives.', 'NEW')
ON DUPLICATE KEY UPDATE subject=VALUES(subject);

INSERT INTO audit_logs (id, user_id, action, entity_type, entity_id, details, ip_address) VALUES
(1, 1, 'SYSTEM_INIT', 'SYSTEM', 0, 'CareerConnect AI database initialized with BCrypt security and full analytics schema.', '127.0.0.1'),
(2, 2, 'JOB_CREATED', 'JOB', 1, 'Published Graduate Software Engineer (Java & React)', '127.0.0.1')
ON DUPLICATE KEY UPDATE action=VALUES(action);

INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('platform_name', 'CareerConnect AI', 'Public platform brand name'),
('auto_approve_recruiters', 'false', 'Automatically approve newly registered recruiters without admin review'),
('max_resume_size_mb', '5', 'Maximum allowed PDF resume upload size in megabytes'),
('ai_provider_mode', 'AUTO', 'AUTO uses GEMINI_API_KEY/OPENAI_API_KEY if configured, otherwise deterministic ATS engine'),
('maintenance_mode', 'false', 'Enable read-only maintenance banner')
ON DUPLICATE KEY UPDATE setting_value=VALUES(setting_value);

UPDATE jobs SET deadline = DATE_ADD(CURDATE(), INTERVAL 45 DAY) WHERE deadline IS NULL;
