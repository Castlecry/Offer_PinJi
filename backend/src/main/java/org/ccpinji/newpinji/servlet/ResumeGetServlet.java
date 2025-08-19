//package org.ccpinji.newpinji.servlet;
//
//import jakarta.servlet.ServletException;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import java.io.*;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//@WebServlet("/api/getresume")
//public class ResumeGetServlet extends HttpServlet {
//
//    private void setCorsHeaders(HttpServletResponse response) {
//        response.setHeader("Access-Control-Allow-Origin", "*");
//        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
//        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
//        response.setHeader("Access-Control-Allow-Credentials", "true");
//        response.setHeader("Access-Control-Max-Age", "3600");
//    }
//
//    // 获取PDF文件存储的基础路径 - 与PdfAccessServlet保持一致
//    private String getResumeBasePath() {
//        try {
//            // 方法1：通过ServletContext获取WEB-INF/classes路径
//            String webInfPath = getServletContext().getRealPath("/WEB-INF/classes/resume/");
//            if (webInfPath != null) {
//                return webInfPath;
//            }
//
//            // 方法2：通过ClassLoader获取classes路径（备用方案）
//            String classPath = this.getClass().getProtectionDomain().getCodeSource().getLocation().getPath();
//            classPath = java.net.URLDecoder.decode(classPath, "UTF-8");
//
//            // 如果classPath指向classes目录
//            if (classPath.endsWith("/classes/")) {
//                return classPath + "resume/";
//            }
//
//            // 方法3：查找项目根目录
//            File classFile = new File(classPath);
//            File projectRoot = classFile;
//
//            while (projectRoot != null && !new File(projectRoot, "target").exists()) {
//                projectRoot = projectRoot.getParentFile();
//            }
//
//            if (projectRoot != null) {
//                return projectRoot.getAbsolutePath() + "/target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
//            }
//
//            // 最后的备用方案
//            return "target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
//
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
//        }
//    }
//
//    @Override
//    protected void doPost(HttpServletRequest request, HttpServletResponse response)
//            throws ServletException, IOException {
//        setCorsHeaders(response);
//        // 设置响应编码
//        response.setCharacterEncoding("UTF-8");
//
//        try {
//            // 读取请求体中的JSON数据
//            StringBuilder jsonString = new StringBuilder();
//            String line;
//            try (BufferedReader reader = request.getReader()) {
//                while ((line = reader.readLine()) != null) {
//                    jsonString.append(line);
//                }
//            }
//
//            // 解析JSON获取userId
//            ObjectMapper mapper = new ObjectMapper();
//            JsonNode jsonNode = mapper.readTree(jsonString.toString());
//
//            if (!jsonNode.has("userId")) {
//                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
//                response.setContentType("application/json");
//                response.getWriter().write("{\"error\":\"Missing userId parameter\"}");
//                return;
//            }
//
//            String userId = jsonNode.get("userId").asText();
//
//            // 构建PDF文件路径 - 修改文件命名格式为 userId.pdf
//            String fileName = userId + ".pdf";
//            String basePath = getResumeBasePath();
//            Path filePath = Paths.get(basePath + fileName);
//
//            // 检查文件是否存在
//            if (!Files.exists(filePath)) {
//                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
//                response.setContentType("application/json");
//                response.getWriter().write("{\"error\":\"Resume not found for userId: " + userId + "\"}");
//                return;
//            }
//
//            // 构建PDF访问URL
//            String baseUrl = request.getScheme() + "://" +
//                    request.getServerName() +
//                    (request.getServerPort() != 80 && request.getServerPort() != 443 ?
//                            ":" + request.getServerPort() : "") +
//                    request.getContextPath();
//
//            String pdfUrl = baseUrl + "/resume/" + fileName;
//
//            // 返回JSON响应，包含PDF的URL
//            response.setStatus(HttpServletResponse.SC_OK);
//            response.setContentType("application/json");
//            response.getWriter().write("{\"success\":true,\"pdfUrl\":\"" + pdfUrl + "\",\"fileName\":\"" + fileName + "\"}");
//
//        } catch (Exception e) {
//            // 处理异常
//            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//            response.setContentType("application/json");
//            response.getWriter().write("{\"error\":\"Internal server error: " + e.getMessage() + "\"}");
//            e.printStackTrace();
//        }
//    }
//}

package org.ccpinji.newpinji.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebServlet("/api/getresume")
public class ResumeGetServlet extends HttpServlet {

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
    }

    // 获取项目根目录，然后构建PDF文件存储的基础路径
    private String getResumeBasePath() {
        // 获取当前类的ClassLoader
        String classPath = this.getClass().getProtectionDomain().getCodeSource().getLocation().getPath();
        try {
            // 解码路径中的特殊字符
            classPath = java.net.URLDecoder.decode(classPath, "UTF-8");

            // 找到项目根目录（通常是包含src和target的目录）
            File classFile = new File(classPath);
            File projectRoot = classFile;

            // 向上查找直到找到包含target目录的父目录
            while (projectRoot != null && !new File(projectRoot, "target").exists()) {
                projectRoot = projectRoot.getParentFile();
            }

            if (projectRoot != null) {
                return projectRoot.getAbsolutePath() + "/target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
            } else {
                // 如果找不到，使用相对路径作为后备方案
                return "target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
            }
        } catch (Exception e) {
            // 异常情况下使用相对路径
            return "target/newPinJi-1.0-SNAPSHOT/WEB-INF/classes/resume/";
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        // 设置响应编码
        response.setCharacterEncoding("UTF-8");

        try {
            // 读取请求体中的JSON数据
            StringBuilder jsonString = new StringBuilder();
            String line;
            try (BufferedReader reader = request.getReader()) {
                while ((line = reader.readLine()) != null) {
                    jsonString.append(line);
                }
            }

            // 解析JSON获取userId
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonString.toString());

            if (!jsonNode.has("userId")) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Missing userId parameter\"}");
                return;
            }

            String userId = jsonNode.get("userId").asText();

            // 构建PDF文件路径 - 修改文件命名格式为 userId.pdf
            String fileName = userId + ".pdf";
            String basePath = getResumeBasePath();
            Path filePath = Paths.get(basePath + fileName);

            // 检查文件是否存在
            if (!Files.exists(filePath)) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Resume not found for userId: " + userId + "\"}");
                return;
            }

            // 设置响应头
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            response.setContentLengthLong(Files.size(filePath));

            // 读取并发送PDF文件
            try (InputStream inputStream = Files.newInputStream(filePath);
                 OutputStream outputStream = response.getOutputStream()) {

                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
            }

        } catch (Exception e) {
            // 处理异常
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Internal server error: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }
}