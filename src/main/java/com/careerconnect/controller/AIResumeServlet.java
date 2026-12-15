package com.careerconnect.controller;

import com.careerconnect.model.Resume;
import com.careerconnect.model.ResumeAnalysis;
import com.careerconnect.model.User;
import com.careerconnect.service.AiCareerService;
import com.careerconnect.service.CandidateService;
import com.careerconnect.util.PdfTextExtractor;
import com.careerconnect.util.SecurityUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.*;

@WebServlet("/api/ai-resume")
@MultipartConfig(
    fileSizeThreshold = 1024 * 256,
    maxFileSize = 5 * 1024 * 1024,
    maxRequestSize = 6 * 1024 * 1024
)
public class AIResumeServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final long MAX_PDF_BYTES = 5L * 1024L * 1024L;

    private final AiCareerService aiCareerService = new AiCareerService();
    private final CandidateService candidateService = new CandidateService();
    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        int userId = (user != null) ? user.getId() : 0;

        String contentType = request.getContentType();
        boolean isMultipart = contentType != null && contentType.toLowerCase().startsWith("multipart/");
        if (isMultipart && session != null && user != null && !SecurityUtil.isValidCsrfToken(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token.");
            return;
        }

        String resumeText = request.getParameter("resumeText");
        String targetRole = request.getParameter("targetRole");
        String jobDescription = request.getParameter("jobDescription");
        String fileName = "Pasted Resume";
        Integer resumeId = null;
        boolean jspMode = "jsp".equalsIgnoreCase(request.getParameter("mode"));
        byte[] uploadedPdfBytes = null;
        String storedResumeName = null;
        String extractedText = "";

        if (isMultipart) {
            Part pdfPart = request.getPart("resumeFile");
            if (pdfPart != null && pdfPart.getSize() > 0) {
                String submitted = SecurityUtil.sanitizeFilename(pdfPart.getSubmittedFileName());
                if (pdfPart.getSize() > MAX_PDF_BYTES) {
                    sendValidationError(request, response, jspMode, "pdf_too_large", "PDF file size exceeds the 5 MB limit.");
                    return;
                }
                if (!submitted.toLowerCase().endsWith(".pdf")) {
                    sendValidationError(request, response, jspMode, "invalid_pdf", "Only .pdf resume documents are accepted.");
                    return;
                }
                try (InputStream is = pdfPart.getInputStream()) {
                    uploadedPdfBytes = is.readAllBytes();
                }
                if (!SecurityUtil.isPdfMagicBytes(uploadedPdfBytes)) {
                    sendValidationError(request, response, jspMode, "invalid_pdf", "Invalid PDF signature (%PDF- header missing).");
                    return;
                }
                fileName = submitted;
                extractedText = PdfTextExtractor.extractText(uploadedPdfBytes);
                if (!extractedText.isEmpty()) {
                    resumeText = extractedText + (resumeText != null && !resumeText.isBlank() ? "\n" + resumeText : "");
                }
                if (userId > 0) {
                    storedResumeName = "user_" + userId + "_" + System.currentTimeMillis() + "_" + submitted;
                    String dirPath = getServletContext().getRealPath("/uploads/resumes");
                    if (dirPath != null) {
                        File dir = new File(dirPath);
                        if (!dir.exists()) dir.mkdirs();
                        Files.write(new File(dir, storedResumeName).toPath(), uploadedPdfBytes);
                    }
                }
            }
        }

        if (targetRole == null || targetRole.trim().isEmpty()) {
            targetRole = "Software Engineer";
        }
        if (resumeText == null || resumeText.trim().isEmpty()) {
            sendValidationError(request, response, jspMode, "empty_resume_input", "Please upload a readable PDF resume or paste your resume text.");
            return;
        }

        ResumeAnalysis analysis = aiCareerService.analyzeResume(userId, resumeId, fileName, resumeText, targetRole, jobDescription);

        if (uploadedPdfBytes != null && userId > 0 && storedResumeName != null) {
            Resume r = new Resume();
            r.setUserId(userId);
            r.setFileName(storedResumeName);
            r.setFilePath("uploads/resumes/" + storedResumeName);
            r.setPrimary(true);
            r.setExtractedText(extractedText);
            r.setAiScore(analysis.getAtsScore());
            r.setAiFeedback(analysis.getSuggestions());
            candidateService.saveResume(r);
        }

        // If submitted from standard HTML form in resume-analyzer.jsp (wants redirect back to JSP UI)
        if (jspMode) {
            request.getSession(true).setAttribute("latestResumeAnalysis", analysis);
            response.sendRedirect(request.getContextPath() + "/resume-analyzer.jsp?msg=analysis_complete");
            return;
        }

        // Otherwise return rich JSON response (used by React widget & API tests)
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("score", analysis.getAtsScore());
        res.put("matchedKeywords", splitNonEmpty(analysis.getMatchedKeywords(), ","));
        res.put("missingKeywords", splitNonEmpty(analysis.getMissingKeywords(), ","));
        res.put("technicalSkills", splitNonEmpty(analysis.getTechnicalSkills(), ","));
        res.put("sectionFeedback", splitNonEmpty(analysis.getSectionFeedback(), "\\|"));
        res.put("targetRole", analysis.getTargetRole());
        res.put("fileName", analysis.getFileName());
        res.put("suggestions", splitNonEmpty(analysis.getSuggestions(), "\\|"));
        res.put("analysisSource", analysis.getAnalysisSource());
        res.put("atsStatus", analysis.getAtsScore() >= 80 ? "EXCELLENT_MATCH" : (analysis.getAtsScore() >= 65 ? "GOOD_MATCH" : "NEEDS_IMPROVEMENT"));

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(res));
        out.flush();
    }

    private void sendValidationError(HttpServletRequest request, HttpServletResponse response, boolean jspMode, String msgCode, String errorMessage)
            throws IOException {
        if (jspMode) {
            response.sendRedirect(request.getContextPath() + "/resume-analyzer.jsp?msg=" + msgCode);
            return;
        }
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        Map<String, Object> err = new LinkedHashMap<>();
        err.put("error", errorMessage);
        err.put("code", msgCode);
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(err));
        out.flush();
    }

    private List<String> splitNonEmpty(String raw, String regex) {
        List<String> list = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) return list;
        for (String part : raw.split(regex)) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) list.add(trimmed);
        }
        return list;
    }
}
