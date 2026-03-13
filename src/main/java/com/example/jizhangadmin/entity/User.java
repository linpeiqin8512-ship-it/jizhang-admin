package com.example.jizhangadmin.entity;

/**
 * Users 表映射（与 Android 端 User 对齐）。
 * 列名建议：user_id, username, password, nickname, role, parent_id, monthly_budget
 */
public class User {
    /** 主键：user_id */
    private Integer id;
    private String username;
    private String password;
    private String nickname;
    private Integer role;          // 0=管理员,1=父母,2=小孩
    private Integer parentId;
    private Double monthlyBudget;

    public User() {
    }

    public User(Integer id, String username, String password, String nickname, Integer role, Integer parentId, Double monthlyBudget) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nickname = nickname;
        this.role = role;
        this.parentId = parentId;
        this.monthlyBudget = monthlyBudget;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public Integer getRole() { return role; }
    public void setRole(Integer role) { this.role = role; }
    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }
    public Double getMonthlyBudget() { return monthlyBudget; }
    public void setMonthlyBudget(Double monthlyBudget) { this.monthlyBudget = monthlyBudget; }
}

