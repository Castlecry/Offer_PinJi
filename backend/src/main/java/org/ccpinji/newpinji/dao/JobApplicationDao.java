package org.ccpinji.newpinji.dao;

import org.ccpinji.newpinji.entity.JobApplication;
import org.ccpinji.newpinji.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JobApplicationDao {
    public int insert(JobApplication app) throws SQLException {
        String sql = "INSERT INTO job_applications (job_id, user_id, status, review_notes, reviewed_at, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, app.getJobId());
            ps.setInt(2, app.getUserId());
            ps.setString(3, app.getStatus());
            ps.setString(4, app.getReviewNotes());
            ps.setTimestamp(5, app.getReviewedAt());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public int update(JobApplication app) throws SQLException {
        String sql = "UPDATE job_applications SET status=?, review_notes=?, reviewed_at=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, app.getStatus());
            ps.setString(2, app.getReviewNotes());
            ps.setTimestamp(3, app.getReviewedAt());
            ps.setInt(4, app.getId());
            return ps.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM job_applications WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    public JobApplication findById(int id) throws SQLException {
        String sql = "SELECT * FROM job_applications WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public List<JobApplication> findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM job_applications WHERE user_id=? ORDER BY created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<JobApplication> findByJobId(int jobId) throws SQLException {
        String sql = "SELECT * FROM job_applications WHERE job_id=? ORDER BY created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<JobApplication> findAll() throws SQLException {
        String sql = "SELECT * FROM job_applications ORDER BY created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<JobApplication> findByUserIdWithJobAndCompany(int userId) throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, c.name AS company_name " +
                "FROM job_applications a " +
                "JOIN jobs j ON a.job_id = j.nid " +
                "JOIN company c ON j.created_by = c.companyID " +
                "WHERE a.user_id=? ORDER BY a.created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapWithJobAndCompany(rs));
            }
        }
        return list;
    }

    public List<JobApplication> findByJobIdWithJobAndCompany(int jobId) throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, c.name AS company_name " +
                "FROM job_applications a " +
                "JOIN jobs j ON a.job_id = j.nid " +
                "JOIN company c ON j.created_by = c.companyID " +
                "WHERE a.job_id=? ORDER BY a.created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapWithJobAndCompany(rs));
            }
        }
        return list;
    }

    public List<JobApplication> findAllWithJobAndCompany() throws SQLException {
        String sql = "SELECT a.*, j.title AS job_title, c.name AS company_name " +
                "FROM job_applications a " +
                "JOIN jobs j ON a.job_id = j.nid " +
                "JOIN company c ON j.created_by = c.companyID " +
                "ORDER BY a.created_at DESC";
        List<JobApplication> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapWithJobAndCompany(rs));
            }
        }
        return list;
    }

    private JobApplication map(ResultSet rs) throws SQLException {
        JobApplication app = new JobApplication();
        app.setId(rs.getInt("id"));
        app.setJobId(rs.getInt("job_id"));
        app.setUserId(rs.getInt("user_id"));
        app.setStatus(rs.getString("status"));
        app.setReviewNotes(rs.getString("review_notes"));
        app.setReviewedAt(rs.getTimestamp("reviewed_at"));
        app.setCreatedAt(rs.getTimestamp("created_at"));
        return app;
    }

    private JobApplication mapWithJobAndCompany(ResultSet rs) throws SQLException {
        JobApplication app = map(rs);
        app.setJobTitle(rs.getString("job_title"));
        app.setCompanyName(rs.getString("company_name"));
        return app;
    }
} 