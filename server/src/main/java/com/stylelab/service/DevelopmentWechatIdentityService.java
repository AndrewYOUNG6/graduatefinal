package com.stylelab.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class DevelopmentWechatIdentityService {
    @Value("${stylelab.auth.provider:development}") private String provider;

    public String exchangeCode(String code) {
        if (!"development".equals(provider)) throw new IllegalStateException("真实微信 code2Session 尚未配置");
        if (code == null || code.isBlank()) throw new IllegalArgumentException("微信登录凭证不能为空");
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(code.trim().getBytes(StandardCharsets.UTF_8));
            return "dev_" + java.util.HexFormat.of().formatHex(digest).substring(0, 32);
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
}
