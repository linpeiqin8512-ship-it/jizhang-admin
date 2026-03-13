package com.example.jizhangadmin.controller;

import com.example.jizhangadmin.common.Result;
import com.example.jizhangadmin.dto.AdminLoginRequest;
import com.example.jizhangadmin.dto.AdminLoginResponse;
import com.example.jizhangadmin.dto.UserListItem;
import com.example.jizhangadmin.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * GET /api/users
     * 返回所有用户：user_id、username、nickname、role 的文字描述
     */
    @GetMapping("/users")
    public Result<List<UserListItem>> listUsers() {
        return Result.ok(userService.listAllUsers());
    }

    /**
     * POST /api/admin/login
     * 管理员登录：校验 username、password，且 role 必须为 0（超级管理员）。
     * 查询不到或 role≠0 时返回「权限不足或账号错误」；成功返回用户基本信息（ID、昵称等）及 Token。
     */
    @PostMapping("/admin/login")
    public Result<AdminLoginResponse> login(@RequestBody AdminLoginRequest req) {
        if (req == null) {
            return Result.fail(400, "参数不能为空");
        }
        AdminLoginResponse resp = userService.adminLogin(req.getUsername(), req.getPassword());
        if (resp == null) {
            return Result.fail(401, "权限不足或账号错误");
        }
        return Result.ok(resp);
    }

    /**
     * PUT /api/users/{id}/role
     * 修改用户角色（0=管理员，1=家长，2=小孩）
     */
    @PutMapping("/users/{id}/role")
    public Result<Void> updateRole(@PathVariable("id") Integer id, @RequestBody Map<String, Integer> body) {
        Integer role = body != null ? body.get("role") : null;
        if (role == null || role < 0 || role > 2) {
            return Result.fail(400, "角色参数无效");
        }
        if (userService.updateRole(id, role)) {
            return Result.ok(null);
        }
        return Result.fail(500, "更新失败");
    }

    /**
     * POST /api/users/{id}/reset-password
     * 将该用户密码重置为 123456
     */
    @PostMapping("/users/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable("id") Integer id) {
        if (userService.resetPassword(id)) {
            return Result.ok(null);
        }
        return Result.fail(500, "重置失败");
    }
}

