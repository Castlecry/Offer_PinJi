package org.ccpinji.newpinji.dto;

/**
 * 用户登录响应DTO
 */
public class LoginResponse {
    private String token;
    private UserInfo userInfo;
    
    public LoginResponse() {}
    
    // Getter和Setter方法
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public UserInfo getUserInfo() {
        return userInfo;
    }
    
    public void setUserInfo(UserInfo userInfo) {
        this.userInfo = userInfo;
    }
    
    /**
     * 用户信息
     */
    public static class UserInfo {
        private String userId;
        private String username;
        private String role;
        
        public UserInfo() {}
        
        public UserInfo(String userId, String username, String role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
        
        // Getter和Setter方法
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getUsername() {
            return username;
        }
        
        public void setUsername(String username) {
            this.username = username;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
    }
} 