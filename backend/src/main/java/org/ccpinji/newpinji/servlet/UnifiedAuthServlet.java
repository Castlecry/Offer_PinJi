package org.ccpinji.newpinji.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.ccpinji.newpinji.dto.*;
import org.ccpinji.newpinji.service.UserService;
import org.ccpinji.newpinji.service.CompanyService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 统一认证Servlet - 处理用户和公司的登录注册
 */
@WebServlet("/api/auth/*")
public class UnifiedAuthServlet extends HttpServlet {
    private UserService userService = new UserService();
    private CompanyService companyService = new CompanyService();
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
                case "/login":
                    handleLogin(request, response, out);
                    break;
                case "/signup":
                    handleSignup(request, response, out);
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

    /**
     * 处理GET请求（如果需要）
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setContentType("application/json;charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        sendErrorResponse(out, 405, "不支持GET请求");
    }

    /**
     * 处理登录请求
     */
    private void handleLogin(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws IOException {

        LoginRequest loginRequest = objectMapper.readValue(request.getReader(), LoginRequest.class);

        // 参数验证
        if (loginRequest.getUsername() == null || loginRequest.getPassword() == null ||
                loginRequest.getRole() == null || loginRequest.getCaptchaKey() == null ||
                loginRequest.getCaptchaCode() == null) {
            sendErrorResponse(out, 400, "参数不完整");
            return;
        }

        String result;
        if ("user".equals(loginRequest.getRole())) {
            // 用户登录
            result = userService.login(loginRequest.getUsername(), loginRequest.getPassword(),loginRequest.getRole(),
                    loginRequest.getCaptchaKey(), loginRequest.getCaptchaCode());

            if (result.startsWith("eyJ")) { // JWT token
                LoginResponse loginResponse = new LoginResponse();
                loginResponse.setToken(result);

                LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
                userInfo.setUserId(loginRequest.getUsername()); // 这里可以从JWT中解析出真实ID
                userInfo.setUsername(loginRequest.getUsername());
                userInfo.setRole("user");
                loginResponse.setUserInfo(userInfo);

                sendSuccessResponse(out, "登录成功", loginResponse);
            } else {
                sendErrorResponse(out, 400, result);
            }
        }else if ("admin".equals(loginRequest.getRole())) {
                // 用户登录
                result = userService.login(loginRequest.getUsername(), loginRequest.getPassword(), loginRequest.getRole(),
                        loginRequest.getCaptchaKey(), loginRequest.getCaptchaCode());

                if (result.startsWith("eyJ")) { // JWT token
                    LoginResponse loginResponse = new LoginResponse();
                    loginResponse.setToken(result);

                    LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
                    userInfo.setUserId(loginRequest.getUsername()); // 这里可以从JWT中解析出真实ID
                    userInfo.setUsername(loginRequest.getUsername());
                    userInfo.setRole("admin");
                    loginResponse.setUserInfo(userInfo);

                    sendSuccessResponse(out, "登录成功", loginResponse);
                } else {
                    sendErrorResponse(out, 400, result);
                }
        } else if ("company".equals(loginRequest.getRole())) {
            // 公司登录
            result = companyService.login(loginRequest.getUsername(), loginRequest.getPassword(),
                    loginRequest.getCaptchaKey(), loginRequest.getCaptchaCode());

            if (result.startsWith("eyJ")) { // JWT token
                CompanyLoginResponse loginResponse = new CompanyLoginResponse();
                loginResponse.setToken(result);

                CompanyLoginResponse.CompanyInfo companyInfo = new CompanyLoginResponse.CompanyInfo();
                companyInfo.setCompanyId(loginRequest.getUsername()); // 这里可以从JWT中解析出真实ID
                companyInfo.setCompanyName(loginRequest.getUsername());
                companyInfo.setRole("company");
                loginResponse.setCompanyInfo(companyInfo);

                sendSuccessResponse(out, "登录成功", loginResponse);
            } else {
                sendErrorResponse(out, 400, result);
            }

        } else {
            sendErrorResponse(out, 400, "无效的角色类型");
        }
    }

    /**
     * 处理注册请求
     */
    private void handleSignup(HttpServletRequest request, HttpServletResponse response, PrintWriter out)
            throws IOException {

        SignupRequest signupRequest = objectMapper.readValue(request.getReader(), SignupRequest.class);

        // 参数验证
        if (signupRequest.getUsername() == null || signupRequest.getPassword() == null ||
                signupRequest.getRePassword() == null || signupRequest.getRole() == null ||
                signupRequest.getCaptchaKey() == null || signupRequest.getCaptchaCode() == null) {
            sendErrorResponse(out, 400, "参数不完整");
            return;
        }

        String result;
        if ("user".equals(signupRequest.getRole())) {
            // 用户注册
            result = userService.register(signupRequest.getUsername(), signupRequest.getPassword(), signupRequest.getRePassword(),
                    signupRequest.getRole(), signupRequest.getCaptchaKey(),
                    signupRequest.getCaptchaCode());

            if ("注册成功".equals(result)) {
                // 注册成功后返回用户信息，方便前端自动登录
                LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
                userInfo.setUserId(signupRequest.getUsername());
                userInfo.setUsername(signupRequest.getUsername());
                userInfo.setRole("user");
                sendSuccessResponse(out, result, userInfo);
            } else {
                sendErrorResponse(out, 400, result);
            }
        }else if ("admin".equals(signupRequest.getRole())) {
            // 用户注册
            result = userService.register(signupRequest.getUsername(), signupRequest.getPassword(), signupRequest.getRePassword(),
                    signupRequest.getRole(), signupRequest.getCaptchaKey(),
                    signupRequest.getCaptchaCode());

            if ("注册成功".equals(result)) {
                // 注册成功后返回用户信息，方便前端自动登录
                LoginResponse.UserInfo userInfo = new LoginResponse.UserInfo();
                userInfo.setUserId(signupRequest.getUsername());
                userInfo.setUsername(signupRequest.getUsername());
                userInfo.setRole("admin");
                sendSuccessResponse(out, result, userInfo);
            } else {
                sendErrorResponse(out, 400, result);
            }
        } else if ("company".equals(signupRequest.getRole())) {
            // 公司注册
            result = companyService.register(signupRequest.getUsername(), signupRequest.getPassword(),
                    signupRequest.getRePassword(), signupRequest.getCaptchaKey(),
                    signupRequest.getCaptchaCode());

            if ("注册成功".equals(result)) {
                // 注册成功后返回公司信息，方便前端自动登录
                CompanyLoginResponse.CompanyInfo companyInfo = new CompanyLoginResponse.CompanyInfo();
                companyInfo.setCompanyId(signupRequest.getUsername());
                companyInfo.setCompanyName(signupRequest.getUsername());
                companyInfo.setRole("company");
                sendSuccessResponse(out, result, companyInfo);
            } else {
                sendErrorResponse(out, 400, result);
            }

        } else {
            sendErrorResponse(out, 400, "无效的角色类型");
        }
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