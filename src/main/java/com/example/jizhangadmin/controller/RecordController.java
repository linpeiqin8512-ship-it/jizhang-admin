package com.example.jizhangadmin.controller;

import com.example.jizhangadmin.common.Result;
import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.RecordSummary;
import com.example.jizhangadmin.entity.Record;
import com.example.jizhangadmin.service.RecordService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class RecordController {
    private final RecordService recordService;

    public RecordController(RecordService recordService) {
        this.recordService = recordService;
    }

    /**
     * GET /api/records?page=1&size=20
     * 全站分页查询 Records 表
     */
    @GetMapping
    public Result<PageResult<Record>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return Result.ok(recordService.globalPage(page, size));
    }

    /**
     * GET /api/records/latest
     * 全站最新 10 条账单（看板用，与 Android Records 表一致）
     */
    @GetMapping("/latest")
    public Result<List<Record>> latest() {
        return Result.ok(recordService.latest10());
    }

    /**
     * GET /api/records/summary
     * 全站汇总：总收入、总支出
     */
    @GetMapping("/summary")
    public Result<RecordSummary> summary() {
        return Result.ok(recordService.summary());
    }

    /**
     * PUT /api/records
     * 管理员修改账单：接收完整 Record（需带 id），更新数据库对应记录
     */
    @PutMapping
    public Result<Void> update(@RequestBody Record record) {
        if (record == null || record.getId() == null) {
            return Result   .fail(400, "缺少账单ID");
        }
        int rows = recordService.update(record);
        if (rows <= 0) {
            return Result.fail(404, "更新失败或记录不存在");
        }
        return Result.ok(null);
    }
}

