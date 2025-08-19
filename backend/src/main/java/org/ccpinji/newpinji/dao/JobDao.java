package org.ccpinji.newpinji.dao;

import org.ccpinji.newpinji.entity.Job;
import org.ccpinji.newpinji.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 职位数据访问对象
 */
public class JobDao {
    
    /**
     * 创建职位
     */
    public boolean createJob(Job job) {
        String sql = "INSERT INTO jobs (title, description, requirement, job_category_id, city_code, " +
                     "salary_min, salary_max, experience_requirement, education_requirement, headcount, " +
                     "status, is_hot, views, created_by, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, job.getTitle());
            stmt.setString(2, job.getDescription());
            stmt.setString(3, job.getRequirement());
            stmt.setInt(4, job.getJobCategoryId());
            stmt.setString(5, job.getCityCode());
            stmt.setInt(6, job.getSalaryMin());
            stmt.setInt(7, job.getSalaryMax());
            stmt.setString(8, job.getExperienceRequirement());
            stmt.setString(9, job.getEducationRequirement());
            stmt.setInt(10, job.getHeadcount());
            stmt.setInt(11, job.getStatus() != null ? job.getStatus() : 1);
            stmt.setInt(12, job.getIsHot() != null ? job.getIsHot() : 0);
            stmt.setInt(13, job.getViews() != null ? job.getViews() : 0);
            stmt.setInt(14, job.getCreatedBy());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    job.setNid(rs.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 更新职位
     */
    public boolean updateJob(Job job) {
        String sql = "UPDATE jobs SET title = ?, description = ?, requirement = ?, job_category_id = ?, " +
                     "city_code = ?, salary_min = ?, salary_max = ?, experience_requirement = ?, " +
                     "education_requirement = ?, headcount = ?, status = ?, is_hot = ?, updated_at = NOW() " +
                     "WHERE nid = ? AND created_by = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, job.getTitle());
            stmt.setString(2, job.getDescription());
            stmt.setString(3, job.getRequirement());
            stmt.setInt(4, job.getJobCategoryId());
            stmt.setString(5, job.getCityCode());
            stmt.setInt(6, job.getSalaryMin());
            stmt.setInt(7, job.getSalaryMax());
            stmt.setString(8, job.getExperienceRequirement());
            stmt.setString(9, job.getEducationRequirement());
            stmt.setInt(10, job.getHeadcount());
            stmt.setInt(11, job.getStatus());
            stmt.setInt(12, job.getIsHot());
            stmt.setInt(13, job.getNid());
            stmt.setInt(14, job.getCreatedBy());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 根据ID获取职位详情
     */
    public Job getJobById(Integer jobId) {
        String sql = "SELECT * FROM jobs WHERE nid = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, jobId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToJob(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 获取所有活跃职位列表
     */
    public List<Job> getAllActiveJobs() {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE status = 1 ORDER BY created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                jobs.add(mapResultSetToJob(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }
    
    /**
     * 获取指定公司的所有职位
     */
    public List<Job> getJobsByCompany(Integer companyId) {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE created_by = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, companyId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                jobs.add(mapResultSetToJob(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }
    
    /**
     * 删除职位
     */
    public boolean deleteJob(Integer jobId, Integer companyId) {
        String sql = "DELETE FROM jobs WHERE nid = ? AND created_by = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, jobId);
            stmt.setInt(2, companyId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 增加职位浏览次数
     */
    public boolean incrementViews(Integer jobId) {
        String sql = "UPDATE jobs SET views = views + 1 WHERE nid = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, jobId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 删除公司下所有职位
     */
    public boolean deleteJobsByCompanyId(Integer companyId) {
        String sql = "DELETE FROM jobs WHERE created_by = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, companyId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 删除职位的所有申请
     */
    public boolean deleteJobApplicationsByJobId(Integer jobId) {
        String sql = "DELETE FROM job_applications WHERE job_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, jobId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 将ResultSet映射为Job对象
     */
    private Job mapResultSetToJob(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setNid(rs.getInt("nid"));
        job.setTitle(rs.getString("title"));
        job.setDescription(rs.getString("description"));
        job.setRequirement(rs.getString("requirement"));
        job.setJobCategoryId(rs.getInt("job_category_id"));
        job.setCityCode(rs.getString("city_code"));
        job.setSalaryMin(rs.getInt("salary_min"));
        job.setSalaryMax(rs.getInt("salary_max"));
        job.setExperienceRequirement(rs.getString("experience_requirement"));
        job.setEducationRequirement(rs.getString("education_requirement"));
        job.setHeadcount(rs.getInt("headcount"));
        job.setStatus(rs.getInt("status"));
        job.setIsHot(rs.getInt("is_hot"));
        job.setViews(rs.getInt("views"));
        job.setCreatedBy(rs.getInt("created_by"));
        job.setCreatedAt(rs.getTimestamp("created_at"));
        job.setUpdatedAt(rs.getTimestamp("updated_at"));
        return job;
    }
} 