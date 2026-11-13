package com.stylelab.model;

import java.time.LocalDateTime;
public record UserRecord(String id, String openid, String nickname, String avatarUrl, String status, LocalDateTime createdAt) {}
