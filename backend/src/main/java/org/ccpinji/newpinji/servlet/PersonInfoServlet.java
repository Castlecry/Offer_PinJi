package org.ccpinji.newpinji.servlet; // 假设你的Servlet放在这个包下

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import org.ccpinji.newpinji.util.DatabaseUtil; // 导入你的数据库工具类
import org.ccpinji.newpinji.util.JwtUtil;     // 导入你的JWT工具类
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Type;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@WebServlet("/api/user") // 定义Servlet的URL路径，与前端请求路径匹配
public class PersonInfoServlet extends HttpServlet {

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
    }

    private static final Logger logger = LoggerFactory.getLogger(PersonInfoServlet.class);

    // Gson 实例用于 JSON 序列化和反序列化
    // 注意：这里设置了日期格式，以确保Timestamp转换为前端期望的ISO 8601格式
    private final Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8"); // 设置响应内容类型为JSON，并指定UTF-8编码
        PrintWriter out = response.getWriter();

        // 1. 获取并验证 Token
        String authHeader = request.getHeader("Authorization");
        String token = null;
        Integer userId = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // 移除 "Bearer " 前缀

            System.out.println("Token: " + token);
            // 使用 JwtUtil 验证和解析 Token
            if (!JwtUtil.isValidToken(token)) {
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token无效或已过期，请重新登录");
                return;
            }

            userId = JwtUtil.getUserIdFromToken(token);
            String role = JwtUtil.getRoleFromToken(token);

            if (userId == null || !"user".equals(role)) { // 确保是用户token
                sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "Token无效：无法获取用户ID或角色不符");
                return;
            }

        } else {
            sendErrorResponse(response, HttpServletResponse.SC_UNAUTHORIZED, "缺少认证Token或格式不正确");
            return;
        }

        // 2. 从数据库查询用户信息和简历信息
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseUtil.getConnection(); // 使用 DatabaseUtil 获取连接

            // SQL 查询已更新：现在从 users 表中选择 birthday
            String sql = "SELECT u.created_at AS registerDate, u.birthday AS birthday, " + // 添加 userBirthday
                    "r.name AS realName,u.password AS password, r.gender, r.phone, r.email, r.job_intention AS position, " +
                    "r.education_experience, r.work_experience, r.skills " +
                    "FROM users u JOIN resume r ON u.id = r.user_id WHERE u.id = ?";

            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            rs = pstmt.executeQuery();

            if (rs.next()) {
                // 组装 userInfo
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("realName", rs.getString("realName"));
                userInfo.put("password", rs.getString("password"));
                // 处理性别字段：将中文转换为英文
                String gender = rs.getString("gender");
                switch (gender != null ? gender : "") {
                    case "男":
                        userInfo.put("gender", "male");
                        break;
                    case "女":
                        userInfo.put("gender", "female");
                        break;
                    case "保密":
                        userInfo.put("gender", "other");
                        break;
                    default:
                        userInfo.put("gender", "other"); // 默认值，处理空或未知情况
                        break;
                }

                // 处理 birthday 字段：从数据库中读取
//                Timestamp userBirthdayTimestamp = rs.getTimestamp("userBirthday");
//                if (userBirthdayTimestamp != null) {
//                    // 转换为 ISO 8601 格式，与前端期望的 "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'" 匹配
//                    userInfo.put("birthday", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(userBirthdayTimestamp));
//                } else {
//                    userInfo.put("birthday", ""); // 如果数据库中没有生日，返回空字符串
//                }
                userInfo.put("birthday", rs.getString("birthday"));
                userInfo.put("phone", rs.getString("phone"));
                userInfo.put("email", rs.getString("email"));
                userInfo.put("position", rs.getString("position")); // job_intention 对应前端的 position

                // 处理 registerDate 字段
                Timestamp registerDateTimestamp = rs.getTimestamp("registerDate");
                if (registerDateTimestamp != null) {
                    userInfo.put("registerDate", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").format(registerDateTimestamp));
                } else {
                    userInfo.put("registerDate", "");
                }

                // 处理 educationList
                List<Map<String, Object>> educationList = new ArrayList<>();
                String educationExperienceJson = rs.getString("education_experience");
                if (educationExperienceJson != null && !educationExperienceJson.trim().isEmpty()) {
                    try {
                        Type educationListType = new TypeToken<List<Map<String, Object>>>(){}.getType();
                        educationList = gson.fromJson(educationExperienceJson, educationListType);
                    } catch (JsonSyntaxException e) {
                        logger.error("用户ID {} 的教育经历JSON解析失败: {}", userId, educationExperienceJson, e);
                    }
                }

                // 处理 skillsList
                List<String> skillsList = new ArrayList<>();
                String skillsJson = rs.getString("skills");
                if (skillsJson != null && !skillsJson.trim().isEmpty()) {
                    try {
                        Type skillsListType = new TypeToken<List<String>>(){}.getType();
                        skillsList = gson.fromJson(skillsJson, skillsListType);
                    } catch (JsonSyntaxException e) {
                        logger.error("用户ID {} 的技能JSON解析失败: {}", userId, skillsJson, e);
                    }
                }

                // 组装最终响应数据
                Map<String, Object> responseData = new HashMap<>();
                responseData.put("userInfo", userInfo);
                responseData.put("educationList", educationList);
                responseData.put("skillsList", skillsList);

                Map<String, Object> finalResponse = new HashMap<>();
                finalResponse.put("code", 200);
                finalResponse.put("data", responseData);
                finalResponse.put("message", "获取个人信息成功");

                out.print(gson.toJson(finalResponse));
                logger.info("成功获取用户ID {} 的个人信息", userId);

            } else {
                // 未找到用户或简历信息
                logger.warn("未找到用户ID {} 的个人信息或简历", userId);
                sendErrorResponse(response, HttpServletResponse.SC_NOT_FOUND, "未找到该用户的个人信息");
            }

        } catch (SQLException e) {
            logger.error("数据库操作失败: ", e);
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "服务器内部错误，请稍后再试");
        } finally {
            DatabaseUtil.closeConnection(conn);
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                logger.error("关闭PreparedStatement或ResultSet失败: ", e);
            }
        }
    }

    // 辅助方法：发送错误响应
    private void sendErrorResponse(HttpServletResponse response, int statusCode, String message) throws IOException {
        response.setStatus(statusCode);
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("code", statusCode);
        errorResponse.put("message", message);
        String jsonError = gson.toJson(errorResponse);
        response.getWriter().print(jsonError);
        logger.warn("发送错误响应：状态码={}, 消息={}", statusCode, message);
    }
}