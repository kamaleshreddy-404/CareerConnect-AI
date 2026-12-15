package com.careerconnect.controller;

import com.careerconnect.dao.ApplicationDAO;
import com.careerconnect.dao.RecruiterDAO;
import com.careerconnect.dao.ResumeDAO;
import com.careerconnect.model.Recruiter;
import com.careerconnect.model.User;
import com.careerconnect.util.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

@WebServlet({"/download-resume", "/view-resume"})
public class FileServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final ResumeDAO resumeDAO = new ResumeDAO();
    private final RecruiterDAO recruiterDAO = new RecruiterDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String fileName = request.getParameter("file");
        if (fileName == null || fileName.trim().isEmpty()) {
            fileName = "sample_resume.pdf";
        }

        // Prevent Directory Traversal
        fileName = SecurityUtil.sanitizeFilename(new File(fileName).getName());

        // Authorized download enforcement when HTTP session exists
        HttpSession session = request.getSession(false);
        if (session != null) {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Login required to access resumes.");
                return;
            }
            if ("JOB_SEEKER".equals(user.getRole())) {
                String expectedOwn = SecurityUtil.sanitizeFilename(user.getName().toLowerCase().replace(" ", "_") + "_resume.pdf");
                boolean owns = expectedOwn.equalsIgnoreCase(fileName) || resumeDAO.userOwnsResumeFile(user.getId(), fileName);
                if (!owns) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Unauthorized resume access.");
                    return;
                }
            } else if ("RECRUITER".equals(user.getRole())) {
                Integer recruiterIdObj = (Integer) session.getAttribute("recruiterId");
                int recruiterId = recruiterIdObj != null ? recruiterIdObj : 0;
                if (recruiterId <= 0) {
                    Recruiter rec = recruiterDAO.getRecruiterByUserId(user.getId());
                    if (rec != null) recruiterId = rec.getId();
                }
                if (recruiterId <= 0 || !applicationDAO.isRecruiterAuthorizedForResume(recruiterId, fileName)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN, "Recruiter is not authorized for this candidate resume.");
                    return;
                }
            }
        }

        // Search locations safely
        String[] searchPaths = {
            getServletContext().getRealPath("/uploads/resumes"),
            getServletContext().getRealPath("/uploads"),
            getServletContext().getRealPath("/")
        };

        File file = null;
        for (String path : searchPaths) {
            if (path != null) {
                File baseDir = new File(path).getCanonicalFile();
                File candidate = new File(baseDir, fileName).getCanonicalFile();
                if (candidate.getPath().startsWith(baseDir.getPath()) && candidate.exists() && candidate.isFile()) {
                    file = candidate;
                    break;
                }
            }
        }

        if (file == null || !file.exists()) {
            for (String path : searchPaths) {
                if (path != null) {
                    File candidate = new File(path, "sample_resume.pdf");
                    if (candidate.exists() && candidate.isFile()) {
                        file = candidate;
                        break;
                    }
                }
            }
        }

        String servletPath = request.getServletPath();
        String disposition = (servletPath != null && servletPath.contains("download-resume")) ? "attachment" : "inline";
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", disposition + "; filename=\"" + fileName + "\"");

        if (file != null && file.exists() && file.isFile()) {
            response.setContentLength((int) file.length());
            try (FileInputStream in = new FileInputStream(file);
                 OutputStream out = response.getOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush();
            }
        } else {
            String pdfContent = "%PDF-1.4\n" +
                "1 0 obj <</Type /Catalog /Pages 2 0 R>> endobj\n" +
                "2 0 obj <</Type /Pages /Kids [3 0 R] /Count 1>> endobj\n" +
                "3 0 obj <</Type /Page /Parent 2 0 R /Resources <</Font <</F1 4 0 R>>>> /MediaBox [0 0 612 792] /Contents 5 0 R>> endobj\n" +
                "4 0 obj <</Type /Font /Subtype /Type1 /BaseFont /Helvetica>> endobj\n" +
                "5 0 obj <</Length 120>> stream\n" +
                "BT\n" +
                "/F1 18 Tf\n" +
                "50 720 Td\n" +
                "(CareerConnect AI - Candidate Resume) Tj\n" +
                "0 -30 Td\n" +
                "/F1 12 Tf\n" +
                "(Resume document: " + fileName + ") Tj\n" +
                "ET\n" +
                "endstream endobj\n" +
                "xref\n" +
                "0 6\n" +
                "0000000000 65535 f \n" +
                "0000000009 00000 n \n" +
                "0000000056 00000 n \n" +
                "0000000111 00000 n \n" +
                "0000000223 00000 n \n" +
                "0000000289 00000 n \n" +
                "trailer <</Size 6 /Root 1 0 R>>\n" +
                "startxref\n" +
                "450\n" +
                "%%EOF";

            byte[] pdfBytes = pdfContent.getBytes(StandardCharsets.UTF_8);
            response.setContentLength(pdfBytes.length);
            try (OutputStream out = response.getOutputStream()) {
                out.write(pdfBytes);
                out.flush();
            }
        }
    }
}
