package com.careerconnect.controller;

import com.careerconnect.model.*;
import com.careerconnect.service.AiCareerService;
import com.careerconnect.service.CandidateService;
import com.careerconnect.util.PdfTextExtractor;
import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;

@WebServlet("/seeker/*")
@MultipartConfig(
    fileSizeThreshold = 1024 * 256,
    maxFileSize = 5 * 1024 * 1024,      // 5 MB
    maxRequestSize = 6 * 1024 * 1024    // 6 MB
)
public class JobSeekerServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final long MAX_PDF_BYTES = 5L * 1024L * 1024L;

    private final CandidateService candidateService = new CandidateService();
    private final AiCareerService aiCareerService = new AiCareerService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/apply";

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        // Multipart requests validate CSRF after parts are parsed
        if (request.getContentType() != null && request.getContentType().toLowerCase().startsWith("multipart/")) {
            if (!SecurityUtil.isValidCsrfToken(request)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
                return;
            }
        }

        String clientIp = SecurityUtil.getClientIp(request);

        switch (path) {
            case "/apply":
                handleApply(request, response, user, clientIp);
                break;
            case "/withdraw":
                handleWithdraw(request, response, user, clientIp);
                break;
            case "/save-job":
                handleSaveJob(request, response, user, true);
                break;
            case "/unsave-job":
                handleSaveJob(request, response, user, false);
                break;
            case "/profile/update":
                handleProfileUpdate(request, response, user, clientIp);
                break;
            case "/education/add":
                handleAddEducation(request, response, user);
                break;
            case "/education/delete":
                handleDeleteEducation(request, response, user);
                break;
            case "/experience/add":
                handleAddExperience(request, response, user);
                break;
            case "/experience/delete":
                handleDeleteExperience(request, response, user);
                break;
            case "/skill/add":
                handleAddSkill(request, response, user);
                break;
            case "/skill/delete":
                handleDeleteSkill(request, response, user);
                break;
            case "/project/add":
                handleAddProject(request, response, user);
                break;
            case "/project/delete":
                handleDeleteProject(request, response, user);
                break;
            case "/certification/add":
                handleAddCertification(request, response, user);
                break;
            case "/certification/delete":
                handleDeleteCertification(request, response, user);
                break;
            case "/resume/upload":
                handleResumeUpload(request, response, user);
                break;
            case "/resume/primary":
                handleSetPrimaryResume(request, response, user);
                break;
            case "/resume/delete":
                handleDeleteResume(request, response, user);
                break;
            case "/notification/read":
                int notifId = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
                if (notifId > 0) candidateService.markNotificationRead(notifId, user.getId());
                response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp?msg=notifications_read#notifications");
                break;
            case "/notifications/read":
                candidateService.markAllNotificationsRead(user.getId());
                response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp?msg=notifications_read");
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp");
                break;
        }
    }

    private void handleWithdraw(HttpServletRequest request, HttpServletResponse response, User user, String clientIp)
            throws IOException {
        int appId = SecurityUtil.parsePositiveInt(request.getParameter("applicationId"), 0);
        if (appId > 0 && candidateService.withdrawApplication(appId, user.getId(), clientIp)) {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp?msg=application_withdrawn#applications");
        } else {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp?msg=error#applications");
        }
    }

    private void handleApply(HttpServletRequest request, HttpServletResponse response, User user, String clientIp)
            throws IOException {
        int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
        if (jobId <= 0) {
            response.sendRedirect(request.getContextPath() + "/jobs/browse");
            return;
        }
        String coverLetter = SecurityUtil.nonNull(request.getParameter("coverLetter"));
        String resumePath = request.getParameter("resumePath");
        if (resumePath != null && !resumePath.isBlank()) {
            resumePath = SecurityUtil.sanitizeFilename(resumePath);
        }

        String status = candidateService.applyForJob(user, jobId, coverLetter, resumePath, clientIp);
        if ("applied_success".equals(status)) {
            response.sendRedirect(request.getContextPath() + "/user-dashboard.jsp?msg=applied_success");
        } else if ("already_applied".equals(status)) {
            response.sendRedirect(request.getContextPath() + "/jobs/detail?id=" + jobId + "&msg=already_applied");
        } else {
            response.sendRedirect(request.getContextPath() + "/jobs/detail?id=" + jobId + "&msg=apply_error");
        }
    }

    private void handleSaveJob(HttpServletRequest request, HttpServletResponse response, User user, boolean save)
            throws IOException {
        int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
        if (jobId > 0) {
            if (save) candidateService.saveJob(user.getId(), jobId);
            else candidateService.removeSavedJob(user.getId(), jobId);
        }
        String redirect = request.getParameter("redirect");
        if (redirect != null && !redirect.isEmpty() && redirect.startsWith(request.getContextPath())) {
            response.sendRedirect(redirect);
        } else {
            response.sendRedirect(request.getContextPath() + "/saved-jobs.jsp?msg=" + (save ? "job_saved" : "job_unsaved"));
        }
    }

    private void handleProfileUpdate(HttpServletRequest request, HttpServletResponse response, User user, String clientIp)
            throws IOException {
        String name = SecurityUtil.nonNull(request.getParameter("name"));
        String phone = SecurityUtil.nonNull(request.getParameter("phone"));
        String bio = SecurityUtil.nonNull(request.getParameter("bio"));
        String headline = SecurityUtil.nonNull(request.getParameter("headline"));
        String location = SecurityUtil.nonNull(request.getParameter("location"));
        String linkedinUrl = SecurityUtil.nonNull(request.getParameter("linkedinUrl"));
        String githubUrl = SecurityUtil.nonNull(request.getParameter("githubUrl"));

        if (!SecurityUtil.isSafeUrl(linkedinUrl) || !SecurityUtil.isSafeUrl(githubUrl)) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_url");
            return;
        }

        if (!name.isEmpty()) user.setName(name);
        user.setPhone(phone);
        user.setBio(bio);
        user.setHeadline(headline);
        user.setLocation(location);
        user.setLinkedinUrl(linkedinUrl);
        user.setGithubUrl(githubUrl);

        if (candidateService.updatePersonalProfile(user, clientIp)) {
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            session.setAttribute("userName", user.getName());
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated");
        } else {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=update_failed");
        }
    }

    private void handleAddEducation(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        Education edu = new Education();
        edu.setUserId(user.getId());
        edu.setDegree(SecurityUtil.nonNull(request.getParameter("degree")));
        edu.setInstitution(SecurityUtil.nonNull(request.getParameter("institution")));
        edu.setFieldOfStudy(SecurityUtil.nonNull(request.getParameter("fieldOfStudy")));
        edu.setGrade(SecurityUtil.nonNull(request.getParameter("grade")));
        try { edu.setStartYear(Integer.parseInt(request.getParameter("startYear"))); } catch (Exception e) { edu.setStartYear(2022); }
        try { edu.setEndYear(Integer.parseInt(request.getParameter("endYear"))); } catch (Exception e) { edu.setEndYear(2026); }
        candidateService.addEducation(edu);
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#education");
    }

    private void handleDeleteEducation(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.deleteEducation(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#education");
    }

    private void handleAddExperience(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        Experience exp = new Experience();
        exp.setUserId(user.getId());
        exp.setTitle(SecurityUtil.nonNull(request.getParameter("title")));
        exp.setCompanyName(SecurityUtil.nonNull(request.getParameter("companyName")));
        exp.setLocation(SecurityUtil.nonNull(request.getParameter("location")));
        exp.setStartDate(SecurityUtil.nonNull(request.getParameter("startDate")));
        exp.setEndDate(SecurityUtil.nonNull(request.getParameter("endDate")));
        exp.setDescription(SecurityUtil.nonNull(request.getParameter("description")));
        candidateService.addExperience(exp);
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#experience");
    }

    private void handleDeleteExperience(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.deleteExperience(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#experience");
    }

    private void handleAddSkill(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        String skillName = SecurityUtil.nonNull(request.getParameter("skillName"));
        if (!skillName.isEmpty()) {
            for (String s : skillName.split(",")) {
                candidateService.addSkill(user.getId(), s.trim());
            }
        }
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#skills");
    }

    private void handleDeleteSkill(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        String skillName = request.getParameter("skillName");
        candidateService.removeSkill(user.getId(), skillName);
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#skills");
    }

    private void handleAddProject(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        String projectUrl = SecurityUtil.nonNull(request.getParameter("projectUrl"));
        String githubUrl = SecurityUtil.nonNull(request.getParameter("githubUrl"));
        if (!SecurityUtil.isSafeUrl(projectUrl) || !SecurityUtil.isSafeUrl(githubUrl)) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_url#projects");
            return;
        }
        Project p = new Project();
        p.setUserId(user.getId());
        p.setTitle(SecurityUtil.nonNull(request.getParameter("title")));
        p.setDescription(SecurityUtil.nonNull(request.getParameter("description")));
        p.setTechStack(SecurityUtil.nonNull(request.getParameter("techStack")));
        p.setProjectUrl(projectUrl);
        p.setGithubUrl(githubUrl);
        p.setStartDate(SecurityUtil.nonNull(request.getParameter("startDate")));
        p.setEndDate(SecurityUtil.nonNull(request.getParameter("endDate")));
        candidateService.addProject(p);
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#projects");
    }

    private void handleDeleteProject(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.deleteProject(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#projects");
    }

    private void handleAddCertification(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        String credUrl = SecurityUtil.nonNull(request.getParameter("credentialUrl"));
        if (!SecurityUtil.isSafeUrl(credUrl)) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_url#certifications");
            return;
        }
        Certification c = new Certification();
        c.setUserId(user.getId());
        c.setName(SecurityUtil.nonNull(request.getParameter("name")));
        c.setIssuingOrg(SecurityUtil.nonNull(request.getParameter("issuingOrg")));
        c.setIssueDate(SecurityUtil.nonNull(request.getParameter("issueDate")));
        c.setExpiryDate(SecurityUtil.nonNull(request.getParameter("expiryDate")));
        c.setCredentialId(SecurityUtil.nonNull(request.getParameter("credentialId")));
        c.setCredentialUrl(credUrl);
        candidateService.addCertification(c);
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#certifications");
    }

    private void handleDeleteCertification(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.deleteCertification(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#certifications");
    }

    private void handleResumeUpload(HttpServletRequest request, HttpServletResponse response, User user)
            throws ServletException, IOException {
        Part filePart = request.getPart("resumeFile");
        if (filePart == null || filePart.getSize() == 0) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_pdf");
            return;
        }
        if (filePart.getSize() > MAX_PDF_BYTES) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=pdf_too_large");
            return;
        }

        String submittedName = SecurityUtil.sanitizeFilename(filePart.getSubmittedFileName());
        if (!submittedName.toLowerCase().endsWith(".pdf")) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_pdf");
            return;
        }

        byte[] bytes;
        try (InputStream is = filePart.getInputStream()) {
            bytes = is.readAllBytes();
        }
        if (!SecurityUtil.isPdfMagicBytes(bytes)) {
            response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=invalid_pdf");
            return;
        }

        String safeFileName = "user_" + user.getId() + "_" + System.currentTimeMillis() + "_" + submittedName;
        String realUploadDir = getServletContext().getRealPath("/uploads/resumes");
        if (realUploadDir != null) {
            File dir = new File(realUploadDir);
            if (!dir.exists()) dir.mkdirs();
            Files.write(new File(dir, safeFileName).toPath(), bytes);
        }

        String extractedText = PdfTextExtractor.extractText(bytes);
        ResumeAnalysis analysis = aiCareerService.analyzeResume(user.getId(), null, safeFileName, extractedText, "Software Engineer");

        Resume resume = new Resume();
        resume.setUserId(user.getId());
        resume.setFileName(safeFileName);
        resume.setFilePath("uploads/resumes/" + safeFileName);
        resume.setPrimary(true);
        resume.setExtractedText(extractedText);
        resume.setAiScore(analysis.getAtsScore());
        resume.setAiFeedback(analysis.getSuggestions());
        candidateService.saveResume(resume);

        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=resume_uploaded#resume");
    }

    private void handleSetPrimaryResume(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.setPrimaryResume(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#resume");
    }

    private void handleDeleteResume(HttpServletRequest request, HttpServletResponse response, User user) throws IOException {
        int id = SecurityUtil.parsePositiveInt(request.getParameter("id"), 0);
        if (id > 0) candidateService.deleteResume(id, user.getId());
        response.sendRedirect(request.getContextPath() + "/profile.jsp?msg=profile_updated#resume");
    }
}
