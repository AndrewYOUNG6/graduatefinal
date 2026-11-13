package com.stylelab.config;
import com.stylelab.auth.AdminAuthInterceptor;
import com.stylelab.auth.UserAuthInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;
@Configuration
public class WebConfig implements WebMvcConfigurer {
    private final AdminAuthInterceptor interceptor;
    private final UserAuthInterceptor userInterceptor;
    public WebConfig(AdminAuthInterceptor interceptor, UserAuthInterceptor userInterceptor) { this.interceptor = interceptor; this.userInterceptor = userInterceptor; }
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(interceptor).addPathPatterns("/api/admin/**").excludePathPatterns("/api/admin/auth/login");
        registry.addInterceptor(userInterceptor).addPathPatterns("/api/v1/**")
            .excludePathPatterns("/api/v1/auth/wechat-login", "/api/v1/templates", "/api/v1/templates/**");
    }
    @Override public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
            .allowedHeaders("*");
    }
}
