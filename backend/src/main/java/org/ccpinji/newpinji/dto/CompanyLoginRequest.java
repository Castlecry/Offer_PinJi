package org.ccpinji.newpinji.dto;

/**
 * 公司登录请求DTO
 */
public class CompanyLoginRequest {
    private String name;            // 公司名称
    private String password;        // 密码
    private String role;            // 角色
    private Integer captchaKey;     // 验证码key
    private String captchaCode;     // 验证码
    
    public CompanyLoginRequest() {}
    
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