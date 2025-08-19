package org.ccpinji.newpinji.service;

import org.ccpinji.newpinji.dao.UserDao;
import org.ccpinji.newpinji.dao.CaptchaDao;
import org.ccpinji.newpinji.entity.User;
import org.ccpinji.newpinji.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;

import java.util.List;

/**
 * 用户服务类
 */
public class UserService {
    private UserDao userDao = new UserDao();
    private CaptchaDao captchaDao = new CaptchaDao();
    
    /**
     * 用户登录
     */
    public String login(String username, String password, String role, Integer captchaKey, String captchaCode) {
        // 验证验证码
        if (!captchaDao.verifyCaptcha(captchaKey, captchaCode)) {
            return "验证码错误";
        }
        
        // 查找用户
        User user = userDao.findByUsername(username);
        if (user == null) {
            return "用户不存在";
        }
        
        // 验证密码
        if (!BCrypt.checkpw(password, user.getPassword())) {
            return "密码错误";
        }
        
        // 检查用户状态
        if (user.getStatus() != 1) {
            return "用户已被禁用";
        }
        
        // 生成JWT token
        return JwtUtil.generateUserToken(user.getId(), user.getUsername(), user.getRole());
    }
    
    /**
     * 用户注册
     */
    public String register(String username, String password, String rePassword, String role,
                          Integer captchaKey, String captchaCode) {
        // 验证验证码
        if (!captchaDao.verifyCaptcha(captchaKey, captchaCode)) {
            return "验证码错误";
        }
        
        // 验证密码
        if (!password.equals(rePassword)) {
            return "两次密码不一致";
        }
        
        // 检查用户名是否已存在
        if (userDao.isUsernameExists(username)) {
            return "用户名已存在";
        }
        
        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        user.setRole(role);
        user.setStatus(1);
        
        if (userDao.createUser(user)) {
            return "注册成功";
        } else {
            return "注册失败";
        }
    }
    
    /**
     * 根据ID获取用户信息
     */
    public User getUserById(Integer userId) {
        return userDao.findById(userId);
    }
    
    /**
     * 根据用户名获取用户信息
     */
    public User getUserByUsername(String username) {
        return userDao.findByUsername(username);
    }

    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userDao.getAllUsers();
    }

    /**
     * 删除用户
     */
    public boolean deleteUserById(Integer userId) {
        // 先删除简历
        userDao.deleteResumeByUserId(userId);
        // 再删除用户
        return userDao.deleteUserById(userId);
    }
} 