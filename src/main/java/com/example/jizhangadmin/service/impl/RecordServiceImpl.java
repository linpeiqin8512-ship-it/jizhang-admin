package com.example.jizhangadmin.service.impl;

import com.example.jizhangadmin.dto.DailyExpenseItem;
import com.example.jizhangadmin.dto.PageResult;
import com.example.jizhangadmin.dto.RecordStats;
import com.example.jizhangadmin.dto.RecordSummary;
import com.example.jizhangadmin.entity.Record;
import com.example.jizhangadmin.mapper.RecordMapper;
import com.example.jizhangadmin.service.RecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RecordServiceImpl implements RecordService {
    private final RecordMapper recordMapper;

    public RecordServiceImpl(RecordMapper recordMapper) {
        this.recordMapper = recordMapper;
    }

    /** 从 Map 转 Record，兼容列名大小写（record_id / RECORD_ID 等） */
    private static Record mapToRecord(Map<String, Object> m) {
        if (m == null || m.isEmpty()) return null;
        Record r = new Record();
        r.setId(getInt(m, "record_id"));
        r.setUserId(getInt(m, "user_id"));
        r.setAmount(getDouble(m, "amount"));
        r.setTypeName(getStr(m, "type_name"));
        r.setCategory(getStr(m, "category"));
        r.setRemark(getStr(m, "remark"));
        r.setDate(getStr(m, "record_date"));
        return r;
    }

    private static Integer getInt(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) v = m.get(key.toUpperCase());
        if (v == null) v = m.get(key.toLowerCase());
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private static Double getDouble(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) v = m.get(key.toUpperCase());
        if (v == null) v = m.get(key.toLowerCase());
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try { return Double.parseDouble(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private static String getStr(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (v == null) v = m.get(key.toUpperCase());
        if (v == null) v = m.get(key.toLowerCase());
        return v != null ? String.valueOf(v) : null;
    }

    @Override
    public List<Record> latest10() {
        List<Map<String, Object>> rows = recordMapper.selectLatest10AsMap();
        List<Record> list = new ArrayList<>(rows != null ? rows.size() : 0);
        if (rows != null) for (Map<String, Object> m : rows) {
            Record r = mapToRecord(m);
            if (r != null) list.add(r);
        }
        return list;
    }

    @Override
    public RecordStats globalStats() {
        Map<String, Object> map = recordMapper.selectGlobalStats();
        double totalExpense = toDouble(map.get("totalExpense"));
        double totalIncome = toDouble(map.get("totalIncome"));
        long todayCount = toLong(map.get("todayCount"));
        return new RecordStats(totalExpense, totalIncome, todayCount);
    }

    @Override
    public PageResult<Record> adminList(Integer userId, String category, String sortBy, String sortOrder, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int offset = (safePage - 1) * safeSize;

        String safeSortBy = ("amount".equalsIgnoreCase(sortBy) || "date".equalsIgnoreCase(sortBy))
                ? sortBy.toLowerCase()
                : "date";
        String safeSortOrder = "asc".equalsIgnoreCase(sortOrder) ? "asc" : "desc";

        long total = recordMapper.countAdminList(userId, category);
        List<Map<String, Object>> rows = recordMapper.selectAdminListAsMap(userId, category, safeSortBy, safeSortOrder, offset, safeSize);
        List<Record> list = new ArrayList<>(rows != null ? rows.size() : 0);
        if (rows != null) for (Map<String, Object> m : rows) {
            Record r = mapToRecord(m);
            if (r != null) list.add(r);
        }
        return new PageResult<>(total, safePage, safeSize, list);
    }

    @Override
    public PageResult<Record> globalPage(int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 200);
        int offset = (safePage - 1) * safeSize;
        long total = recordMapper.countGlobal();
        List<Map<String, Object>> rows = recordMapper.selectGlobalPageAsMap(offset, safeSize);
        List<Record> list = new ArrayList<>(rows != null ? rows.size() : 0);
        if (rows != null) for (Map<String, Object> m : rows) {
            Record r = mapToRecord(m);
            if (r != null) list.add(r);
        }
        return new PageResult<>(total, safePage, safeSize, list);
    }

    @Override
    public RecordSummary summary() {
        Map<String, Object> map = recordMapper.selectSummary();
        double totalIncome = toDouble(map.get("totalIncome"));
        double totalExpense = toDouble(map.get("totalExpense"));
        return new RecordSummary(totalIncome, totalExpense);
    }

    @Override
    public List<DailyExpenseItem> dailyExpenseTrend(int days) {
        int safeDays = Math.min(Math.max(days, 1), 90);
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(safeDays - 1);
        DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE;
        String startDateStr = start.format(fmt);
        String endDateStr = end.format(fmt);
        List<String> dateStrings = new ArrayList<>(safeDays);
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            dateStrings.add(d.format(fmt));
        }
        List<Map<String, Object>> rows = recordMapper.selectDailyExpenseLastDays(startDateStr, endDateStr);
        Map<String, Double> totalByDate = new HashMap<>();
        if (rows != null) {
            for (Map<String, Object> row : rows) {
                String d = getStr(row, "d");
                if (d != null) {
                    if (d.length() > 10) d = d.substring(0, 10);
                    totalByDate.put(d, toDouble(getDouble(row, "total")));
                }
            }
        }
        List<DailyExpenseItem> result = new ArrayList<>(dateStrings.size());
        for (String d : dateStrings) {
            result.add(new DailyExpenseItem(d, totalByDate.getOrDefault(d, 0d)));
        }
        return result;
    }

    @Override
    public int update(Record record) {
        if (record == null || record.getId() == null) return 0;
        return recordMapper.updateById(record);
    }

    private static double toDouble(Object v) {
        if (v == null) return 0d;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (Exception ignored) {
            return 0d;
        }
    }

    private static long toLong(Object v) {
        if (v == null) return 0L;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (Exception ignored) {
            return 0L;
        }
    }
}

