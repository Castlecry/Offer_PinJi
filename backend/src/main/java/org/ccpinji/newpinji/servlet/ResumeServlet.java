package org.ccpinji.newpinji.servlet;

import java.io.*;
import java.sql.*;
import java.net.URL;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.io.image.ImageDataFactory;

import org.ccpinji.newpinji.util.DatabaseUtil;
import org.ccpinji.newpinji.util.JwtUtil;

@WebServlet("/api/resume1/*")
public class ResumeServlet extends HttpServlet {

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
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public int getAge() {
            return age;
        }

        public void setAge(int age) {
            this.age = age;
        }

        public String getPhone() {
            return phone;
        }

        public void setPhone(String phone) {
            this.phone = phone;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }

        public String getJobIntention() {
            return jobIntention;
        }

        public void setJobIntention(String jobIntention) {
            this.jobIntention = jobIntention;
        }

        public String getEducationExperience() {
            return educationExperience;
        }

        public void setEducationExperience(String educationExperience) {
            this.educationExperience = educationExperience;
        }

        public String getWorkExperience() {
            return workExperience;
        }

        public void setWorkExperience(String workExperience) {
            this.workExperience = workExperience;
        }

        public String getSkills() {
            return skills;
        }

        public void setSkills(String skills) {
            this.skills = skills;
        }
    }

    // 从token中解析userId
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

            // 使用JWT工具类解析token获取userId
            return JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            System.err.println("Token解析失败: " + e.getMessage());
            return null;
        }
    }

    // 路由处理
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();
        String method = request.getMethod();

        // 根据路径和方法分发请求
        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/data")) {
            // /api/resume 或 /api/resume/data - 处理简历数据的增删改查
            if ("GET".equals(method)) {
                handleGetResumeData(request, response);
            } else if ("POST".equals(method)) {
                handleSaveResumeData(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } else if (pathInfo.equals("/generate") || pathInfo.equals("/pdf")) {
            // /api/resume/generate 或 /api/resume/pdf - 生成PDF简历
            if ("GET".equals(method)) {
                handleGenerateResumePDF(request, response);
            } else {
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            }
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    // 处理获取简历数据的GET请求
    private void handleGetResumeData(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 从token中获取userId
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\": false, \"message\": \"Invalid or missing token\"}");
            return;
        }

        try {
            ResumeData resumeData = fetchResumeData(userId);
            if (resumeData == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"success\": false, \"message\": \"Resume not found\"}");
                return;
            }

            Gson gson = new Gson();
            String jsonResponse = gson.toJson(resumeData);
            response.getWriter().write("{\"success\": true, \"data\": " + jsonResponse + "}");

        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"message\": \"Server error: " + e.getMessage() + "\"}");
        }
    }

    // 处理保存简历数据的POST请求
    private void handleSaveResumeData(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 从token中获取userId
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.getWriter().write("{\"success\": false, \"message\": \"Invalid or missing token\"}");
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
                response.getWriter().write("{\"success\": false, \"message\": \"Request body is empty\"}");
                return;
            }

            // 解析JSON
            Gson gson = new Gson();
            ResumeData resumeData = gson.fromJson(jsonData, ResumeData.class);

            if (resumeData == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"success\": false, \"message\": \"Invalid JSON data\"}");
                return;
            }

            // 验证必填字段
            if (!validateResumeData(resumeData)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"success\": false, \"message\": \"Missing required fields: name, gender, age, phone, email\"}");
                return;
            }

            // 检查用户是否存在
            if (!userExists(userId)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.getWriter().write("{\"success\": false, \"message\": \"User not found\"}");
                return;
            }

            // 保存到数据库
            boolean success = saveResumeData(userId, resumeData);

            if (success) {
                response.getWriter().write("{\"success\": true, \"message\": \"Resume saved successfully\"}");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().write("{\"success\": false, \"message\": \"Failed to save resume\"}");
            }

        } catch (JsonSyntaxException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"success\": false, \"message\": \"Invalid JSON format: " + e.getMessage() + "\"}");
        } catch (SQLException e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"message\": \"Database error: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"success\": false, \"message\": \"Server error: " + e.getMessage() + "\"}");
        }
    }

    // 处理生成PDF简历的GET请求
    private void handleGenerateResumePDF(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 从token中获取userId
        Integer userId = getUserIdFromToken(request);
        if (userId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid or missing token");
            return;
        }

        try {
            // 获取简历数据
            ResumeData resumeData = fetchResumeData(userId);
            if (resumeData == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Resume data not found for user: " + userId);
                return;
            }

            // 获取用户头像
            String avatarPath = fetchUserAvatar(userId);

            // 设置响应头
            response.setContentType("application/pdf");
            response.setCharacterEncoding("UTF-8");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + resumeData.getName() + "_Resume.pdf\"");
            response.setHeader("Cache-Control", "no-cache");

            // 生成PDF
            PdfWriter writer = new PdfWriter(response.getOutputStream());
            PdfDocument pdfDocument = new PdfDocument(writer);
            Document document = new Document(pdfDocument);

            generateResumePDF(document, resumeData, avatarPath);

            document.close();
            writer.close();

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Database error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Error generating resume: " + e.getMessage());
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

    // 检查用户是否存在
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

    // 保存简历数据到数据库
    private boolean saveResumeData(Integer userId, ResumeData data) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();

            // 使用INSERT ... ON DUPLICATE KEY UPDATE实现插入或更新
            String sql = "INSERT INTO resume (user_id, name, gender, age, phone, email, " +
                    "job_intention, education_experience, work_experience, skills) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "name = VALUES(name), gender = VALUES(gender), age = VALUES(age), " +
                    "phone = VALUES(phone), email = VALUES(email), " +
                    "job_intention = VALUES(job_intention), " +
                    "education_experience = VALUES(education_experience), " +
                    "work_experience = VALUES(work_experience), " +
                    "skills = VALUES(skills), " +
                    "updated_time = CURRENT_TIMESTAMP";

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, userId);
                stmt.setString(2, data.getName());
                stmt.setString(3, data.getGender());
                stmt.setInt(4, data.getAge());
                stmt.setString(5, data.getPhone());
                stmt.setString(6, data.getEmail());
                stmt.setString(7, data.getJobIntention());
                stmt.setString(8, data.getEducationExperience());
                stmt.setString(9, data.getWorkExperience());
                stmt.setString(10, data.getSkills());

                int rowsAffected = stmt.executeUpdate();
                return rowsAffected > 0;
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
    }

    // 从数据库获取简历数据
    private ResumeData fetchResumeData(Integer userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT * FROM resume WHERE user_id = ?";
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
                        return data;
                    }
                }
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
        return null;
    }

    // 获取用户头像路径
    private String fetchUserAvatar(Integer userId) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            String query = "SELECT avatar FROM users WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return rs.getString("avatar");
                    }
                }
            }
        } finally {
            DatabaseUtil.closeConnection(conn);
        }
        return null;
    }

    // 创建支持中文的字体
    private PdfFont createChineseFont() throws IOException {
        try {
            // 尝试使用系统中文字体
            String[] fontPaths = {
                    "/System/Library/Fonts/PingFang.ttc", // macOS
                    "/System/Library/Fonts/STHeiti Light.ttc", // macOS
                    "C:/Windows/Fonts/simsun.ttc", // Windows 宋体
                    "C:/Windows/Fonts/msyh.ttc", // Windows 微软雅黑
                    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", // Linux
                    "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc" // Linux Noto字体
            };

            for (String fontPath : fontPaths) {
                File fontFile = new File(fontPath);
                if (fontFile.exists()) {
                    return PdfFontFactory.createFont(fontPath, "Identity-H");
                }
            }

            // 如果系统字体都不存在，使用内嵌字体文件
            String resourceFontPath = getServletContext().getRealPath("/WEB-INF/fonts/chinese.ttf");
            File resourceFont = new File(resourceFontPath);
            if (resourceFont.exists()) {
                return PdfFontFactory.createFont(resourceFontPath, "Identity-H");
            }

        } catch (Exception e) {
            System.err.println("创建中文字体失败: " + e.getMessage());
        }

        // 如果都失败了，返回默认字体（但可能不支持中文）
        try {
            return PdfFontFactory.createFont();
        } catch (IOException e) {
            throw new RuntimeException("无法创建字体", e);
        }
    }

    // 生成简历PDF
    private void generateResumePDF(Document document, ResumeData data, String avatarPath) throws Exception {
        // 创建支持中文的字体
        PdfFont chineseFont = createChineseFont();
        PdfFont titleFont = chineseFont;
        PdfFont headerFont = chineseFont;
        PdfFont normalFont = chineseFont;

        DeviceRgb blueColor = new DeviceRgb(41, 128, 185);
        DeviceRgb lightGray = new DeviceRgb(245, 245, 245);

        // 页面标题
        document.add(new Paragraph("个人简历")
                .setFont(titleFont)
                .setFontSize(20)
                .setBold()
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(blueColor)
                .setMarginBottom(20));

        // 标题和头像区域
        Table headerTable = new Table(2);
        headerTable.setWidth(UnitValue.createPercentValue(100));

        // 头像单元格
        Cell avatarCell = new Cell();
        avatarCell.setBorder(null);
        avatarCell.setVerticalAlignment(VerticalAlignment.MIDDLE);
        avatarCell.setTextAlignment(TextAlignment.CENTER);
        avatarCell.setWidth(100);

        if (avatarPath != null && !avatarPath.trim().isEmpty()) {
            try {
                Image avatar;
                if (avatarPath.startsWith("http://") || avatarPath.startsWith("https://")) {
                    // 网络图片
                    avatar = new Image(ImageDataFactory.create(new URL(avatarPath)));
                } else {
                    // 本地文件路径
                    String fullPath = getServletContext().getRealPath("/") + avatarPath;
                    avatar = new Image(ImageDataFactory.create(fullPath));
                }
                avatar.setWidth(80);
                avatar.setHeight(80);
                avatar.setBorder(new SolidBorder(lightGray, 2));
                avatarCell.add(avatar);
            } catch (Exception e) {
                System.out.println("Avatar loading failed: " + e.getMessage());
                // 如果头像加载失败，显示默认占位符
                avatarCell.add(new Paragraph("头像")
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFont(normalFont)
                        .setFontSize(12)
                        .setBorder(new SolidBorder(lightGray, 2))
                        .setPadding(30));
            }
        } else {
            // 没有头像时的占位符
            avatarCell.add(new Paragraph("暂无头像")
                    .setTextAlignment(TextAlignment.CENTER)
                    .setFont(normalFont)
                    .setFontSize(12)
                    .setBorder(new SolidBorder(lightGray, 2))
                    .setPadding(30));
        }

        // 基本信息单元格
        Cell infoCell = new Cell();
        infoCell.setBorder(null);
        infoCell.setPaddingLeft(20);

        infoCell.add(new Paragraph(data.getName())
                .setFont(titleFont)
                .setFontSize(24)
                .setBold()
                .setFontColor(blueColor)
                .setMarginBottom(5));

        infoCell.add(new Paragraph(data.getGender() + " | " + data.getAge() + "岁")
                .setFont(normalFont)
                .setFontSize(12)
                .setMarginBottom(3));

        infoCell.add(new Paragraph("电话：" + data.getPhone())
                .setFont(normalFont)
                .setFontSize(11)
                .setMarginBottom(3));

        infoCell.add(new Paragraph("邮箱：" + data.getEmail())
                .setFont(normalFont)
                .setFontSize(11));

        headerTable.addCell(avatarCell);
        headerTable.addCell(infoCell);
        document.add(headerTable);

        // 分隔线
        document.add(new Paragraph()
                .setBorderBottom(new SolidBorder(blueColor, 2))
                .setMarginTop(15)
                .setMarginBottom(20));

        // 求职意向
        if (data.getJobIntention() != null && !data.getJobIntention().trim().isEmpty()) {
            addSection(document, "求职意向", headerFont, blueColor);
            document.add(new Paragraph(data.getJobIntention())
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15)
                    .setPadding(10)
                    .setBackgroundColor(lightGray));
        }

        // 教育经历
        if (data.getEducationExperience() != null && !data.getEducationExperience().trim().isEmpty()) {
            addSection(document, "教育经历", headerFont, blueColor);
            document.add(new Paragraph(data.getEducationExperience())
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15));
        }

        // 工作经历
        if (data.getWorkExperience() != null && !data.getWorkExperience().trim().isEmpty()) {
            addSection(document, "工作经历", headerFont, blueColor);
            document.add(new Paragraph(data.getWorkExperience())
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15));
        }

        // 技能特长
        if (data.getSkills() != null && !data.getSkills().trim().isEmpty()) {
            addSection(document, "技能特长", headerFont, blueColor);
            document.add(new Paragraph(data.getSkills())
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15));
        }

        // 页脚
        document.add(new Paragraph("此简历由系统自动生成")
                .setFont(normalFont)
                .setFontSize(8)
                .setTextAlignment(TextAlignment.CENTER)
                .setFontColor(ColorConstants.GRAY)
                .setMarginTop(30));
    }

    // 添加章节标题
    private void addSection(Document document, String title, PdfFont headerFont, DeviceRgb color) {
        document.add(new Paragraph(title)
                .setFont(headerFont)
                .setFontSize(14)
                .setBold()
                .setFontColor(color)
                .setMarginTop(15)
                .setMarginBottom(8)
                .setBorderBottom(new SolidBorder(color, 1)));
    }
}
