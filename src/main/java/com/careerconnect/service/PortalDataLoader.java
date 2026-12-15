package com.careerconnect.service;

import com.careerconnect.model.*;
import com.careerconnect.util.SecurityUtil;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import java.lang.reflect.Type;
import java.util.*;

/**
 * Populates request view-model attributes on behalf of Servlets/JSP views
 * so JSP files remain pure presentation templates with zero DAO/Service calls.
 */
public final class PortalDataLoader {
    private static final Gson GSON = new Gson();
    private static final Type ROADMAP_LIST_TYPE = new TypeToken<List<Map<String, String>>>() {}.getType();

    private PortalDataLoader() {}

    public static void populateNavbar(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("user") : null;
        if (currentUser != null && "JOB_SEEKER".equals(currentUser.getRole())) {
            try {
                request.setAttribute("unreadNotifs", new CandidateService().getUnreadNotificationCount(currentUser.getId()));
            } catch (Exception ignored) {
                request.setAttribute("unreadNotifs", 0);
            }
        }
    }

    public static void populateHome(HttpServletRequest request) {
        JobService jobService = new JobService();
        AdminService adminService = new AdminService();
        com.careerconnect.dao.CompanyDAO companyDAO = new com.careerconnect.dao.CompanyDAO();

        request.setAttribute("featuredJobs", jobService.getFeaturedJobs(4));
        request.setAttribute("latestJobs", jobService.getRecentJobs(6));
        request.setAttribute("categories", jobService.getAllCategories());
        request.setAttribute("companies", companyDAO.getAllCompanies());
        request.setAttribute("stats", adminService.getPlatformStats());
    }

    public static void populateJobs(HttpServletRequest request) {
        JobService jobService = new JobService();
        if (request.getAttribute("jobs") == null) {
            String keyword = request.getParameter("keyword");
            int categoryId = SecurityUtil.parsePositiveInt(request.getParameter("category"), 0);
            String location = request.getParameter("location");
            String jobType = request.getParameter("type");
            boolean featuredOnly = "true".equalsIgnoreCase(request.getParameter("featured"));

            request.setAttribute("jobs", jobService.searchJobs(keyword, categoryId, location, jobType, featuredOnly));
            request.setAttribute("categories", jobService.getAllCategories());
            request.setAttribute("paramKeyword", keyword);
            request.setAttribute("paramCategory", categoryId);
            request.setAttribute("paramLocation", location);
            request.setAttribute("paramType", jobType);
            request.setAttribute("paramFeatured", featuredOnly);
        }

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        Set<Integer> savedJobIds = new HashSet<>();
        if (user != null && "JOB_SEEKER".equals(user.getRole())) {
            for (SavedJob sj : new CandidateService().getSavedJobs(user.getId())) {
                savedJobIds.add(sj.getJobId());
            }
        }
        request.setAttribute("savedJobIds", savedJobIds);
    }

    public static void populateJobDetail(HttpServletRequest request) {
        Job job = (Job) request.getAttribute("job");
        if (job == null) {
            int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
            if (id > 0) {
                job = new JobService().getJobById(id);
                request.setAttribute("job", job);
            }
        }
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        boolean hasApplied = false;
        boolean isSaved = false;
        List<Resume> userResumes = Collections.emptyList();
        int matchScore = 0;

        if (job != null && user != null && "JOB_SEEKER".equals(user.getRole())) {
            CandidateService cs = new CandidateService();
            AiCareerService ai = new AiCareerService();
            hasApplied = cs.hasApplied(user.getId(), job.getId());
            isSaved = cs.isJobSaved(user.getId(), job.getId());
            userResumes = cs.getResumes(user.getId());
            matchScore = ai.calculateJobMatchScore(user.getId(), job);
        }
        request.setAttribute("hasApplied", hasApplied);
        request.setAttribute("isSaved", isSaved);
        request.setAttribute("userResumes", userResumes);
        request.setAttribute("matchScore", matchScore);
    }

