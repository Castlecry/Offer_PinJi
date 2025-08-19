package org.ccpinji.newpinji.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ccpinji.newpinji.dto.*;
import org.ccpinji.newpinji.entity.JobApplication;
import org.ccpinji.newpinji.service.JobApplicationService;
import org.ccpinji.newpinji.util.JwtUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;
import java.util.List;

@WebServlet("/api/job_applications/*")
public class JobApplicationServlet extends HttpServlet {
    private JobApplicationService service = new JobApplicationService();
    private ObjectMapper objectMapper = new ObjectMapper();

    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS, DELETE, PUT, PATCH");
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
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        try {
            // 用户新增申请
            if (pathInfo == null || "/".equals(pathInfo)) {
                String token = getToken(request);
                Integer userId = JwtUtil.getUserIdFromToken(token);
                String role = JwtUtil.getRoleFromToken(token);
                if (userId == null || (!"user".equals(role) && !"admin".equals(role))) {
                    sendErrorResponse(out, 401, "无权限");
                    return;
                }
                JobApplicationCreateRequest req = objectMapper.readValue(request.getReader(), JobApplicationCreateRequest.class);
                JobApplication app = new JobApplication();
                app.setJobId(req.getJobId());
                app.setUserId(userId);
                app.setStatus("pending");
                app.setReviewNotes(null);
                app.setReviewedAt(null);
                int id = service.create(app);
                sendSuccessResponse(out, "申请成功", id);
            } else {
                sendErrorResponse(out, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        try {
            String token = getToken(request);
            String role = JwtUtil.getRoleFromToken(token);
            Integer userId = JwtUtil.getUserIdFromToken(token);
            if (pathInfo == null) {
                sendErrorResponse(out, 404, "接口不存在");
                return;
            }
            if ("/user".equals(pathInfo)) {
                // 用户查看自己所有申请
                if (userId == null || (!"user".equals(role) && !"admin".equals(role))) {
                    sendErrorResponse(out, 401, "无权限");
                    return;
                }
                List<JobApplication> list = service.findByUserIdWithJobAndCompany(userId);
                sendSuccessResponse(out, "查询成功", list);
            } else if (pathInfo.startsWith("/job/")) {
                // 企业查看某职位所有申请
                if (!"company".equals(role) && !"admin".equals(role)) {
                    sendErrorResponse(out, 401, "无权限");
                    return;
                }
                String[] arr = pathInfo.split("/");
                if (arr.length < 3) {
                    sendErrorResponse(out, 400, "参数错误");
                    return;
                }
                int jobId = Integer.parseInt(arr[2]);
                List<JobApplication> list = service.findByJobIdWithJobAndCompany(jobId);
                sendSuccessResponse(out, "查询成功", list);
            } else if ("/all".equals(pathInfo)) {
                // 管理员查看所有申请
                if (!"admin".equals(role)) {
                    sendErrorResponse(out, 401, "无权限");
                    return;
                }
                List<JobApplication> list = service.findAllWithJobAndCompany();
                sendSuccessResponse(out, "查询成功", list);
            } else {
                sendErrorResponse(out, 404, "接口不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        try {
            String token = getToken(request);
            String role = JwtUtil.getRoleFromToken(token);
            Integer userId = JwtUtil.getUserIdFromToken(token);
            if (pathInfo == null || pathInfo.length() <= 1) {
                sendErrorResponse(out, 400, "参数错误");
                return;
            }
            int id = Integer.parseInt(pathInfo.substring(1));
            JobApplication app = service.findById(id);
            if (app == null) {
                sendErrorResponse(out, 404, "申请不存在");
                return;
            }
            // 只有本人、管理员可以删除
            if (!"admin".equals(role) && !userId.equals(app.getUserId())) {
                sendErrorResponse(out, 401, "无权限");
                return;
            }
            service.delete(id);
            sendSuccessResponse(out, "删除成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        try {
            String token = getToken(request);
            String role = JwtUtil.getRoleFromToken(token);
            Integer userId = JwtUtil.getUserIdFromToken(token);
            if (pathInfo == null || pathInfo.length() <= 1) {
                sendErrorResponse(out, 400, "参数错误");
                return;
            }
            int id = Integer.parseInt(pathInfo.substring(1));
            JobApplication app = service.findById(id);
            if (app == null) {
                sendErrorResponse(out, 404, "申请不存在");
                return;
            }
            // 只有本人可以修改
            if (!userId.equals(app.getUserId())) {
                sendErrorResponse(out, 401, "无权限");
                return;
            }
            JobApplicationUpdateRequest req = objectMapper.readValue(request.getReader(), JobApplicationUpdateRequest.class);
            if (req.getStatus() != null) app.setStatus(req.getStatus());
            if (req.getReviewNotes() != null) app.setReviewNotes(req.getReviewNotes());
            service.update(app);
            sendSuccessResponse(out, "修改成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            sendErrorResponse(out, 500, "服务器内部错误");
        }
    }

    @Override
    protected void doPatch(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        String pathInfo = request.getPathInfo();
        try {
            String token = getToken(request);
            String role = JwtUtil.getRoleFromToken(token);
            if (pathInfo == null || !pathInfo.endsWith("/status")) {
                sendErrorResponse(out, 400, "参数错误");
                return;
            }
            String[] arr = pathInfo.split("/");
            if (arr.length < 3) {
                sendErrorResponse(out, 400, "参数错误");
                return;
            }
            int id = Integer.parseInt(arr[1]);
            JobApplication app = service.findById(id);
            if (app == null) {
                sendErrorResponse(out, 404, "申请不存在");
                return;
            }
            // 只有企业或管理员可以审核
            if (!"company".equals(role) && !"admin".equals(role)) {
                sendErrorResponse(out, 401, "无权限");
                return;
            }
            JobApplicationStatusUpdateRequest req = objectMapper.readValue(request.getReader(), JobApplicationStatusUpdateRequest.class);
            if (!"accepted".equals(req.getStatus()) && !"rejected".equals(req.getStatus()) && !"reviewing".equals(req.getStatus())) {
                sendErrorResponse(out, 400, "状态不合法");
                return;
            }
            app.setStatus(req.getStatus());
            app.setReviewNotes(req.getReviewNotes());
            app.setReviewedAt(new Timestamp(System.currentTimeMillis()));
            service.update(app);
            sendSuccessResponse(out, "审核成功", null);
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

    private void sendSuccessResponse(PrintWriter out, String msg, Object data) {
        try {
            ApiResponse<Object> response = new ApiResponse<>(200, msg, data);
            out.print(objectMapper.writeValueAsString(response));
        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"code\":200,\"msg\":\"" + msg + "\",\"data\":null}");
        }
    }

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