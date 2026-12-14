package com.careerconnect.controller;

import com.careerconnect.model.Category;
import com.careerconnect.model.Job;
import com.careerconnect.model.User;
import com.careerconnect.service.JobService;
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
        request.getRequestDispatcher("/job-detail.jsp").forward(request, response);
    }

    private void handleCreateJob(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("user") : null;

        if (user == null || !"RECRUITER".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        String title = request.getParameter("title");
        int categoryId = Integer.parseInt(request.getParameter("categoryId"));
        String description = request.getParameter("description");
        String requirements = request.getParameter("requirements");
        String location = request.getParameter("location");
        String jobType = request.getParameter("jobType");
        String salaryRange = request.getParameter("salaryRange");
        String experienceLevel = request.getParameter("experienceLevel");
        String skillsCsv = request.getParameter("skillsCsv");
        boolean featured = "on".equalsIgnoreCase(request.getParameter("featured")) || "true".equalsIgnoreCase(request.getParameter("featured"));

        Integer companyId = (Integer) session.getAttribute("companyId");
        Integer recruiterId = (Integer) session.getAttribute("recruiterId");
        if (companyId == null) companyId = 1;
        if (recruiterId == null) recruiterId = 1;

        Job job = new Job();
        job.setCompanyId(companyId);
        job.setRecruiterId(recruiterId);
        job.setCategoryId(categoryId);
        job.setTitle(title);
        job.setDescription(description);
        job.setRequirements(requirements);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setSalaryRange(salaryRange);
        job.setExperienceLevel(experienceLevel);
        job.setSkillsCsv(skillsCsv);
        job.setFeatured(featured);
        job.setStatus("ACTIVE");

        if (jobService.createJob(job)) {
            response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_posted");
        } else {
            request.setAttribute("error", "Failed to create job posting.");
            request.getRequestDispatcher("/recruiter-dashboard.jsp").forward(request, response);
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

        int jobId = Integer.parseInt(request.getParameter("jobId"));
        Job job = jobService.getJobById(jobId);
        if (job != null) {
            job.setTitle(request.getParameter("title"));
            String catStr = request.getParameter("categoryId");
            if (catStr != null && !catStr.isEmpty()) {
                job.setCategoryId(Integer.parseInt(catStr));
            }
            job.setDescription(request.getParameter("description"));
            job.setRequirements(request.getParameter("requirements"));
            job.setLocation(request.getParameter("location"));
            job.setJobType(request.getParameter("jobType"));
            job.setSalaryRange(request.getParameter("salaryRange"));
            job.setExperienceLevel(request.getParameter("experienceLevel"));
            job.setSkillsCsv(request.getParameter("skillsCsv"));
            job.setFeatured("on".equalsIgnoreCase(request.getParameter("featured")) || "true".equalsIgnoreCase(request.getParameter("featured")));
            jobService.updateJob(job);
        }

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

        int jobId = Integer.parseInt(request.getParameter("jobId"));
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

        int jobId = Integer.parseInt(request.getParameter("jobId"));
        jobService.deleteJob(jobId);
        response.sendRedirect(request.getContextPath() + "/recruiter-dashboard.jsp?msg=job_deleted");
    }
}
