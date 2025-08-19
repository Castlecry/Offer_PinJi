package org.ccpinji.newpinji.entity;

/**
 * 公司信息实体类，对应 companyinfo 表
 */
public class CompanyInfo {
    private Integer companyInfoId;
    private String location;
    private String phone;
    private String email;
    private Integer companyId;

    public CompanyInfo() {}

    // Getter和Setter方法
    public Integer getCompanyInfoId() {
        return companyInfoId;
    }

    public void setCompanyInfoId(Integer companyInfoId) {
        this.companyInfoId = companyInfoId;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Integer companyId) {
        this.companyId = companyId;
    }

    @Override
    public String toString() {
        return "CompanyInfo{" +
                "companyInfoId=" + companyInfoId +
                ", location='" + location + '\'' +
                ", phone='" + phone + '\'' +
                ", email='" + email + '\'' +
                ", companyId=" + companyId +
                '}';
    }
} 