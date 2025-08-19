package org.ccpinji.newpinji.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import org.ccpinji.newpinji.util.DatabaseUtil;
import org.ccpinji.newpinji.util.JwtUtil;
import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/user/modify")
public class PersonInfoModifyServlet extends HttpServlet {

    private static final Logger logger = LoggerFactory.getLogger(PersonInfoModifyServlet.class);

    // Gson实例用于JSON序列化和反序列化
    private final Gson gson = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter out = response.getWriter();

        try {
            // 1. 获取并验证Token
            String authHeader = request.getHeader("Authorization");
            String token = null;
            Integer userId = null;

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                token = authHeader.substring(7); // 移除"Bearer "前缀

                logger.info("收到Token: {}", token);
                // 使用JwtUtil验证和解析Token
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

            // 2. 读取请求体中的JSON数据
            StringBuilder jsonBody = new StringBuilder();
            BufferedReader reader = request.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBody.append(line);
            }

            logger.info("接收到的JSON数据: {}", jsonBody.toString());

            // 3. 解析JSON数据
            Map<String, Object> requestData;
            try {
                requestData = gson.fromJson(jsonBody.toString(), Map.class);
            } catch (JsonSyntaxException e) {
                logger.error("JSON解析失败", e);
                sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "JSON格式不正确");
                return;
            }

            // 4. 提取数据 - 同时支持newPassword和password字段
            String realName = getStringValue(requestData, "realName");
            String gender = getStringValue(requestData, "gender");
            String birthday = getStringValue(requestData, "birthday");
            String phone = getStringValue(requestData, "phone");
            String email = getStringValue(requestData, "email");
            String newPassword = getStringValue(requestData, "newPassword");
            if (newPassword == null) {
                newPassword = getStringValue(requestData, "password");
            }

            logger.info("解析后的数据 - realName: {}, gender: {}, birthday: {}, phone: {}, email: {}, hasPassword: {}",
                    realName, gender, birthday, phone, email, (newPassword != null && !newPassword.trim().isEmpty()));

            // 5. 验证必填字段
            if (realName == null || realName.trim().isEmpty()) {
                sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "用户名不能为空");
                return;
            }

            // 6. 验证邮箱格式
            if (email != null && !email.trim().isEmpty() && !isValidEmail(email)) {
                sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "邮箱格式不正确");
                return;
            }

            // 7. 验证手机号格式
            if (phone != null && !phone.trim().isEmpty() && !isValidPhone(phone)) {
                sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "手机号格式不正确");
                return;
            }

            // 8. 解析生日
            Date birthdayDate = null;
            if (birthday != null && !birthday.trim().isEmpty()) {
                try {
                    LocalDate localDate = LocalDate.parse(birthday, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                    birthdayDate = Date.valueOf(localDate);
                } catch (DateTimeParseException e) {
                    sendErrorResponse(response, HttpServletResponse.SC_BAD_REQUEST, "生日格式不正确，请使用yyyy-MM-dd格式");
                    return;
                }
            }

            Connection conn = null;
            PreparedStatement pstmt = null;

            try {
                // 9. 获取数据库连接
                conn = DatabaseUtil.getConnection();
                conn.setAutoCommit(false);
                logger.info("开始处理用户信息修改，用户ID: {}", userId);

                // 10. 检查用户是否存在
                String checkUserSql = "SELECT id FROM users WHERE id = ?";
                pstmt = conn.prepareStatement(checkUserSql);
                pstmt.setInt(1, userId);
                ResultSet rs = pstmt.executeQuery();

                if (!rs.next()) {
                    sendErrorResponse(response, HttpServletResponse.SC_NOT_FOUND, "用户不存在");
                    logger.warn("用户不存在: {}", userId);
                    return;
                }
                rs.close();
                pstmt.close();

                // 11. 构建更新users表的SQL
                StringBuilder updateUserSql = new StringBuilder("UPDATE users SET updated_at = CURRENT_TIMESTAMP");
                int paramIndex = 1;

                if (birthdayDate != null) {
                    updateUserSql.append(", birthday = ?");
                }

                if (phone != null && !phone.trim().isEmpty()) {
                    updateUserSql.append(", phone = ?");
                }

                if (email != null && !email.trim().isEmpty()) {
                    updateUserSql.append(", email = ?");
                }

                if (newPassword != null && !newPassword.trim().isEmpty()) {
                    updateUserSql.append(", password = ?");
                }

                updateUserSql.append(" WHERE id = ?");

                logger.info("准备执行的users表更新SQL: {}", updateUserSql.toString());

                // 12. 执行更新users表
                pstmt = conn.prepareStatement(updateUserSql.toString());

                if (birthdayDate != null) {
                    pstmt.setDate(paramIndex++, birthdayDate);
                    logger.info("设置生日参数: {}", birthdayDate);
                }

                if (phone != null && !phone.trim().isEmpty()) {
                    pstmt.setString(paramIndex++, phone);
                    logger.info("设置手机号参数: {}", phone);
                }

                if (email != null && !email.trim().isEmpty()) {
                    pstmt.setString(paramIndex++, email);
                    logger.info("设置邮箱参数: {}", email);
                }

                if (newPassword != null && !newPassword.trim().isEmpty()) {
                    String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
                    pstmt.setString(paramIndex++, hashedPassword);
                    logger.info("设置密码参数 (已加密)");
                }

                pstmt.setInt(paramIndex, userId);
                logger.info("设置用户ID参数: {}", userId);

                int usersUpdated = pstmt.executeUpdate();
                pstmt.close();
                logger.info("Users表更新结果: {} 行", usersUpdated);

                // 13. 检查resume表是否存在该用户的记录
                String checkResumeSql = "SELECT COUNT(*) FROM resume WHERE user_id = ?";
                pstmt = conn.prepareStatement(checkResumeSql);
                pstmt.setInt(1, userId);
                ResultSet resumeRs = pstmt.executeQuery();
                boolean resumeExists = false;
                if (resumeRs.next() && resumeRs.getInt(1) > 0) {
                    resumeExists = true;
                }
                resumeRs.close();
                pstmt.close();

                logger.info("Resume表中是否存在用户记录: {}", resumeExists);

                // 14. 处理resume表的更新或插入
                if (resumeExists) {
                    // 如果resume记录存在，执行更新
                    updateResumeRecord(conn, userId, realName, gender, phone, email);
                } else {
                    // 如果resume记录不存在，创建新记录
                    insertResumeRecord(conn, userId, realName, gender, phone, email);
                }

                // 15. 提交事务
                conn.commit();
                logger.info("事务提交成功");

                if (usersUpdated > 0) {
                    sendSuccessResponse(response, "用户信息修改成功");
                    logger.info("用户信息修改成功，用户ID: {}", userId);
                } else {
                    sendErrorResponse(response, HttpServletResponse.SC_NOT_FOUND, "用户不存在");
                    logger.warn("用户不存在，用户ID: {}", userId);
                }

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                        logger.warn("数据库事务已回滚");
                    } catch (SQLException rollbackEx) {
                        logger.error("回滚事务失败", rollbackEx);
                    }
                }
                logger.error("数据库操作失败 - SQL State: {}, Error Code: {}, Message: {}",
                        e.getSQLState(), e.getErrorCode(), e.getMessage(), e);
                sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "数据库操作失败: " + e.getMessage());
            } finally {
                // 16. 关闭资源
                try {
                    if (pstmt != null) pstmt.close();
                    if (conn != null) {
                        conn.setAutoCommit(true);
                    }
                    DatabaseUtil.closeConnection(conn);
                } catch (SQLException e) {
                    logger.error("关闭数据库资源失败", e);
                }
            }

        } catch (Exception e) {
            sendErrorResponse(response, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "服务器内部错误");
            logger.error("服务器内部错误", e);
        }
    }

    /**
     * 更新现有的resume记录
     */
    private void updateResumeRecord(Connection conn, Integer userId, String realName, String gender,
                                    String phone, String email) throws SQLException {
        StringBuilder updateResumeSql = new StringBuilder("UPDATE resume SET updated_time = CURRENT_TIMESTAMP");
        int paramIndex = 1;

        if (realName != null && !realName.trim().isEmpty()) {
            updateResumeSql.append(", name = ?");
        }

        if (gender != null && !gender.trim().isEmpty()) {
            updateResumeSql.append(", gender = ?");
        }

        if (phone != null && !phone.trim().isEmpty()) {
            updateResumeSql.append(", phone = ?");
        }

        if (email != null && !email.trim().isEmpty()) {
            updateResumeSql.append(", email = ?");
        }

        updateResumeSql.append(" WHERE user_id = ?");

        logger.info("准备执行的resume表更新SQL: {}", updateResumeSql.toString());

        PreparedStatement pstmt = conn.prepareStatement(updateResumeSql.toString());

        if (realName != null && !realName.trim().isEmpty()) {
            pstmt.setString(paramIndex++, realName);
        }

        if (gender != null && !gender.trim().isEmpty()) {
            String chineseGender = convertGenderToChinese(gender);
            pstmt.setString(paramIndex++, chineseGender);
        }

        if (phone != null && !phone.trim().isEmpty()) {
            pstmt.setString(paramIndex++, phone);
        }

        if (email != null && !email.trim().isEmpty()) {
            pstmt.setString(paramIndex++, email);
        }

        pstmt.setInt(paramIndex, userId);

        int resumeUpdated = pstmt.executeUpdate();
        pstmt.close();

        logger.info("Resume表更新结果，用户ID: {}, 更新行数: {}", userId, resumeUpdated);
    }

    /**
     * 插入新的resume记录
     */
    private void insertResumeRecord(Connection conn, Integer userId, String realName, String gender,
                                    String phone, String email) throws SQLException {
        String insertResumeSql = "INSERT INTO resume (user_id, name, gender, phone, email, created_time, updated_time) VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)";

        logger.info("准备执行的resume表插入SQL: {}", insertResumeSql);

        PreparedStatement pstmt = conn.prepareStatement(insertResumeSql);
        pstmt.setInt(1, userId);
        pstmt.setString(2, realName != null ? realName : "");
        pstmt.setString(3, gender != null ? convertGenderToChinese(gender) : "");
        pstmt.setString(4, phone != null ? phone : "");
        pstmt.setString(5, email != null ? email : "");

        int resumeInserted = pstmt.executeUpdate();
        pstmt.close();

        logger.info("Resume表插入结果，用户ID: {}, 插入行数: {}", userId, resumeInserted);
    }

    /**
     * 转换性别为中文
     */
    private String convertGenderToChinese(String gender) {
        if (gender == null) return "";

        switch (gender.toLowerCase()) {
            case "male":
                return "男";
            case "female":
                return "女";
            case "other":
                return "保密";
            default:
                return gender; // 保持原值作为默认
        }
    }

    /**
     * 从Map中安全获取字符串值
     */
    private String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        String stringValue = value.toString().trim();
        return stringValue.isEmpty() ? null : stringValue;
    }

    /**
     * 验证邮箱格式
     */
    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    /**
     * 验证手机号格式（中国大陆手机号）
     */
    private boolean isValidPhone(String phone) {
        String phoneRegex = "^1[3-9]\\d{9}$";
        return phone.matches(phoneRegex);
    }

    /**
     * 发送成功响应
     */
    private void sendSuccessResponse(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("code", 200);
        successResponse.put("message", message);
        successResponse.put("data", null);
        String jsonResponse = gson.toJson(successResponse);
        response.getWriter().print(jsonResponse);
    }

    /**
     * 发送错误响应
     */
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