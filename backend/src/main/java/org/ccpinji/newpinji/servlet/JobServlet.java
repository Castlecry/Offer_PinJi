package org.ccpinji.newpinji.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ccpinji.newpinji.dto.*;
import org.ccpinji.newpinji.entity.Job;
import org.ccpinji.newpinji.service.JobService;
import org.ccpinji.newpinji.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

/**
 * 职位管理Servlet
 */
@WebServlet("/api/jobs/*")
public class JobServlet extends HttpServlet {
    private JobService jobService = new JobService();
    private ObjectMapper objectMapper = new ObjectMapper();
    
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
    
    /**
     * 处理OPTIONS预检请求
     */
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 设置CORS头部
        setCorsHeaders(response);
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null) {
                sendErrorResponse(out, 400, "无效的请求路径");
                return;
            }
            
            if (pathInfo.equals("/list")) {
                // 获取所有活跃职位列表
                List<Job> jobs = jobService.getAllActiveJobs();
                sendSuccessResponse(out, "操作成功", jobs);
                
            } else if (pathInfo.equals("/company")) {
                // 获取公司职位列表（需要验证token）
                String token = getTokenFromHeader(request);
                if (token == null) {
                    sendErrorResponse(out, 401, "未提供认证token");
                    return;
                }
                
                Integer companyId = JwtUtil.getCompanyIdFromToken(token);
                if (companyId == null) {
                    sendErrorResponse(out, 401, "无效的token");
                    return;
                }
                
                List<Job> jobs = jobService.getCompanyJobs(companyId);
                sendSuccessResponse(out, "操作成功", jobs);
                
            } else {
                // 获取职位详情
                try {
                    Integer jobId = Integer.parseInt(pathInfo.substring(1));
                    Job job = jobService.getJobById(jobId);
                    if (job != null) {
                        sendSuccessResponse(out, "操作成功", job);
                    } else {
                        sendErrorResponse(out, 404, "职位不存在");
                    }
                } catch (NumberFormatException e) {
                    sendErrorResponse(out, 400, "无效的职位ID");
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 设置CORS头部
        setCorsHeaders(response);
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null) {
                sendErrorResponse(out, 400, "无效的请求路径");
                return;
            }
            
            switch (pathInfo) {
                case "/create":
                    handleCreateJob(request, response, out);
                    break;
                case "/update":
                    handleUpdateJob(request, response, out);
                    break;
                default:
                    sendErrorResponse(out, 404, "接口不存在");
                    break;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }
    
    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // 设置CORS头部
        setCorsHeaders(response);
        
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo == null) {
                sendErrorResponse(out, 400, "无效的请求路径");
                return;
            }
            
            // 验证token
            String token = getTokenFromHeader(request);
            if (token == null) {
                sendErrorResponse(out, 401, "未提供认证token");
                return;
            }
            
            Integer companyId = JwtUtil.getCompanyIdFromToken(token);
            if (companyId == null) {
                sendErrorResponse(out, 401, "无效的token");
                return;
            }
            
            // 删除职位
            try {
                Integer jobId = Integer.parseInt(pathInfo.substring(1));
                boolean success = jobService.deleteJob(jobId, companyId);
                if (success) {
                    sendSuccessResponse(out, "操作成功", null);
                } else {
                    sendErrorResponse(out, 404, "职位不存在或无权限删除");
                }
            } catch (NumberFormatException e) {
                sendErrorResponse(out, 400, "无效的职位ID");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }
    
    /**
     * 处理创建职位请求
     */
    private void handleCreateJob(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws IOException {
        
        // 验证token
        String token = getTokenFromHeader(request);
        if (token == null) {
            sendErrorResponse(out, 401, "未提供认证token");
            return;
        }
        
        Integer companyId = JwtUtil.getCompanyIdFromToken(token);
        if (companyId == null) {
            sendErrorResponse(out, 401, "无效的token");
            return;
        }
        
        // 解析请求体
        JobCreateRequestWithToken requestWithToken = objectMapper.readValue(request.getReader(), JobCreateRequestWithToken.class);
        JobCreateRequest jobRequest = requestWithToken.toJobCreateRequest();
        
        // 创建职位
        Job job = jobService.createJob(jobRequest, companyId);
        if (job != null) {
            sendSuccessResponse(out, "操作成功", job);
        } else {
            sendErrorResponse(out, 500, "创建职位失败");
        }
    }
    
    /**
     * 处理更新职位请求
     */
    private void handleUpdateJob(HttpServletRequest request, HttpServletResponse response, PrintWriter out) 
            throws IOException {
        
        // 验证token
        String token = getTokenFromHeader(request);
        if (token == null) {
            sendErrorResponse(out, 401, "未提供认证token");
            return;
        }
        
        Integer companyId = JwtUtil.getCompanyIdFromToken(token);
        if (companyId == null) {
            sendErrorResponse(out, 401, "无效的token");
            return;
        }
        
        // 解析请求体
        JobUpdateRequestWithToken requestWithToken = objectMapper.readValue(request.getReader(), JobUpdateRequestWithToken.class);
        JobUpdateRequest jobRequest = requestWithToken.toJobUpdateRequest();
        
        // 更新职位
        Job job = jobService.updateJob(jobRequest, companyId);
        if (job != null) {
            sendSuccessResponse(out, "操作成功", job);
        } else {
            sendErrorResponse(out, 404, "职位不存在或无权限修改");
        }
    }
    
    /**
     * 从请求头获取token
     */
    private String getTokenFromHeader(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
    
    /**
     * 发送成功响应
     */
    private void sendSuccessResponse(PrintWriter out, String msg, Object data) {
        try {
            ApiResponse<Object> response = new ApiResponse<>(200, msg, data);
            out.print(objectMapper.writeValueAsString(response));
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"code\":200,\"msg\":\"" + msg + "\",\"data\":null}");
        }
    }
    
    /**
     * 发送错误响应
     */
    private void sendErrorResponse(PrintWriter out, int code, String msg) {
        try {
            ApiResponse<Object> response = new ApiResponse<>(code, msg, null);
            out.print(objectMapper.writeValueAsString(response));
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"code\":" + code + ",\"msg\":\"" + msg + "\",\"data\":null}");
        }
    }
} 