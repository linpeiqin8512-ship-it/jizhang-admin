package com.example.jizhangadmin.service;

import com.example.jizhangadmin.dto.DailyExpenseItem;
import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.RecordStats;
import com.example.jizhangadmin.entity.Record;

import java.util.List;

public interface RecordService {
    /** 全站最新 10 条账单（看板用，与 Android 表 Records 一致） */
    List<Record> latest10();

    RecordStats globalStats();

    PageResult<Record> adminList(Integer userId, String category, String sortBy, String sortOrder, int page, int size);

    PageResult<Record> globalPage(int page, int size);

    /**
     * 全站汇总：总收入、总支出
     */
    com.example.jizhangadmin.dto.RecordSummary summary();

    /**
     * 最近 N 天每日支出汇总（含无数据日期补 0），用于趋势图
     */
    List<DailyExpenseItem> dailyExpenseTrend(int days);

    /**
     * 根据 id 更新账单（金额、分类、备注等）
     */
    int update(Record record);
}

