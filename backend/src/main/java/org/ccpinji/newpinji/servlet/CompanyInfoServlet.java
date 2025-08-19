package org.ccpinji.newpinji.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ccpinji.newpinji.dto.ApiResponse;
import org.ccpinji.newpinji.entity.Company;
import org.ccpinji.newpinji.entity.CompanyInfo;
import org.ccpinji.newpinji.service.CompanyService;
import org.ccpinji.newpinji.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/api/company/*")
public class CompanyInfoServlet extends HttpServlet {
    private CompanyService companyService = new CompanyService();
    private ObjectMapper objectMapper = new ObjectMapper();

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

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String token = getToken(request);
        Integer companyId = JwtUtil.getCompanyIdFromToken(token);
        if (companyId == null) {
            sendErrorResponse(out, 401, "无效的token");
            return;
        }
        String pathInfo = request.getPathInfo();
        try {
            if ("/info".equals(pathInfo)) {
                CompanyInfo info = companyService.getCompanyInfo(companyId);
                Company company = companyService.getCompanyById(companyId);
                java.util.Map<String, Object> result = new java.util.HashMap<>();
                result.put("company", company);
                result.put("companyInfo", info);
                sendSuccessResponse(out, "查询成功", result);
            } else {
                sendErrorResponse(out, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String token = getToken(request);
        Integer companyId = JwtUtil.getCompanyIdFromToken(token);
        if (companyId == null) {
            sendErrorResponse(out, 401, "无效的token");
            return;
        }
        String pathInfo = request.getPathInfo();
        try {
            if ("/info".equals(pathInfo)) {
                CompanyInfo info = objectMapper.readValue(request.getReader(), CompanyInfo.class);
                info.setCompanyId(companyId); // 确保只能修改自己的
                boolean success = companyService.updateCompanyInfo(info);
                if (success) {
                    sendSuccessResponse(out, "更新成功", null);
                } else {
                    sendErrorResponse(out, 500, "更新失败");
                }
            } else {
                sendErrorResponse(out, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    private String getToken(HttpServletRequest request) {
        String auth = request.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }

    private void sendSuccessResponse(PrintWriter out, String msg, Object data) throws IOException {
        ApiResponse<Object> response = new ApiResponse<>(200, msg, data);
        out.write(objectMapper.writeValueAsString(response));
    }

    private void sendErrorResponse(PrintWriter out, int code, String msg) throws IOException {
        ApiResponse<Object> response = new ApiResponse<>(code, msg, null);
        out.write(objectMapper.writeValueAsString(response));
    }
} 