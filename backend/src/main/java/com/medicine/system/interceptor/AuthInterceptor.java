package com.medicine.system.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.medicine.system.common.Result;
import com.medicine.system.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证拦截器 - 验证请求中的JWT Token
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行OPTIONS预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // 从请求头获取Token
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 验证Token
        if (token == null || token.isEmpty()) {
            sendError(response, "未登录，请先登录");
            return false;
        }

        try {
            jwtUtils.verifyToken(token);
            // 将用户信息存入请求属性，供后续使用
            request.setAttribute("userId", jwtUtils.getUserId(token));
            request.setAttribute("username", jwtUtils.getUsername(token));
            request.setAttribute("roleKey", jwtUtils.getRoleKey(token));
            return true;
        } catch (Exception e) {
            sendError(response, "登录已过期，请重新登录");
            return false;
        }
    }

    /**
     * 发送错误响应
     */
    private void sendError(HttpServletResponse response, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(401);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(401, message)));
    }
}
