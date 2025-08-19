package org.ccpinji.newpinji.dto;

/**
 * 公司注册请求DTO
 */
public class CompanySignupRequest {
    private String name;            // 公司名称
    private String password;        // 密码
    private String rePassword;      // 确认密码
    private String role;            // 角色
    private Integer captchaKey;     // 验证码key
    private String captchaCode;     // 验证码
    
    public CompanySignupRequest() {}
    
    // Getter和Setter方法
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
    
    public String getRePassword() {
        return rePassword;
    }
    
    public void setRePassword(String rePassword) {
        this.rePassword = rePassword;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public Integer getCaptchaKey() {
        return captchaKey;
    }
    
    public void setCaptchaKey(Integer captchaKey) {
        this.captchaKey = captchaKey;
    }
    
    public String getCaptchaCode() {
        return captchaCode;
    }
    
    public void setCaptchaCode(String captchaCode) {
        this.captchaCode = captchaCode;
    }
} 