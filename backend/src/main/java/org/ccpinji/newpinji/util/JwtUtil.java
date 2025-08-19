package org.ccpinji.newpinji.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 */
public class JwtUtil {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    
    // 使用安全的密钥（实际项目中应该从配置文件读取）
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);
    
    // Token过期时间：24小时
    private static final long EXPIRATION_TIME = 24 * 60 * 60 * 1000;
    
    /**
     * 生成公司登录token
     */
    public static String generateCompanyToken(Integer companyId, String companyName) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("companyId", companyId);
        claims.put("companyName", companyName);
        claims.put("role", "company");
        
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }
    
    /**
     * 生成用户登录token
     */
    public static String generateUserToken(Integer userId, String username,String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("role", role);
        
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }
    
    /**
     * 解析token获取Claims
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(SECRET_KEY)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            logger.error("Token解析失败", e);
            return null;
        }
    }
    
    /**
     * 从token中获取公司ID
     */
    public static Integer getCompanyIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            if (claims != null) {
                Object companyId = claims.get("companyId");
                if (companyId != null) {
                    return Integer.valueOf(companyId.toString());
                }
            }
        } catch (Exception e) {
            logger.error("从token获取公司ID失败", e);
        }
        return null;
    }
    
    /**
     * 从token中获取用户ID
     */
    public static Integer getUserIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            if (claims != null) {
                Object userId = claims.get("userId");
                if (userId != null) {
                    return Integer.valueOf(userId.toString());
                }
            }
        } catch (Exception e) {
            logger.error("从token获取用户ID失败", e);
        }
        return null;
    }
    
    /**
     * 从token中获取角色
     */
    public static String getRoleFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            if (claims != null) {
                Object role = claims.get("role");
                if (role != null) {
                    return role.toString();
                }
            }
        } catch (Exception e) {
            logger.error("从token获取角色失败", e);
        }
        return null;
    }
    
    /**
     * 验证token是否有效
     */
    public static boolean isValidToken(String token) {
        try {
            Claims claims = parseToken(token);
            if (claims != null) {
                // 检查是否过期
                return !claims.getExpiration().before(new Date());
            }
        } catch (Exception e) {
            logger.error("Token验证失败", e);
        }
        return false;
    }
    
    /**
     * 验证token是否为公司token
     */
    public static boolean isCompanyToken(String token) {
        String role = getRoleFromToken(token);
        return "company".equals(role);
    }
    
    /**
     * 验证token是否为用户token
     */
    public static boolean isUserToken(String token) {
        String role = getRoleFromToken(token);
        return "user".equals(role);
    }
} 