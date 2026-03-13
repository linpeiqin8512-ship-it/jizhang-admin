package com.example.jizhangadmin.mapper;

import com.example.jizhangadmin.dto.AdminUserItem;
import com.example.jizhangadmin.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    List<AdminUserItem> selectAdminUsersPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    long countUsers();

    List<User> selectAllUsersBasic();

    User selectAdminByUsernamePassword(@Param("username") String username, @Param("password") String password);

    int updateRole(@Param("userId") Integer userId, @Param("role") Integer role);

    int updatePassword(@Param("userId") Integer userId, @Param("password") String password);
}

