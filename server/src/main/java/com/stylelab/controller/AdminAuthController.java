package com.stylelab.controller;
import com.stylelab.auth.AdminSessionService;
import com.stylelab.common.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/api/admin/auth")
public class AdminAuthController {
    private final AdminSessionService sessions;
    public AdminAuthController(AdminSessionService sessions) { this.sessions = sessions; }
    public record LoginRequest(@NotBlank String username,@NotBlank String password) {}
    @PostMapping("/login") public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) { String token=sessions.login(request.username(),request.password()); return token==null?ApiResponse.error(401,"账号或密码错误"):ApiResponse.ok(Map.of("token",token,"username",request.username())); }
    @PostMapping("/logout") public ApiResponse<?> logout(@RequestHeader(value="X-Admin-Token",required=false) String token) { sessions.logout(token); return ApiResponse.ok(null); }
}
