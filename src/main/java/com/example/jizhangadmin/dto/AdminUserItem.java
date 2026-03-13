package com.example.jizhangadmin.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserItem {
    private Integer id;
    private String nickname;
    private Integer role;
    private Integer parentId;
}

