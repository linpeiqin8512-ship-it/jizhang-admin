package com.example.jizhangadmin.controller;

import com.example.jizhangadmin.common.Result;
import com.example.jizhangadmin.dto.AdminUserItem;
import com.example.jizhangadmin.dto.DailyExpenseItem;
import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.RecordStats;
import com.example.jizhangadmin.entity.Record;
import com.example.jizhangadmin.service.RecordService;
import com.example.jizhangadmin.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final RecordService recordService;

    public AdminController(UserService userService, RecordService recordService) {
        this.userService = userService;
        this.recordService = recordService;
    }

    /**
     * GET /admin/users?page=1&size=20
     * 分页获取全站用户（昵称、角色、关联家长ID等字段由 Users 表决定）
     */
    @GetMapping("/users")
    public Result<PageResult<AdminUserItem>> users(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return Result.ok(userService.pageUsers(page, size));
    }

    /**
     * GET /admin/records/stats
     * 统计全站总流水：总支出、总收入、今日单量
     */
    @GetMapping("/records/stats")
    public Result<RecordStats> recordStats() {
        return Result.ok(recordService.globalStats());
    }

    /**
     * GET /admin/records/list?page=1&size=20&userId=1&category=餐饮&sortBy=amount&sortOrder=desc
     * 全站账单分页查询，支持按用户/分类过滤，支持金额大小排序（sortBy=amount）或按时间排序（sortBy=date）
     */
    @GetMapping("/records/list")
    public Result<PageResult<Record>> recordList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder
    ) {
        return Result.ok(recordService.adminList(userId, category, sortBy, sortOrder, page, size));
    }

    /**
     * GET /admin/records/daily-expense?days=15
     * 最近 N 天每日支出汇总，用于趋势柱状图
     */
    @GetMapping("/records/daily-expense")
    public Result<List<DailyExpenseItem>> dailyExpense(
            @RequestParam(defaultValue = "15") int days
    ) {
        return Result.ok(recordService.dailyExpenseTrend(days));
    }
}

