package com.stylelab.auth;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stylelab.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {
    private final AdminSessionService sessions; private final ObjectMapper objectMapper;
    public AdminAuthInterceptor(AdminSessionService sessions, ObjectMapper objectMapper) { this.sessions = sessions; this.objectMapper = objectMapper; }
    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception { if (sessions.valid(request.getHeader("X-Admin-Token"))) return true; response.setStatus(401); response.setContentType("application/json;charset=UTF-8"); response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(401, "管理员登录已失效"))); return false; }
}
