package org.ccpinji.newpinji.servlet;

import java.io.*;
import java.net.URL;
import java.sql.*;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.io.font.constants.StandardFonts;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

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

@WebServlet("/api/generateResume")
public class ResumeGeneratorServlet extends HttpServlet {

    // PDF存储目录常量 - 修改为resources下的resume目录
    private static final String PDF_STORAGE_DIR = "resume";

    /**
     * 设置CORS头部
     */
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
        private String name;
        private String gender;
        private int age;
        private String phone;
        private String email;
        private String jobIntention;
        private String educationExperience;
        private String workExperience;
        private String skills;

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

    /**
     * 创建PDF存储目录 - 修改为resources下的resume目录
     */
    private String createPdfStorageDirectory() throws IOException {
        try {
            // 方法1：使用getResource获取resources目录
            URL resourceUrl = getClass().getClassLoader().getResource("");
            if (resourceUrl != null) {
                Path resourcesPath = Paths.get(resourceUrl.toURI());
                Path pdfDir = resourcesPath.resolve(PDF_STORAGE_DIR);

                if (!Files.exists(pdfDir)) {
                    Files.createDirectories(pdfDir);
                    System.out.println("Created PDF storage directory: " + pdfDir.toString());
                }

                return pdfDir.toString();
            }
        } catch (Exception e) {
            System.out.println("Method 1 failed, trying alternative approach: " + e.getMessage());
        }

        try {
            // 方法2：使用ServletContext获取Web应用根目录
            String webAppPath = getServletContext().getRealPath("/");
            if (webAppPath != null) {
                Path webAppDir = Paths.get(webAppPath);
                Path pdfDir = webAppDir.resolve("WEB-INF").resolve("classes").resolve(PDF_STORAGE_DIR);

                if (!Files.exists(pdfDir)) {
                    Files.createDirectories(pdfDir);
                    System.out.println("Created PDF storage directory: " + pdfDir.toString());
                }

                return pdfDir.toString();
            }
        } catch (Exception e) {
            System.out.println("Method 2 failed, trying final approach: " + e.getMessage());
        }

        // 方法3：使用系统临时目录作为备选
        String tempDir = System.getProperty("java.io.tmpdir");
        Path pdfDir = Paths.get(tempDir, "resume_pdfs");

        if (!Files.exists(pdfDir)) {
            Files.createDirectories(pdfDir);
            System.out.println("Created PDF storage directory in temp: " + pdfDir.toString());
        }

        return pdfDir.toString();
    }

    /**
     * 获取用户PDF文件路径 - 命名格式：userId.pdf
     */
    private String getUserPdfFilePath(Integer userId) throws IOException {
        String pdfDir = createPdfStorageDirectory();
        return Paths.get(pdfDir, userId + ".pdf").toString();
    }

    /**
     * 保存PDF到指定目录
     */
    private void savePdfToLocal(Integer userId, ResumeData resumeData, String avatarPath) throws Exception {
        String filePath = getUserPdfFilePath(userId);

        // 创建临时文件，避免生成过程中的文件冲突
        String tempFilePath = filePath + ".tmp";

        try (FileOutputStream fos = new FileOutputStream(tempFilePath);
             PdfWriter writer = new PdfWriter(fos);
             PdfDocument pdfDocument = new PdfDocument(writer);
             Document document = new Document(pdfDocument)) {

            // 生成PDF内容
            generateResumePDF(document, resumeData, avatarPath);

        } catch (Exception e) {
            // 如果生成失败，删除临时文件
            Files.deleteIfExists(Paths.get(tempFilePath));
            throw e;
        }

        // 生成成功后，将临时文件重命名为正式文件（实现覆盖）
        Files.move(Paths.get(tempFilePath), Paths.get(filePath), StandardCopyOption.REPLACE_EXISTING);

        System.out.println("PDF successfully saved to: " + filePath);
    }

