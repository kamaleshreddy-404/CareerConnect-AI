-- ============================================================
-- CareerConnect AI - Safe Non-Destructive Incremental Migration
-- Run against existing careerconnect_db without dropping tables
-- ============================================================
USE careerconnect_db;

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

-- Ensure active sample jobs have future deadlines if null
UPDATE jobs SET deadline = DATE_ADD(CURDATE(), INTERVAL 45 DAY) WHERE deadline IS NULL;

-- Replace any legacy shared weak seed hash with distinct unguessable BCrypt placeholders
-- without deleting existing users or altering custom passwords already set.
UPDATE users SET password = '$2a$10$xYrlgXeCUj.Aa8yRLLQyeuG7S8E71fy1iwuU88VTew3Rsazg3Qokm', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'admin@careerconnect.ai' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

UPDATE users SET password = '$2a$10$.LuEDOzEp/sM9/3BiqOVnec1gZxjMJvs/RIejZfi5BjfCoIUaih0W', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'recruiter@techcorp.com' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

UPDATE users SET password = '$2a$10$AInJ.b8UwmKmwd19gWluqOACaOdPTwGZ324R5O8sAfFnd7oN6Ni.O', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'hr@globalsoft.com' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

UPDATE users SET password = '$2a$10$JyZJxRXIlUFdlqLpNVrz2OmZPKb2JTqnihVYeft0td7XYAsMAbPN2', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'alex.student@college.edu' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

UPDATE users SET password = '$2a$10$1lU3oSMJtDh/elFbHzL0buAF4vETxrKSpSCajMLY0PlJlPDwVrBrG', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'sarah.m@college.edu' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

UPDATE users SET password = '$2a$10$..Nzu/ZxvSQ.czxtfaeoq.NBefLnZL9V0sj9nl3cgFL0vVDngUeyO', failed_login_attempts = 0, locked_until = NULL
WHERE LOWER(email) = 'talent@nexusai.com' AND password = '$2a$10$usN4.yCvGfbTP.RVuI5YVeAKvPojSjfjexjYoLqGVJagQ5VbrsP5m';

-- After running migration.sql, set CAREERCONNECT_DEMO_CANDIDATE_PASSWORD, CAREERCONNECT_DEMO_RECRUITER_PASSWORD,
-- and CAREERCONNECT_DEMO_ADMIN_PASSWORD locally and run DemoAccountInitializer (or scripts/setup-demo-accounts.ps1).
