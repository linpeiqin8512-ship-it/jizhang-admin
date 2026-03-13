package com.example.jizhangadmin.service.impl;

import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.AdminUserItem;
import com.example.jizhangadmin.dto.AdminLoginResponse;
import com.example.jizhangadmin.dto.UserListItem;
import com.example.jizhangadmin.entity.User;
import com.example.jizhangadmin.mapper.UserMapper;
import com.example.jizhangadmin.security.AdminTokenStore;
import com.example.jizhangadmin.service.UserService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final AdminTokenStore adminTokenStore;

    public UserServiceImpl(UserMapper userMapper, AdminTokenStore adminTokenStore) {
        this.userMapper = userMapper;
        this.adminTokenStore = adminTokenStore;
    }

    @Override
    public PageResult<AdminUserItem> pageUsers(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int offset = (safePage - 1) * safeSize;

        long total = userMapper.countUsers();
        List<AdminUserItem> list = userMapper.selectAdminUsersPage(offset, safeSize);
        return new PageResult<>(total, safePage, safeSize, list);
    }

    @Override
    public List<UserListItem> listAllUsers() {
        List<User> list = userMapper.selectAllUsersBasic();
        List<UserListItem> out = new ArrayList<>(list == null ? 0 : list.size());
        if (list == null) return out;
        for (User u : list) {
            out.add(new UserListItem(
                    u.getId(),
                    u.getUsername(),
                    u.getNickname(),
                    roleText(u.getRole()),
                    u.getRole()
            ));
        }
        return out;
    }

    @Override
    public AdminLoginResponse adminLogin(String username, String password) {
        String u = username == null ? "" : username.trim();
        String p = password == null ? "" : password;
        if (u.isEmpty() || p.isEmpty()) return null;

        User admin = userMapper.selectAdminByUsernamePassword(u, p);
        if (admin == null || admin.getId() == null) return null;

        String token = adminTokenStore.issueToken(admin.getId());
        return new AdminLoginResponse(admin.getId(), admin.getNickname(), token);
    }

    @Override
    public boolean updateRole(Integer userId, Integer role) {
        if (userId == null || role == null || role < 0 || role > 2) return false;
        return userMapper.updateRole(userId, role) > 0;
    }

    @Override
    public boolean resetPassword(Integer userId) {
        if (userId == null) return false;
        return userMapper.updatePassword(userId, "123456") > 0;
    }

    private static String roleText(Integer role) {
        if (role == null) return "未知";
        switch (role) {
            case 0:
                return "管理员";
            case 1:
                return "家长";
            case 2:
                return "小孩";
            default:
                return "未知";
        }
    }
}

