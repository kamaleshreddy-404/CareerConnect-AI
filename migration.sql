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
