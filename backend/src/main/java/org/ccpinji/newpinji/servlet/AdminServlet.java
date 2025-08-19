package org.ccpinji.newpinji.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ccpinji.newpinji.entity.User;
import org.ccpinji.newpinji.entity.Company;
import org.ccpinji.newpinji.service.UserService;
import org.ccpinji.newpinji.service.CompanyService;
import org.ccpinji.newpinji.util.JwtUtil;
import org.ccpinji.newpinji.dto.ApiResponse;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/admin/*")
public class AdminServlet extends HttpServlet {
    private UserService userService = new UserService();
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
        if (!isAdmin(token)) {
            sendErrorResponse(out, 401, "无权限");
            return;
        }
        String pathInfo = request.getPathInfo();
        try {
            if ("/users".equals(pathInfo)) {
                List<User> users = userService.getAllUsers();
                sendSuccessResponse(out, "查询成功", users);
            } else if ("/companies".equals(pathInfo)) {
                List<Company> companies = companyService.getAllCompanies();
                sendSuccessResponse(out, "查询成功", companies);
            } else {
                sendErrorResponse(out, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        String token = getToken(request);
        if (!isAdmin(token)) {
            sendErrorResponse(out, 401, "无权限");
            return;
        }
        String pathInfo = request.getPathInfo();
        try {
            if (pathInfo != null && pathInfo.startsWith("/user/")) {
                Integer userId = Integer.parseInt(pathInfo.substring("/user/".length()));
                boolean success = userService.deleteUserById(userId);
                if (success) {
                    sendSuccessResponse(out, "删除用户成功", null);
                } else {
                    sendErrorResponse(out, 404, "用户不存在或删除失败");
                }
            } else if (pathInfo != null && pathInfo.startsWith("/company/")) {
                Integer companyId = Integer.parseInt(pathInfo.substring("/company/".length()));
                boolean success = companyService.deleteCompanyById(companyId);
                if (success) {
                    sendSuccessResponse(out, "删除公司成功", null);
                } else {
                    sendErrorResponse(out, 404, "公司不存在或删除失败");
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
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    private boolean isAdmin(String token) {
        return token != null && JwtUtil.isValidToken(token) && "admin".equals(JwtUtil.getRoleFromToken(token));
    }

    private void sendSuccessResponse(PrintWriter out, String message, Object data) throws IOException {
        objectMapper.writeValue(out, ApiResponse.success(message, data));
    }

    private void sendErrorResponse(PrintWriter out, int code, String message) throws IOException {
        objectMapper.writeValue(out, ApiResponse.error(code, message));
    }
} 