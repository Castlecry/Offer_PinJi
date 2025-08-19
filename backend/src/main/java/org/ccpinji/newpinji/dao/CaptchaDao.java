package org.ccpinji.newpinji.dao;

import org.ccpinji.newpinji.entity.Captcha;
import org.ccpinji.newpinji.util.DatabaseUtil;

import java.sql.*;

/**
 * 验证码数据访问对象
 */
public class CaptchaDao {
    
    /**
     * 验证验证码
     */
    public boolean verifyCaptcha(Integer captchaKey, String captchaCode) {
        String sql = "SELECT COUNT(*) FROM captcha WHERE captchaKey = ? AND captchaCode = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, captchaKey);
            stmt.setString(2, captchaCode);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * 根据key获取验证码
     */
    public Captcha getCaptchaByKey(Integer captchaKey) {
        String sql = "SELECT * FROM captcha WHERE captchaKey = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, captchaKey);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToCaptcha(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * 将ResultSet映射为Captcha对象
     */
    private Captcha mapResultSetToCaptcha(ResultSet rs) throws SQLException {
        Captcha captcha = new Captcha();
        captcha.setCaptchaKey(rs.getInt("captchaKey"));
        captcha.setCaptchaCode(rs.getString("captchaCode"));
        return captcha;
    }
} 