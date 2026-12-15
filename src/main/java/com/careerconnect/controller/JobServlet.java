package com.careerconnect.controller;

import com.careerconnect.model.Category;
import com.careerconnect.model.Job;
import com.careerconnect.model.Recruiter;
import com.careerconnect.model.User;
import com.careerconnect.service.AuthService;
import com.careerconnect.service.JobService;
import com.careerconnect.service.PortalDataLoader;
import com.careerconnect.util.SecurityUtil;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/jobs/*")
public class JobServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    private final JobService jobService = new JobService();
    private final AuthService authService = new AuthService();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/browse";

        switch (path) {
            case "/api":
                sendJobsJson(request, response);
                break;
            case "/detail":
                showJobDetail(request, response);
                break;
            case "/browse":
            default:
                browseJobs(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/create";

        switch (path) {
            case "/create":
                handleCreateJob(request, response);
                break;
            case "/edit":
                handleEditJob(request, response);
                break;
            case "/status":
                handleToggleStatus(request, response);
                break;
            case "/delete":
                handleDeleteJob(request, response);
                break;
            default:
                response.sendRedirect(request.getContextPath() + "/jobs/browse");
                break;
        }
    }

    private void browseJobs(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String keyword = request.getParameter("keyword");
        String categoryStr = request.getParameter("category");
        String location = request.getParameter("location");
        String jobType = request.getParameter("type");
        boolean featuredOnly = "true".equalsIgnoreCase(request.getParameter("featured"));

        int categoryId = 0;
        if (categoryStr != null && !categoryStr.isEmpty()) {
            try { categoryId = Integer.parseInt(categoryStr); } catch (NumberFormatException ignored) {}
        }

        List<Job> jobsList = jobService.searchJobs(keyword, categoryId, location, jobType, featuredOnly);
        List<Category> categoriesList = jobService.getAllCategories();

        request.setAttribute("jobs", jobsList);
        request.setAttribute("categories", categoriesList);
        request.setAttribute("paramKeyword", keyword);
        request.setAttribute("paramCategory", categoryId);
        request.setAttribute("paramLocation", location);
        request.setAttribute("paramType", jobType);
        request.setAttribute("paramFeatured", featuredOnly);
        PortalDataLoader.populateJobs(request);
        PortalDataLoader.populateNavbar(request);

        request.getRequestDispatcher("/jobs.jsp").forward(request, response);
    }

    private void sendJobsJson(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String keyword = request.getParameter("keyword");
        String categoryStr = request.getParameter("category");
        String location = request.getParameter("location");
        String jobType = request.getParameter("type");
        boolean featuredOnly = "true".equalsIgnoreCase(request.getParameter("featured"));

        int categoryId = 0;
        if (categoryStr != null && !categoryStr.isEmpty()) {
            try { categoryId = Integer.parseInt(categoryStr); } catch (NumberFormatException ignored) {}
        }

        List<Job> jobs = jobService.searchJobs(keyword, categoryId, location, jobType, featuredOnly);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        out.print(gson.toJson(jobs));
        out.flush();
    }

    private void showJobDetail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String idStr = request.getParameter("id");
        if (idStr == null) {
            response.sendRedirect(request.getContextPath() + "/jobs/browse");
            return;
        }

        int jobId;
        try {
            jobId = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/jobs/browse");
            return;
        }

        Job job = jobService.getJobById(jobId);
        if (job == null) {
            response.sendRedirect(request.getContextPath() + "/jobs/browse");
            return;
        }

        request.setAttribute("job", job);
        PortalDataLoader.populateJobDetail(request);
        PortalDataLoader.populateNavbar(request);
        request.getRequestDispatcher("/job-detail.jsp").forward(request, response);
    }

    private Recruiter resolveVerifiedRecruiter(HttpSession session, User user) {
        Recruiter rec = authService.getRecruiterProfile(user.getId());
        if (rec != null) {
            session.setAttribute("recruiterId", rec.getId());
            session.setAttribute("companyId", rec.getCompanyId());
            session.setAttribute("recruiterStatus", rec.getStatus());
        }
        return rec;
    }

    private void handleCreateJob(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Recruiter rec = resolveVerifiedRecruiter(session, user);
        if (rec == null || !"APPROVED".equalsIgnoreCase(rec.getStatus())) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=recruiter_unapproved");
            return;
        }

        String title = SecurityUtil.nonNull(request.getParameter("title"));
        int categoryId = SecurityUtil.parsePositiveInt(request.getParameter("categoryId"), 1);
        String description = SecurityUtil.nonNull(request.getParameter("description"));
        String requirements = SecurityUtil.nonNull(request.getParameter("requirements"));
        String location = SecurityUtil.nonNull(request.getParameter("location"));
        String jobType = SecurityUtil.nonNull(request.getParameter("jobType"));
        String salaryRange = SecurityUtil.nonNull(request.getParameter("salaryRange"));
        String experienceLevel = SecurityUtil.nonNull(request.getParameter("experienceLevel"));
        String skillsCsv = SecurityUtil.nonNull(request.getParameter("skillsCsv"));
        String deadline = SecurityUtil.nonNull(request.getParameter("deadline"));
        boolean featured = "on".equalsIgnoreCase(request.getParameter("featured")) || "true".equalsIgnoreCase(request.getParameter("featured"));

        Job job = new Job();
        job.setCompanyId(rec.getCompanyId());
        job.setRecruiterId(rec.getId());
        job.setCategoryId(categoryId);
        job.setTitle(title);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setLocation(location);
        job.setJobType(jobType.isEmpty() ? "FULL_TIME" : jobType);
        job.setSalaryRange(salaryRange);
        job.setExperienceLevel(experienceLevel);
        job.setSkillsCsv(skillsCsv);
        job.setDeadline(deadline);
        job.setFeatured(featured);
        job.setStatus("ACTIVE");

        if (jobService.createJob(job)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_posted");
        } else {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=error");
        }
    }

    private void handleEditJob(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Recruiter rec = resolveVerifiedRecruiter(session, user);
        int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
        Job job = jobId > 0 ? jobService.getJobById(jobId) : null;
        if (rec == null || job == null || job.getRecruiterId() != rec.getId()) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action");
            return;
        }

        job.setTitle(SecurityUtil.nonNull(request.getParameter("title")));
        int catId = SecurityUtil.parsePositiveInt(request.getParameter("categoryId"), 0);
        if (catId > 0) job.setCategoryId(catId);
        job.setDescription(SecurityUtil.nonNull(request.getParameter("description")));
        job.setRequirements(SecurityUtil.nonNull(request.getParameter("requirements")));
        job.setLocation(SecurityUtil.nonNull(request.getParameter("location")));
        job.setJobType(SecurityUtil.nonNull(request.getParameter("jobType")));
        job.setSalaryRange(SecurityUtil.nonNull(request.getParameter("salaryRange")));
        job.setExperienceLevel(SecurityUtil.nonNull(request.getParameter("experienceLevel")));
        job.setSkillsCsv(SecurityUtil.nonNull(request.getParameter("skillsCsv")));
        job.setDeadline(SecurityUtil.nonNull(request.getParameter("deadline")));
        job.setFeatured("on".equalsIgnoreCase(request.getParameter("featured")) || "true".equalsIgnoreCase(request.getParameter("featured")));
        jobService.updateJob(job);

        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_updated");
    }

    private void handleToggleStatus(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Recruiter rec = resolveVerifiedRecruiter(session, user);
        int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
        Job job = jobId > 0 ? jobService.getJobById(jobId) : null;
        if (rec == null || !"APPROVED".equalsIgnoreCase(rec.getStatus()) || job == null || job.getRecruiterId() != rec.getId()) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action");
            return;
        }

        String status = request.getParameter("status");
        if ("ACTIVE".equals(status) || "CLOSED".equals(status)) {
            jobService.updateJobStatus(jobId, status);
        }
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_updated");
    }

    private void handleDeleteJob(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;
        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        Recruiter rec = resolveVerifiedRecruiter(session, user);
        int jobId = SecurityUtil.parsePositiveInt(request.getParameter("jobId"), 0);
        Job job = jobId > 0 ? jobService.getJobById(jobId) : null;
        if (rec == null || job == null || job.getRecruiterId() != rec.getId()) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=unauthorized_action");
            return;
        }

        jobService.deleteJob(jobId);
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_deleted");
    }
}
