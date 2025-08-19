package org.ccpinji.newpinji.dto;

/**
 * 包含token的职位更新请求DTO
 */
public class JobUpdateRequestWithToken {
    private String token;                   // JWT token
    private Integer jobId;                  // 职位ID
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
    
    public JobUpdateRequestWithToken() {}
    
    // Getter和Setter方法
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public Integer getJobId() {
        return jobId;
    }
    
    public void setJobId(Integer jobId) {
        this.jobId = jobId;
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
    
    /**
     * 转换为JobUpdateRequest（不包含token）
     */
    public JobUpdateRequest toJobUpdateRequest() {
        JobUpdateRequest request = new JobUpdateRequest();
        request.setJobId(this.jobId);
        request.setTitle(this.title);
        request.setDescription(this.description);
        request.setRequirement(this.requirement);
        request.setJobCategoryId(this.jobCategoryId);
        request.setCityCode(this.cityCode);
        request.setSalaryMin(this.salaryMin);
        request.setSalaryMax(this.salaryMax);
        request.setExperienceRequirement(this.experienceRequirement);
        request.setEducationRequirement(this.educationRequirement);
        request.setHeadcount(this.headcount);
        request.setStatus(this.status);
        request.setIsHot(this.isHot);
        return request;
    }
    
    @Override
    public String toString() {
        return "JobUpdateRequestWithToken{" +
                "jobId=" + jobId +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", jobCategoryId=" + jobCategoryId +
                ", cityCode='" + cityCode + '\'' +
                ", salaryMin=" + salaryMin +
                ", salaryMax=" + salaryMax +
                ", status=" + status +
                ", isHot=" + isHot +
                '}';
    }
} 