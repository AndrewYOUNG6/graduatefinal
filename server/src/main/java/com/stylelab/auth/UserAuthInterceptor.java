package com.stylelab.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.stylelab.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class UserAuthInterceptor implements HandlerInterceptor {
    private final UserSessionService sessions;
    private final ObjectMapper objectMapper;
    public UserAuthInterceptor(UserSessionService sessions, ObjectMapper objectMapper) { this.sessions = sessions; this.objectMapper = objectMapper; }

    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authorization = request.getHeader("Authorization");
        String token = authorization != null && authorization.startsWith("Bearer ") ? authorization.substring(7) : request.getParameter("access_token");
        String userId = sessions.resolve(token);
        if (userId != null) { UserContext.set(userId); return true; }
        response.setStatus(401);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(401, "请先登录")));
        return false;
    }

    @Override public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) { UserContext.clear(); }
}
