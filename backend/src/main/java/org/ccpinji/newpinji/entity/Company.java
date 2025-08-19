package org.ccpinji.newpinji.entity;

/**
 * 公司实体类
 */
public class Company {
    private Integer companyID;
    private String name;
    private String password;
    
    public Company() {}
    
    public Company(String name, String password) {
        this.name = name;
        this.password = password;
    }
    
    // Getter和Setter方法
    public Integer getCompanyID() {
        return companyID;
    }
    
    public void setCompanyID(Integer companyID) {
        this.companyID = companyID;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    @Override
    public String toString() {
        return "Company{" +
                "companyID=" + companyID +
                ", name='" + name + '\'' +
                '}';
    }
} 