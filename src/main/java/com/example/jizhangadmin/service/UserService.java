package com.example.jizhangadmin.service;

import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.AdminUserItem;
import com.example.jizhangadmin.dto.UserListItem;
import com.example.jizhangadmin.dto.AdminLoginResponse;

import java.util.List;

public interface UserService {
    PageResult<AdminUserItem> pageUsers(int page, int size);

    List<UserListItem> listAllUsers();

    AdminLoginResponse adminLogin(String username, String password);

    boolean updateRole(Integer userId, Integer role);

    boolean resetPassword(Integer userId);
}