    // 从token中解析userId
    private Integer getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        } else {
            token = request.getParameter("token");
        }

        if (token == null || token.trim().isEmpty()) {
            return null;
        }

        try {
            if (!JwtUtil.isValidToken(token)) {
                return null;
            }

            if (!JwtUtil.isUserToken(token)) {
                return null;
            }

            return JwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            System.err.println("Token解析失败: " + e.getMessage());
            return null;
        }
    }

    // 创建支持中文的字体
    private PdfFont createChineseFont() throws IOException {
        try {
            // 尝试使用WEB-INF/fonts/目录下的字体文件
            String resourceFontPath = getServletContext().getRealPath("/WEB-INF/fonts/");
            if (resourceFontPath != null) {
                File fontsDir = new File(resourceFontPath);
                if (fontsDir.exists()) {
                    File[] fontFiles = fontsDir.listFiles((dir, name) ->
                            name.toLowerCase().endsWith(".ttf") || name.toLowerCase().endsWith(".otf"));

                    if (fontFiles != null && fontFiles.length > 0) {
                        String fontPath = fontFiles[0].getAbsolutePath();
                        System.out.println("Using font: " + fontPath);
                        return PdfFontFactory.createFont(fontPath, "Identity-H");
                    }
                }
            }

            // 尝试使用系统中文字体
            String[] fontPaths = {
                    "C:/Windows/Fonts/msyh.ttf",
                    "C:/Windows/Fonts/simsun.ttc",
                    "C:/Windows/Fonts/simhei.ttf",
                    "/System/Library/Fonts/PingFang.ttc",
                    "/System/Library/Fonts/STHeiti Light.ttc",
                    "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf",
                    "/usr/share/fonts/opentype/noto/NotoSansCJK-Regular.ttc"
            };

            for (String fontPath : fontPaths) {
                File fontFile = new File(fontPath);
                if (fontFile.exists()) {
                    System.out.println("Using system font: " + fontPath);
                    return PdfFontFactory.createFont(fontPath, "Identity-H");
                }
            }

        } catch (Exception e) {
            System.err.println("创建中文字体失败: " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("Warning: Using default font, Chinese characters may not display correctly");
        return PdfFontFactory.createFont(StandardFonts.HELVETICA);
    }

    // GET请求：生成PDF简历并强制保存到本地
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setCorsHeaders(response);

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

            // 强制保存PDF到本地（覆盖已存在的文件）
            savePdfToLocal(userId, resumeData, avatarPath);
            System.out.println("PDF saved locally for user: " + userId);

            // 设置响应头 - 下载PDF文件
            response.setContentType("application/pdf");
            response.setCharacterEncoding("UTF-8");
            String fileName = resumeData.getName() + "_Resume.pdf";
            String encodedFileName = java.net.URLEncoder.encode(fileName, "UTF-8");
            response.setHeader("Content-Disposition",
                    "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + encodedFileName);
            response.setHeader("Cache-Control", "no-cache");

            // 生成PDF并输出到响应流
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

    // 解析JSON格式的教育经历
    private String formatEducationExperience(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return "";
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode educationArray = mapper.readTree(jsonStr);
            StringBuilder formatted = new StringBuilder();

            for (JsonNode education : educationArray) {
                String school = education.has("school") ? education.get("school").asText() : "";
                String degree = education.has("degree") ? education.get("degree").asText() : "";
                String major = education.has("major") ? education.get("major").asText() : "";
                String startDate = education.has("startDate") ? education.get("startDate").asText() : "";
                String endDate = education.has("endDate") ? education.get("endDate").asText() : "";

                formatted.append("• ").append(school);
                if (!degree.isEmpty() || !major.isEmpty()) {
                    formatted.append(" - ");
                    if (!degree.isEmpty()) {
                        String degreeText = degree.equals("bachelor") ? "本科" :
                                degree.equals("master") ? "硕士" :
                                        degree.equals("doctor") ? "博士" : degree;
                        formatted.append(degreeText);
                    }
                    if (!major.isEmpty()) {
                        formatted.append(" ").append(major);
                    }
                }
                if (!startDate.isEmpty() && !endDate.isEmpty()) {
                    formatted.append("\n  时间：").append(startDate).append(" 至 ").append(endDate);
                }
                formatted.append("\n\n");
            }

            return formatted.toString().trim();
        } catch (Exception e) {
            System.err.println("解析教育经历JSON失败: " + e.getMessage());
            return jsonStr;
        }
    }

    // 解析JSON格式的工作经历
    private String formatWorkExperience(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return "";
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode workArray = mapper.readTree(jsonStr);
            StringBuilder formatted = new StringBuilder();

            for (JsonNode work : workArray) {
                String company = work.has("company") ? work.get("company").asText() : "";
                String position = work.has("position") ? work.get("position").asText() : "";
                String startDate = work.has("startDate") ? work.get("startDate").asText() : "";
                String endDate = work.has("endDate") ? work.get("endDate").asText() : "";
                String description = work.has("description") ? work.get("description").asText() : "";

                formatted.append("• ").append(company);
                if (!position.isEmpty()) {
                    formatted.append(" - ").append(position);
                }
                if (!startDate.isEmpty() && !endDate.isEmpty()) {
                    formatted.append("\n  时间：").append(startDate).append(" 至 ").append(endDate);
                }
                if (!description.isEmpty()) {
                    formatted.append("\n  工作内容：").append(description);
                }
                formatted.append("\n\n");
            }

            return formatted.toString().trim();
        } catch (Exception e) {
            System.err.println("解析工作经历JSON失败: " + e.getMessage());
            return jsonStr;
        }
    }

    // 解析JSON格式的技能
    private String formatSkills(String jsonStr) {
        if (jsonStr == null || jsonStr.trim().isEmpty()) {
            return "";
        }

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode skillsArray = mapper.readTree(jsonStr);
            StringBuilder formatted = new StringBuilder();

            for (int i = 0; i < skillsArray.size(); i++) {
                String skill = skillsArray.get(i).asText();
                formatted.append("• ").append(skill);
                if (i < skillsArray.size() - 1) {
                    formatted.append("\n");
                }
            }

            return formatted.toString();
        } catch (Exception e) {
            System.err.println("解析技能JSON失败: " + e.getMessage());
            return jsonStr;
        }
    }

    // 生成简历PDF
    private void generateResumePDF(Document document, ResumeData data, String avatarPath) throws Exception {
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
                    avatar = new Image(ImageDataFactory.create(new URL(avatarPath)));
                } else {
                    String fullPath = getServletContext().getRealPath("/") + avatarPath;
                    avatar = new Image(ImageDataFactory.create(fullPath));
                }
                avatar.setWidth(80);
                avatar.setHeight(80);
                avatar.setBorder(new SolidBorder(lightGray, 2));
                avatarCell.add(avatar);
            } catch (Exception e) {
                System.out.println("Avatar loading failed: " + e.getMessage());
                avatarCell.add(new Paragraph("头像")
                        .setTextAlignment(TextAlignment.CENTER)
                        .setFont(normalFont)
                        .setFontSize(12)
                        .setBorder(new SolidBorder(lightGray, 2))
                        .setPadding(30));
            }
        } else {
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
            String formattedEducation = formatEducationExperience(data.getEducationExperience());
            document.add(new Paragraph(formattedEducation)
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15));
        }

        // 工作经历
        if (data.getWorkExperience() != null && !data.getWorkExperience().trim().isEmpty()) {
            addSection(document, "工作经历", headerFont, blueColor);
            String formattedWork = formatWorkExperience(data.getWorkExperience());
            document.add(new Paragraph(formattedWork)
                    .setFont(normalFont)
                    .setFontSize(11)
                    .setMarginBottom(15));
        }

        // 技能特长
        if (data.getSkills() != null && !data.getSkills().trim().isEmpty()) {
            addSection(document, "技能特长", headerFont, blueColor);
            String formattedSkills = formatSkills(data.getSkills());
            document.add(new Paragraph(formattedSkills)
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