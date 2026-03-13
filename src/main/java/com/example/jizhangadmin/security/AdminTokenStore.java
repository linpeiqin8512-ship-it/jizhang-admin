package com.example.jizhangadmin.security;

import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 毕设演示用：最简 Token 存储（内存）。
 * 注意：服务重启 Token 会失效；不适合生产环境。
 */
@Component
public class AdminTokenStore {
    private final ConcurrentHashMap<String, Integer> tokenToAdminId = new ConcurrentHashMap<>();

    public String issueToken(Integer adminId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        tokenToAdminId.put(token, adminId);
        return token;
    }

    public Integer getAdminId(String token) {
        if (token == null || token.isEmpty()) return null;
        return tokenToAdminId.get(token);
    }
}