    public static void populateCandidateDashboard(HttpServletRequest request, User user) {
        CandidateService candService = new CandidateService();
        AiCareerService aiService = new AiCareerService();

        int profilePct = candService.calculateProfileCompletion(user.getId());
        List<Application> allApps = candService.getApplications(user.getId());
        String statusFilter = SecurityUtil.nonNull(request.getParameter("appStatus"));
        List<Application> myApps = new ArrayList<>();
        int underReviewCount = 0;
        int shortlistedCount = 0;
        int rejectedCount = 0;

        for (Application a : allApps) {
            String st = a.getStatus() != null ? a.getStatus().toUpperCase() : "APPLIED";
            if ("UNDER_REVIEW".equals(st) || "APPLIED".equals(st)) underReviewCount++;
            else if ("SHORTLISTED".equals(st) || "INTERVIEW_SCHEDULED".equals(st) || "SELECTED".equals(st) || "ACCEPTED".equals(st) || "OFFER_RELEASED".equals(st)) shortlistedCount++;
            else if ("REJECTED".equals(st)) rejectedCount++;

            if (statusFilter.isEmpty() || "ALL".equalsIgnoreCase(statusFilter) || st.equalsIgnoreCase(statusFilter)) {
                myApps.add(a);
            }
        }

        List<Notification> notifications = candService.getNotifications(user.getId());
        int unreadCount = candService.getUnreadNotificationCount(user.getId());
        int savedCount = candService.getSavedJobs(user.getId()).size();
        List<Interview> interviews = candService.getInterviews(user.getId());
        List<JobRecommendation> topRecs = aiService.getPersonalizedRecommendations(user.getId());
        List<ResumeAnalysis> analyses = aiService.getAnalysisHistory(user.getId());

        int avgAts = 0;
        if (!analyses.isEmpty()) {
            int sum = 0;
            for (ResumeAnalysis ra : analyses) sum += ra.getAtsScore();
            avgAts = Math.round((float) sum / analyses.size());
        } else {
            Resume primary = candService.getPrimaryResume(user.getId());
            if (primary != null) avgAts = primary.getAiScore();
        }

        request.setAttribute("profilePct", profilePct);
        request.setAttribute("totalAppsCount", allApps.size());
        request.setAttribute("underReviewCount", underReviewCount);
        request.setAttribute("shortlistedCount", shortlistedCount);
        request.setAttribute("rejectedCount", rejectedCount);
        request.setAttribute("myApps", myApps);
        request.setAttribute("appStatusFilter", statusFilter);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);
        request.setAttribute("savedCount", savedCount);
        request.setAttribute("interviews", interviews);
        request.setAttribute("topRecs", topRecs);
        request.setAttribute("avgAts", avgAts);
    }

    public static void populateProfile(HttpServletRequest request, User sessionUser) {
        CandidateService candService = new CandidateService();
        User dbUser = candService.getProfile(sessionUser.getId());
        User profileUser = (dbUser != null) ? dbUser : sessionUser;
        request.setAttribute("profileUser", profileUser);
        request.setAttribute("completionPct", candService.calculateProfileCompletion(profileUser.getId()));
        request.setAttribute("resumes", candService.getResumes(profileUser.getId()));
        request.setAttribute("skills", candService.getSkills(profileUser.getId()));
        request.setAttribute("projects", candService.getProjects(profileUser.getId()));
        request.setAttribute("certs", candService.getCertifications(profileUser.getId()));
        request.setAttribute("eduList", candService.getEducation(profileUser.getId()));
        request.setAttribute("expList", candService.getExperience(profileUser.getId()));
    }

    public static void populateCareerGuidance(HttpServletRequest request, HttpSession session, User user) {
        AiCareerService aiService = new AiCareerService();
        CandidateService candService = new CandidateService();

        List<CareerGuidanceReport> history = aiService.getGuidanceHistory(user.getId());
        CareerGuidanceReport latest = (CareerGuidanceReport) session.getAttribute("latestGuidanceReport");
        if (latest == null) {
            int viewId = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
            if (viewId > 0) {
                for (CareerGuidanceReport r : history) {
                    if (r.getId() == viewId) {
                        latest = r;
                        break;
                    }
                }
            }
            if (latest == null) {
                latest = history.isEmpty() ? aiService.generateCareerGuidance(user.getId(), null, null, null) : history.get(0);
            }
        }
        String userSkillsCsv = String.join(", ", candService.getSkills(user.getId()));
        List<Education> edus = candService.getEducation(user.getId());
        String defaultEdu = edus.isEmpty() ? "B.Tech Computer Science" : edus.get(0).getDegree();

        request.setAttribute("latestReport", latest);
        request.setAttribute("guidanceHistory", history);
        request.setAttribute("userSkillsCsv", userSkillsCsv);
        request.setAttribute("defaultEdu", defaultEdu);
        request.setAttribute("savedInterest", session.getAttribute("guidanceInterest"));
    }

    public static void populateResumeAnalyzer(HttpServletRequest request, HttpSession session, User user) {
        AiCareerService aiService = new AiCareerService();
        List<ResumeAnalysis> history = aiService.getAnalysisHistory(user.getId());
        ResumeAnalysis latest = null;
        int viewId = SecurityUtil.parsePositiveInt(request.getParameter("viewId"), 0);
        if (viewId > 0) {
            latest = aiService.getAnalysisById(viewId, user.getId());
        }
        if (latest == null) {
            latest = (ResumeAnalysis) session.getAttribute("latestResumeAnalysis");
        }
        if (latest == null && !history.isEmpty()) {
            latest = history.get(0);
        }
        request.setAttribute("latestAnalysis", latest);
        request.setAttribute("analysisHistory", history);
    }

    public static void populateRecommendations(HttpServletRequest request, User user) {
        AiCareerService aiService = new AiCareerService();
        CandidateService candService = new CandidateService();

        List<JobRecommendation> allRecs = aiService.getPersonalizedRecommendations(user.getId());
        String typeFilter = SecurityUtil.nonNull(request.getParameter("type"));
        String locFilter = SecurityUtil.nonNull(request.getParameter("location")).toLowerCase();
        int minMatch = SecurityUtil.parsePositiveInt(request.getParameter("minMatch"), 0);

        List<JobRecommendation> filtered = new ArrayList<>();
        for (JobRecommendation r : allRecs) {
            if (r.getMatchPercentage() < minMatch) continue;
            if (!typeFilter.isEmpty() && !"ALL".equalsIgnoreCase(typeFilter) && r.getJob() != null
                    && !typeFilter.equalsIgnoreCase(r.getJob().getJobType())) continue;
            if (!locFilter.isEmpty() && r.getJob() != null && r.getJob().getLocation() != null
                    && !r.getJob().getLocation().toLowerCase().contains(locFilter)) continue;
            filtered.add(r);
        }

        Set<Integer> savedIds = new HashSet<>();
        for (SavedJob sj : candService.getSavedJobs(user.getId())) {
            savedIds.add(sj.getJobId());
        }
        Set<Integer> appliedIds = new HashSet<>();
        for (Application a : candService.getApplications(user.getId())) {
            appliedIds.add(a.getJobId());
        }

        request.setAttribute("recommendations", filtered);
        request.setAttribute("savedJobIds", savedIds);
        request.setAttribute("appliedJobIds", appliedIds);
        request.setAttribute("filterType", typeFilter);
        request.setAttribute("filterLocation", request.getParameter("location"));
        request.setAttribute("filterMinMatch", minMatch);
    }

    public static void populateSkillGap(HttpServletRequest request, HttpSession session, User user) {
        AiCareerService aiService = new AiCareerService();
        JobService jobService = new JobService();

        List<Job> activeJobs = jobService.getAllJobs();
        List<SkillGapReport> history = aiService.getSkillGapHistory(user.getId());
        SkillGapReport latestGap = (SkillGapReport) session.getAttribute("latestSkillGapReport");
        if (latestGap == null) {
            int reportId = SecurityUtil.parsePositiveInt(request.getParameter("reportId"), 0);
            if (reportId > 0) {
                for (SkillGapReport g : history) {
                    if (g.getId() == reportId) {
                        latestGap = g;
                        break;
                    }
                }
            }
            if (latestGap == null) {
                latestGap = history.isEmpty() ? aiService.analyzeSkillGap(user.getId(), "Software Engineer", null) : history.get(0);
            }
        }

        List<Map<String, String>> roadmap = Collections.emptyList();
        if (latestGap != null && latestGap.getRoadmapJson() != null) {
            try {
                List<Map<String, String>> parsed = GSON.fromJson(latestGap.getRoadmapJson(), ROADMAP_LIST_TYPE);
                if (parsed != null) roadmap = parsed;
            } catch (Exception ignored) {}
        }

        request.setAttribute("latestGap", latestGap);
        request.setAttribute("skillGapHistory", history);
        request.setAttribute("activeJobs", activeJobs);
        request.setAttribute("roadmapSteps", roadmap);
    }

    public static void populateInterviewPrep(HttpServletRequest request, User user) {
        AiCareerService aiService = new AiCareerService();
        String category = request.getParameter("category");
        if (category == null || category.isBlank()) category = "ALL";
        String difficulty = request.getParameter("difficulty");
        if (difficulty == null || difficulty.isBlank()) difficulty = "ALL";

        request.setAttribute("prepCategory", category);
        request.setAttribute("prepDifficulty", difficulty);
        request.setAttribute("prepQuestions", aiService.getInterviewQuestions(user.getId(), category, difficulty));
        request.setAttribute("prepPct", aiService.getPrepCompletionPercentage(user.getId()));
        request.setAttribute("prepCategories", Arrays.asList("ALL", "JAVA", "OOP", "SQL", "JDBC", "SERVLETS", "JSP", "HTML", "CSS", "JAVASCRIPT", "REACT", "APTITUDE", "HR"));
    }

    public static void populateSavedJobs(HttpServletRequest request, User user) {
        CandidateService candService = new CandidateService();
        Set<Integer> appliedIds = new HashSet<>();
        for (Application a : candService.getApplications(user.getId())) {
            appliedIds.add(a.getJobId());
        }
        request.setAttribute("savedJobs", candService.getSavedJobs(user.getId()));
        request.setAttribute("appliedJobIds", appliedIds);
    }

    public static void populateRecruiterDashboard(HttpServletRequest request, HttpSession session, User user) {
        AuthService authService = new AuthService();
        RecruiterService recService = new RecruiterService();
        JobService jobService = new JobService();

        Recruiter rec = authService.getRecruiterProfile(user.getId());
        int recruiterId = (rec != null) ? rec.getId() : 0;
        int companyId = (rec != null) ? rec.getCompanyId() : 0;
        String recStatus = (rec != null && rec.getStatus() != null) ? rec.getStatus() : "PENDING";

        if (rec != null) {
            session.setAttribute("recruiterId", recruiterId);
            session.setAttribute("companyId", companyId);
            session.setAttribute("recruiterStatus", recStatus);
        }

        Company company = companyId > 0 ? recService.getCompany(companyId) : null;
        List<Job> myJobs = recruiterId > 0 ? recService.getMyJobs(recruiterId) : Collections.emptyList();
        List<Application> applicants = recruiterId > 0 ? recService.getApplicants(recruiterId) : Collections.emptyList();
        List<Interview> interviews = recruiterId > 0 ? recService.getMyInterviews(recruiterId) : Collections.emptyList();
        List<Category> categories = jobService.getAllCategories();
        Map<String, Object> analytics = recruiterId > 0 ? recService.getRecruiterAnalytics(recruiterId) : Collections.emptyMap();

        request.setAttribute("recruiterProfile", rec);
        request.setAttribute("recruiterStatus", recStatus);
        request.setAttribute("company", company);
        request.setAttribute("myJobs", myJobs);
        request.setAttribute("applicants", applicants);
        request.setAttribute("interviews", interviews);
        request.setAttribute("categories", categories);
        request.setAttribute("analytics", analytics);
    }

    public static void populateAdminDashboard(HttpServletRequest request) {
        AdminService adminService = new AdminService();
        String userKeyword = SecurityUtil.nonNull(request.getParameter("userKeyword"));
        String userRoleFilter = SecurityUtil.nonNull(request.getParameter("userRole"));
        if (userRoleFilter.isEmpty()) userRoleFilter = "ALL";

        List<Job> allJobs = adminService.getAllJobs();
        Map<Integer, List<String>> fraudReasonsMap = new LinkedHashMap<>();
        for (Job j : allJobs) {
            List<String> reasons = adminService.getSuspiciousJobReasons(j);
            if (!reasons.isEmpty()) fraudReasonsMap.put(j.getId(), reasons);
        }

        List<Category> categories = adminService.getAllCategories();
        Map<Integer, Integer> categoryJobCounts = new LinkedHashMap<>();
        for (Category c : categories) {
            categoryJobCounts.put(c.getId(), adminService.countJobsInCategory(c.getId()));
        }

        request.setAttribute("stats", adminService.getPlatformStats());
        request.setAttribute("analytics", adminService.getDetailedAnalytics());
        request.setAttribute("recruiters", adminService.getAllRecruiters());
        request.setAttribute("verificationHistory", adminService.getRecruiterVerificationHistory(15));
        request.setAttribute("allJobs", allJobs);
        request.setAttribute("fraudReasonsMap", fraudReasonsMap);
        request.setAttribute("categories", categories);
        request.setAttribute("categoryJobCounts", categoryJobCounts);
        request.setAttribute("allUsers", adminService.searchUsers(userKeyword, userRoleFilter));
        request.setAttribute("userKeyword", userKeyword);
        request.setAttribute("userRoleFilter", userRoleFilter);
        request.setAttribute("auditLogs", adminService.getAuditLogs(25));
        request.setAttribute("contactMessages", adminService.getContactMessages());
        request.setAttribute("systemSettings", adminService.getSystemSettings());
    }
}
