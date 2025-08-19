package org.ccpinji.newpinji.service;

import org.ccpinji.newpinji.dao.JobDao;
import org.ccpinji.newpinji.entity.Job;
import org.ccpinji.newpinji.dto.JobCreateRequest;
import org.ccpinji.newpinji.dto.JobUpdateRequest;

import java.util.Date;
import java.util.List;

/**
 * 职位服务类
 */
public class JobService {
    private JobDao jobDao = new JobDao();
    
    /**
     * 创建职位
     */
    public Job createJob(JobCreateRequest request, Integer companyId) {
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirement(request.getRequirement());
        job.setJobCategoryId(request.getJobCategoryId());
        job.setCityCode(request.getCityCode());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setExperienceRequirement(request.getExperienceRequirement());
        job.setEducationRequirement(request.getEducationRequirement());
        job.setHeadcount(request.getHeadcount());
        job.setStatus(1); // 默认招聘中
        job.setIsHot(request.getIsHot() != null ? request.getIsHot() : 0);
        job.setViews(0); // 初始浏览次数为0
        job.setCreatedBy(companyId);
        job.setCreatedAt(new Date());
        job.setUpdatedAt(new Date());
        
        if (jobDao.createJob(job)) {
            return job;
        }
        return null;
    }
    
    /**
     * 更新职位
     */
    public Job updateJob(JobUpdateRequest request, Integer companyId) {
        // 先获取原职位信息
        Job existingJob = jobDao.getJobById(request.getJobId());
        if (existingJob == null) {
            return null;
        }
        
        // 检查权限（只能更新自己公司的职位）
        if (!existingJob.getCreatedBy().equals(companyId)) {
            return null;
        }
        
        // 更新职位信息
        Job job = new Job();
        job.setNid(request.getJobId());
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setRequirement(request.getRequirement());
        job.setJobCategoryId(request.getJobCategoryId());
        job.setCityCode(request.getCityCode());
        job.setSalaryMin(request.getSalaryMin());
        job.setSalaryMax(request.getSalaryMax());
        job.setExperienceRequirement(request.getExperienceRequirement());
        job.setEducationRequirement(request.getEducationRequirement());
        job.setHeadcount(request.getHeadcount());
        job.setStatus(request.getStatus());
        job.setIsHot(request.getIsHot());
        job.setViews(existingJob.getViews()); // 保持原浏览次数
        job.setCreatedBy(companyId);
        job.setCreatedAt(existingJob.getCreatedAt()); // 保持原创建时间
        job.setUpdatedAt(new Date());
        
        if (jobDao.updateJob(job)) {
            return job;
        }
        return null;
    }
    
    /**
     * 获取职位详情
     */
    public Job getJobById(Integer jobId) {
        Job job = jobDao.getJobById(jobId);
        if (job != null) {
            // 增加浏览次数
            jobDao.incrementViews(jobId);
        }
        return job;
    }
    
    /**
     * 获取所有活跃职位列表
     */
    public List<Job> getAllActiveJobs() {
        return jobDao.getAllActiveJobs();
    }
    
    /**
     * 获取公司职位列表
     */
    public List<Job> getCompanyJobs(Integer companyId) {
        return jobDao.getJobsByCompany(companyId);
    }
    
    /**
     * 删除职位
     */
    public boolean deleteJob(Integer jobId, Integer companyId) {
        // 先删除该职位的所有申请
        jobDao.deleteJobApplicationsByJobId(jobId);
        // 再删除职位
        return jobDao.deleteJob(jobId, companyId);
    }
} 