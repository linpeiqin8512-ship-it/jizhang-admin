package com.example.jizhangadmin.dto;

public class AdminLoginResponse {
    private Integer adminId;
    private String nickname;
    private String token;

    public AdminLoginResponse() {
    }

    public AdminLoginResponse(Integer adminId, String nickname, String token) {
        this.adminId = adminId;
        this.nickname = nickname;
        this.token = token;
    }

    public Integer getAdminId() { return adminId; }
    public void setAdminId(Integer adminId) { this.adminId = adminId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
}

