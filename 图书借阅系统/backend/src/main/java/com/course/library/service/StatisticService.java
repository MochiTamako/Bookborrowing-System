package com.course.library.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticService {
    private final JdbcTemplate jdbcTemplate;
    private final BorrowService borrowService;

    /**
     * 创建统计服务。
     *
     * @param jdbcTemplate 数据库访问模板
     * @param borrowService 借阅服务
     */
    public StatisticService(JdbcTemplate jdbcTemplate, BorrowService borrowService) {
        this.jdbcTemplate = jdbcTemplate;
        this.borrowService = borrowService;
    }

    /**
     * 组合首页统计数据。
     *
     * @return 统计面板数据
     */
    public Map<String, Object> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("bookCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM book", Integer.class));
        data.put("readerCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM reader", Integer.class));
        data.put("borrowedCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM borrow_record WHERE status = 'BORROWED'", Integer.class));
        data.put("overdueCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM v_overdue_record", Integer.class));
        data.put("categoryStats", categoryStats());
        data.put("borrowRanking", borrowService.ranking());
        return data;
    }

    /**
     * 通过数据库视图查询分类统计。
     *
     * @return 分类统计列表
     */
    public List<Map<String, Object>> categoryStats() {
        return jdbcTemplate.queryForList("SELECT category_name AS categoryName, book_count AS bookCount, total_copy AS totalCopy FROM v_book_borrow_stat");
    }
}
