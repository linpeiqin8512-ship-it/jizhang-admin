package com.example.jizhangadmin.mapper;

import com.example.jizhangadmin.entity.Record;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface RecordMapper {
    Record selectById(@Param("id") Integer id);

    List<Record> selectByUserId(@Param("userId") Integer userId);

    List<Record> selectAll();

    int insert(Record record);

    int updateById(Record record);

    int deleteById(@Param("id") Integer id);

    Map<String, Object> selectGlobalStats();

    List<Record> selectAdminList(
            @Param("userId") Integer userId,
            @Param("category") String category,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize
    );

    /** 返回 Map 列表，避免 JDBC 列名大小写导致 resultMap 不匹配 */
    List<Map<String, Object>> selectAdminListAsMap(
            @Param("userId") Integer userId,
            @Param("category") String category,
            @Param("sortBy") String sortBy,
            @Param("sortOrder") String sortOrder,
            @Param("offset") int offset,
            @Param("pageSize") int pageSize
    );

    long countAdminList(@Param("userId") Integer userId, @Param("category") String category);

    List<Record> selectGlobalPage(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /** 返回 Map 列表，避免 JDBC 列名大小写导致 resultMap 不匹配 */
    List<Map<String, Object>> selectGlobalPageAsMap(@Param("offset") int offset, @Param("pageSize") int pageSize);

    /** 全站最新 10 条，与 Android 一致：SELECT TOP 10 FROM Records ORDER BY record_date DESC */
    List<Record> selectLatest10();

    /** 返回 Map 列表，避免 JDBC 列名大小写导致 resultMap 不匹配 */
    List<Map<String, Object>> selectLatest10AsMap();

    long countGlobal();

    Map<String, Object> selectSummary();

    /** 最近 N 天内每日支出汇总（type_name=支出，按 date 分组），返回 date(yyyy-MM-dd) 与 total；使用应用传入的日期范围避免时区偏差 */
    List<Map<String, Object>> selectDailyExpenseLastDays(
            @Param("startDate") String startDate,
            @Param("endDate") String endDate
    );
}

