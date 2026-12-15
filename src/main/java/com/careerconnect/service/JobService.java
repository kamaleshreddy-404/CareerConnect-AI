package com.careerconnect.service;

import com.careerconnect.dao.CategoryDAO;
import com.careerconnect.dao.JobDAO;
import com.careerconnect.model.Category;
import com.careerconnect.model.Job;

import java.util.List;

public class JobService {
    private final JobDAO jobDAO = new JobDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Job> getAllJobs() {
        return jobDAO.getAllJobs();
    }

    public List<Job> searchJobs(String keyword, int categoryId, String location, String jobType, boolean featuredOnly) {
        return jobDAO.searchJobsAdvanced(keyword, categoryId, location, jobType, featuredOnly);
    }

    public List<Job> getFeaturedJobs(int limit) {
        return jobDAO.getFeaturedJobs(limit);
    }

    public List<Job> getRecentJobs(int limit) {
        return jobDAO.getRecentJobs(limit);
    }

    public Job getJobById(int id) {
        return jobDAO.getJobById(id);
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public List<Job> getJobsByRecruiter(int recruiterId) {
        return jobDAO.getJobsByRecruiter(recruiterId);
    }

    public boolean createJob(Job job) {
        return jobDAO.createJob(job);
    }

    public boolean updateJob(Job job) {
        return jobDAO.updateJob(job);
    }

    public boolean updateJobStatus(int jobId, String status) {
        return jobDAO.updateJobStatus(jobId, status);
    }

    public boolean deleteJob(int jobId) {
        return jobDAO.deleteJob(jobId);
    }
}
