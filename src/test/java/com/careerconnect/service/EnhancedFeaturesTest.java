package com.careerconnect.service;

import com.careerconnect.model.*;
import com.careerconnect.util.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EnhancedFeaturesTest {

    @Test
    void bcryptPasswordHashingAndVerificationWorks() {
        String hash = PasswordUtil.hashPassword("MySecret@2026");
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordUtil.verifyPassword("MySecret@2026", hash));
        assertFalse(PasswordUtil.verifyPassword("wrong", hash));
        assertFalse(PasswordUtil.needsRehash(hash));
    }

    @Test
    void loginRateLimiterLocksAfterFiveFailures() {
        LoginRateLimiter.clearAll();
        String key = "127.0.0.1:test@college.edu";
        for (int i = 0; i < 5; i++) {
            assertFalse(LoginRateLimiter.isBlocked(key));
            LoginRateLimiter.recordFailure(key);
        }
        assertTrue(LoginRateLimiter.isBlocked(key));
        assertTrue(LoginRateLimiter.getRemainingLockSeconds(key) > 0);
        LoginRateLimiter.recordSuccess(key);
        assertFalse(LoginRateLimiter.isBlocked(key));
    }

    @Test
    void pdfTextExtractorParsesSampleResumePdf() throws Exception {
        Path sample = Path.of("src/main/webapp/uploads/resumes/alex_johnson_resume.pdf");
        if (Files.exists(sample)) {
            byte[] bytes = Files.readAllBytes(sample);
            assertTrue(SecurityUtil.isPdfMagicBytes(bytes));
            String text = PdfTextExtractor.extractText(bytes);
            assertFalse(text.isBlank(), "Extracted PDF text should not be blank");
            assertTrue(text.toLowerCase().contains("alex") || text.toLowerCase().contains("java"));
        }
    }

    @Test
    void duplicateJobApplicationIsPreventedAndSavedJobsWork() {
        CandidateService candService = new CandidateService();
        User alex = candService.getProfile(4);
        assertNotNull(alex);

        // User 4 already applied to Job 1 in seed data
        assertTrue(candService.hasApplied(4, 1));
        assertEquals("already_applied", candService.applyForJob(alex, 1, "Duplicate cover", "alex_johnson_resume.pdf", "127.0.0.1"));

        // Save and unsave Job 5
        assertTrue(candService.saveJob(4, 5));
        assertTrue(candService.isJobSaved(4, 5));
        assertTrue(candService.removeSavedJob(4, 5));
        assertFalse(candService.isJobSaved(4, 5));
    }

    @Test
    void aiCareerGuidanceRecommendationsSkillGapAndInterviewPrepWork() {
        AiCareerService ai = new AiCareerService();

        ResumeAnalysis ra = ai.analyzeResume(4, null, "alex_johnson_resume.pdf",
                "B.Tech CS CGPA 8.9. Experience: Java Software Engineer Intern. Projects: Built REST API with MySQL and React reducing latency by 30%. Git.",
                "Software Engineer");
        assertTrue(ra.getAtsScore() > 50);
        assertEquals("RULE_BASED_ATS", ra.getAnalysisSource());
        assertTrue(ra.getMatchedKeywords().contains("java"));

        List<JobRecommendation> recs = ai.getPersonalizedRecommendations(4);
        assertFalse(recs.isEmpty());
        assertTrue(recs.get(0).getMatchPercentage() >= recs.get(recs.size() - 1).getMatchPercentage());

        SkillGapReport gap = ai.analyzeSkillGap(4, "Software Engineer", null);
        assertNotNull(gap.getRoadmapJson());
        assertTrue(gap.getProgressPercentage() >= 0);

        CareerGuidanceReport guide = ai.generateCareerGuidance(4, "B.Tech CS", "Java, React, MySQL", "Full Stack");
        assertTrue(guide.getSuitabilityScore() >= 70);
        assertFalse(guide.getRecommendedRoles().isEmpty());
        assertFalse(guide.getRoadmapSteps().isEmpty());

        List<InterviewQuestion> questions = ai.getInterviewQuestions(4, "JAVA");
        assertFalse(questions.isEmpty());
        assertTrue(ai.togglePrepProgress(4, "JAVA", questions.get(0).getKey(), true));
        assertTrue(ai.getPrepCompletionPercentage(4) > 0);
    }

    @Test
    void recruiterWorkflowCsvExportAndAdminAnalyticsWork() {
        RecruiterService recService = new RecruiterService();
        String csv = recService.exportApplicantsCsv(1);
        assertTrue(csv.contains("ApplicationID,CandidateName"));
        assertTrue(csv.contains("Alex Johnson"));

        AdminService adminService = new AdminService();
        Map<String, Object> analytics = adminService.getDetailedAnalytics();
        assertTrue(analytics.containsKey("monthlyRegistrations"));
        assertTrue(analytics.containsKey("monthlyJobs"));
        assertTrue(analytics.containsKey("applicationsByStatus"));

        String adminCsv = adminService.exportPlatformReportCsv("users");
        assertTrue(adminCsv.contains("admin@careerconnect.ai"));
    }

    @Test
    void securityUtilEscapesHtmlAndCsvFormulaInjection() {
        assertEquals("&lt;script&gt;alert(&#x27;x&#x27;)&lt;/script&gt;", SecurityUtil.escapeHtml("<script>alert('x')</script>"));
        assertEquals("\"'=cmd|calc\"", SecurityUtil.sanitizeCsvCell("=cmd|calc"));
        assertFalse(SecurityUtil.isPdfMagicBytes("<html>not a pdf</html>".getBytes()));
    }
}
