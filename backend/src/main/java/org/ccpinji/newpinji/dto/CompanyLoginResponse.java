package org.ccpinji.newpinji.dto;

/**
 * 公司登录响应DTO
 */
public class CompanyLoginResponse {
    private String token;
    private CompanyInfo companyInfo;
    
    public CompanyLoginResponse() {}
    
    // Getter和Setter方法
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public CompanyInfo getCompanyInfo() {
        return companyInfo;
    }
    
    public void setCompanyInfo(CompanyInfo companyInfo) {
        this.companyInfo = companyInfo;
    }
    
    /**
     * 公司信息
     */
    public static class CompanyInfo {
        private String companyId;
        private String companyName;
        private String role;
        
        public CompanyInfo() {}
        
        public CompanyInfo(String companyId, String companyName, String role) {
            this.companyId = companyId;
            this.companyName = companyName;
            this.role = role;
        }
        
        // Getter和Setter方法
        public String getCompanyId() {
            return companyId;
        }
        
        public void setCompanyId(String companyId) {
            this.companyId = companyId;
        }
        
        public String getCompanyName() {
            return companyName;
        }
        
        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
    }
} 