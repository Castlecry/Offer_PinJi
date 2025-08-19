package org.ccpinji.newpinji.entity;

import java.util.Date;

/**
 * 职位实体类
 */
public class Job {
    private Integer nid;                    // 职位ID
    private String title;                   // 职位标题
    private String description;             // 职位描述
    private String requirement;             // 职位要求
    private Integer jobCategoryId;          // 职位分类ID
    private String cityCode;                // 城市代码
    private Integer salaryMin;              // 最低薪资
    private Integer salaryMax;              // 最高薪资
    private String experienceRequirement;   // 经验要求
    private String educationRequirement;    // 学历要求
    private Integer headcount;              // 招聘人数
    private Integer status;                 // 状态：1-招聘中，0-已结束
    private Integer isHot;                  // 是否热门：1-是，0-否
    private Integer views;                  // 浏览次数
    private Integer createdBy;              // 创建人ID（公司ID）
    private Date createdAt;                 // 创建时间
    private Date updatedAt;                 // 更新时间
    
    public Job() {}
    
    // Getter和Setter方法
    public Integer getNid() {
        return nid;
    }
    
    public void setNid(Integer nid) {
        this.nid = nid;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getRequirement() {
        return requirement;
    }
    
    public void setRequirement(String requirement) {
        this.requirement = requirement;
    }
    
    public Integer getJobCategoryId() {
        return jobCategoryId;
    }
    
    public void setJobCategoryId(Integer jobCategoryId) {
        this.jobCategoryId = jobCategoryId;
    }
    
    public String getCityCode() {
        return cityCode;
    }
    
    public void setCityCode(String cityCode) {
        this.cityCode = cityCode;
    }
    
    public Integer getSalaryMin() {
        return salaryMin;
    }
    
    public void setSalaryMin(Integer salaryMin) {
        this.salaryMin = salaryMin;
    }
    
    public Integer getSalaryMax() {
        return salaryMax;
    }
    
    public void setSalaryMax(Integer salaryMax) {
        this.salaryMax = salaryMax;
    }
    
    public String getExperienceRequirement() {
        return experienceRequirement;
    }
    
    public void setExperienceRequirement(String experienceRequirement) {
        this.experienceRequirement = experienceRequirement;
    }
    
    public String getEducationRequirement() {
        return educationRequirement;
    }
    
    public void setEducationRequirement(String educationRequirement) {
        this.educationRequirement = educationRequirement;
    }
    
    public Integer getHeadcount() {
        return headcount;
    }
    
    public void setHeadcount(Integer headcount) {
        this.headcount = headcount;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getIsHot() {
        return isHot;
    }
    
    public void setIsHot(Integer isHot) {
        this.isHot = isHot;
    }
    
    public Integer getViews() {
        return views;
    }
    
    public void setViews(Integer views) {
        this.views = views;
    }
    
    public Integer getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(Integer createdBy) {
        this.createdBy = createdBy;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "Job{" +
                "nid=" + nid +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", jobCategoryId=" + jobCategoryId +
                ", cityCode='" + cityCode + '\'' +
                ", salaryMin=" + salaryMin +
                ", salaryMax=" + salaryMax +
                ", status=" + status +
                ", isHot=" + isHot +
                ", createdBy=" + createdBy +
                '}';
    }
} 