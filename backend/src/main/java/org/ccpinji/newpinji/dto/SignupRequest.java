package org.ccpinji.newpinji.dto;

/**
 * 注册请求DTO
 */
public class SignupRequest {
    private String username;        // 用户名或公司名称
    private String password;        // 密码
    private String rePassword;      // 确认密码
    private String role;            // 角色：user-用户，company-公司
    private Integer captchaKey;     // 验证码key
    private String captchaCode;     // 验证码
    
    public SignupRequest() {}
    
    // Getter和Setter方法
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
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