package org.ccpinji.newpinji.servlet;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;
import org.ccpinji.newpinji.util.DatabaseUtil;
import org.ccpinji.newpinji.util.JwtUtil;

@WebServlet("/api/resume")
public class ResumeDataServlet extends HttpServlet {

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    // 简历数据模型
    public static class ResumeData {
        private String name;           // 姓名
        private String gender;         // 性别
        private int age;              // 年龄
        private String phone;         // 联系电话
        private String email;         // 电子邮箱
        private String jobIntention;  // 求职意向
        private String educationExperience; // 教育经历
        private String workExperience;      // 工作经历
        private String skills;        // 技能特长

        // Getters and Setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getGender() { return gender; }
        public void setGender(String gender) { this.gender = gender; }

        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }

        public String getPhone() { return phone; }
        public void setPhone(String phone) { this.phone = phone; }

        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }

        public String getJobIntention() { return jobIntention; }
        public void setJobIntention(String jobIntention) { this.jobIntention = jobIntention; }

        public String getEducationExperience() { return educationExperience; }
        public void setEducationExperience(String educationExperience) { this.educationExperience = educationExperience; }

        public String getWorkExperience() { return workExperience; }
        public void setWorkExperience(String workExperience) { this.workExperience = workExperience; }

        public String getSkills() { return skills; }
        public void setSkills(String skills) { this.skills = skills; }
    }

    // 从token中解析userId - 修复返回类型为Integer
    private Integer getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7); // 移除 "Bearer " 前缀
        } else {
            // 也可以从参数中获取token
            token = request.getParameter("token");
        }

        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        try {
            // 先验证token是否有效
            if (!JwtUtil.isValidToken(token)) {
                return null;
            }

            // 验证是否为用户token
            if (!JwtUtil.isUserToken(token)) {
                return null;
            }

            // 使用JwtUtil工具类解析token获取userId
            return JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            System.err.println("Token解析失败: " + e.getMessage());
            return null;
        }
    }

    // POST请求：保存简历数据
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 设置CORS头部
        setCorsHeaders(response);

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 从token中获取userId
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"code\": 500, \"message\": \"Invalid or missing token\"}");
            return;
        }

        try {
            // 读取JSON数据
            StringBuilder jsonBuffer = new StringBuilder();
            String line;
            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    jsonBuffer.append(line);
                }
            }

            String jsonData = jsonBuffer.toString();
            if (jsonData.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"code\": 500, \"message\": \"Request body is empty\"}");
                return;
            }

            // 解析JSON
            Gson gson = new Gson();
            ResumeData resumeData = gson.fromJson(jsonData, ResumeData.class);

            System.out.println("接收到的JSON数据: " + jsonData);
            System.out.println("解析后的用户ID: " + userId);
            if (resumeData != null) {
                System.out.println("解析后的简历数据: name=" + resumeData.getName() +
                        ", gender=" + resumeData.getGender() + ", age=" + resumeData.getAge());
            }

            if (resumeData == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"code\": 500, \"message\": \"Invalid JSON data\"}");
                return;
            }

            // 验证必填字段
            if (!validateResumeData(resumeData)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"code\": 500, \"message\": \"Missing required fields: name, gender, age, phone, email\"}");
                return;
            }

            // 检查用户是否存在
            if (!userExists(userId)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"code\": 500, \"message\": \"User not found\"}");
                return;
            }

            // 检查该用户的简历记录是否存在
            if (!resumeExists(userId)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"code\": 500, \"message\": \"Resume record not found for this user\"}");
                return;
            }

            // 更新简历数据到数据库
            boolean code = updateResumeData(userId, resumeData);

            if (code) {
                response.getWriter().write("{\"code\": 200, \"message\": \"Resume updated codefully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"code\": 500, \"message\": \"Failed to update resume\"}");
            }

        } catch (JsonSyntaxException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"code\": 500, \"message\": \"Invalid JSON format: " + e.getMessage() + "\"}");
        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"code\": 500, \"message\": \"Database error: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"code\": 500, \"message\": \"Server error: " + e.getMessage() + "\"}");
        }
    }



    // 验证简历数据
    private boolean validateResumeData(ResumeData data) {
        return data.getName() != null && !data.getName().trim().isEmpty() &&
                data.getGender() != null && !data.getGender().trim().isEmpty() &&
                data.getAge() > 0 && data.getAge() < 150 &&
                data.getPhone() != null && !data.getPhone().trim().isEmpty() &&
                data.getEmail() != null && !data.getEmail().trim().isEmpty();
    }

    // 检查用户是否存在 - 修复参数类型为Integer
    private boolean userExists(Integer userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT COUNT(*) FROM users WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(1) > 0;
                    }
                }
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
        return false;
    }

    // 检查简历记录是否存在
    private boolean resumeExists(Integer userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT COUNT(*) FROM resume WHERE user_id = ?";
            System.out.println("检查简历记录是否存在，userId: " + userId);
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        int count = rs.getInt(1);
                        System.out.println("找到简历记录数量: " + count);
                        return count > 0;
                    }
                }
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
        return false;
    }

    // 更新简历数据到数据库（纯UPDATE操作）
    private boolean updateResumeData(Integer userId, ResumeData data) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();

            // 纯UPDATE操作 - 添加调试信息
            String sql = "UPDATE resume SET name = ?, gender = ?, age = ?, phone = ?, email = ?, " +
                    "job_intention = ?, education_experience = ?, work_experience = ?, skills = ?, " +
                    "updated_time = NOW() WHERE user_id = ?";

            System.out.println("执行UPDATE操作，userId: " + userId);
            System.out.println("SQL: " + sql);

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, data.getName());
                stmt.setString(2, data.getGender());
                stmt.setInt(3, data.getAge());
                stmt.setString(4, data.getPhone());
                stmt.setString(5, data.getEmail());
                stmt.setString(6, data.getJobIntention());
                stmt.setString(7, data.getEducationExperience());
                stmt.setString(8, data.getWorkExperience());
                stmt.setString(9, data.getSkills());
                stmt.setInt(10, userId);

                System.out.println("参数设置完成，准备执行更新...");
                int rowsAffected = stmt.executeUpdate();
                System.out.println("受影响的行数: " + rowsAffected);

                return rowsAffected > 0;
            }
        } catch (SQLException e) {
            System.err.println("UPDATE操作出错: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
    }

    // 从数据库获取简历数据 - 用于调试
    private ResumeData fetchResumeData(Integer userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT * FROM resume WHERE user_id = ?";
            System.out.println("查询简历数据，userId: " + userId);
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        ResumeData data = new ResumeData();
                        data.setName(rs.getString("name"));
                        data.setGender(rs.getString("gender"));
                        data.setAge(rs.getInt("age"));
                        data.setPhone(rs.getString("phone"));
                        data.setEmail(rs.getString("email"));
                        data.setJobIntention(rs.getString("job_intention"));
                        data.setEducationExperience(rs.getString("education_experience"));
                        data.setWorkExperience(rs.getString("work_experience"));
                        data.setSkills(rs.getString("skills"));

                        System.out.println("查询到的数据: name=" + data.getName() + ", phone=" + data.getPhone());
                        return data;
                    } else {
                        System.out.println("没有找到对应的简历记录");
                    }
                }
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
        return null;
    }
}