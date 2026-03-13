package com.example.jizhangadmin.dto;

public class UserListItem {
    private Integer userId;
    private String username;
    private String nickname;
    private String roleText;
    private Integer role;

    public UserListItem() {
    }

    public UserListItem(Integer userId, String username, String nickname, String roleText) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.roleText = roleText;
    }

    public UserListItem(Integer userId, String username, String nickname, String roleText, Integer role) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
        this.roleText = roleText;
        this.role = role;
    }

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRoleText() { return roleText; }
    public void setRoleText(String roleText) { this.roleText = roleText; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
}

