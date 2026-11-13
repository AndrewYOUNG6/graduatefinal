package com.stylelab.controller;

import com.stylelab.auth.UserContext;
import com.stylelab.auth.UserSessionService;
import com.stylelab.common.ApiResponse;
import com.stylelab.mapper.UserMapper;
import com.stylelab.model.UserRecord;
import com.stylelab.service.DevelopmentWechatIdentityService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController @RequestMapping("/api/v1")
public class UserAuthController {
    private final DevelopmentWechatIdentityService identities;
    private final UserSessionService sessions;
    private final UserMapper users;
    public UserAuthController(DevelopmentWechatIdentityService identities, UserSessionService sessions, UserMapper users) { this.identities=identities; this.sessions=sessions; this.users=users; }

    public record LoginRequest(@NotBlank String code, String nickname, String avatarUrl) {}

    @PostMapping("/auth/wechat-login")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
        String openid = identities.exchangeCode(request.code());
        UserRecord user = users.findByOpenid(openid);
        boolean isNew = user == null;
        if (isNew) {
            String id = "user-" + UUID.randomUUID();
            users.insert(id, openid, normalizeNickname(request.nickname()), normalize(request.avatarUrl()));
            user = users.findById(id);
        }
        String token = sessions.issue(user.id());
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("accessToken", token); data.put("expiresIn", sessions.expiresInSeconds()); data.put("isNewUser", isNew); data.put("user", publicUser(user));
        return ApiResponse.ok(data);
    }

    @GetMapping("/users/me") public ApiResponse<?> me() { return ApiResponse.ok(publicUser(users.findById(UserContext.requireUserId()))); }

    private Map<String,Object> publicUser(UserRecord user) {
        if (user == null) return Map.of();
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", user.id()); result.put("nickname", user.nickname()); result.put("avatarUrl", user.avatarUrl());
        return result;
    }
    private String normalizeNickname(String value) { String v=normalize(value); return v.isBlank()?"StyleLab 用户":v.substring(0,Math.min(v.length(),80)); }
    private String normalize(String value) { return value==null?"":value.trim(); }
}
