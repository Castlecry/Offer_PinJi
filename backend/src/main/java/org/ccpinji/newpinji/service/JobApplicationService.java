package org.ccpinji.newpinji.service;

import org.ccpinji.newpinji.dao.JobApplicationDao;
import org.ccpinji.newpinji.entity.JobApplication;

import java.sql.SQLException;
import java.util.List;

public class JobApplicationService {
    private JobApplicationDao dao = new JobApplicationDao();

    public int create(JobApplication app) throws SQLException {
        return dao.insert(app);
    }

    public int update(JobApplication app) throws SQLException {
        return dao.update(app);
    }

    public int delete(int id) throws SQLException {
        return dao.delete(id);
    }

    public JobApplication findById(int id) throws SQLException {
        return dao.findById(id);
    }

    public List<JobApplication> findByUserId(int userId) throws SQLException {
        return dao.findByUserId(userId);
    }

    public List<JobApplication> findByJobId(int jobId) throws SQLException {
        return dao.findByJobId(jobId);
    }

    public List<JobApplication> findAll() throws SQLException {
        return dao.findAll();
    }

    public List<JobApplication> findByUserIdWithJobAndCompany(int userId) throws SQLException {
        return dao.findByUserIdWithJobAndCompany(userId);
    }
    public List<JobApplication> findByJobIdWithJobAndCompany(int jobId) throws SQLException {
        return dao.findByJobIdWithJobAndCompany(jobId);
    }
    public List<JobApplication> findAllWithJobAndCompany() throws SQLException {
        return dao.findAllWithJobAndCompany();
    }
} 