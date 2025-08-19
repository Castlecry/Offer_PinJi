package org.ccpinji.newpinji.entity;

/**
 * 验证码实体类
 */
public class Captcha {
    private Integer captchaKey;
    private String captchaCode;
    
    public Captcha() {}
    
    public Captcha(Integer captchaKey, String captchaCode) {
        this.captchaKey = captchaKey;
        this.captchaCode = captchaCode;
    }
    
    // Getter和Setter方法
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