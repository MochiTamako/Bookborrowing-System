package com.course.library.service;

import com.course.library.dto.ReaderRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ReaderService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * 创建读者服务。
     *
     * @param jdbcTemplate 数据库访问模板
     */
    public ReaderService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 按关键字查询读者。
     *
     * @param keyword 查询关键字
     * @return 读者列表
     */
    public List<Map<String, Object>> list(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        String sql = """
                SELECT id, reader_no AS readerNo, name, phone, email, status, created_time AS createdTime
                FROM reader
                WHERE reader_no LIKE ? OR name LIKE ? OR phone LIKE ?
                ORDER BY id DESC
                """;
        return jdbcTemplate.queryForList(sql, like, like, like);
    }

    /**
     * 新增读者。
     *
     * @param request 读者请求参数
     * @return 受影响行数
     */
    public int create(ReaderRequest request) {
        String sql = "INSERT INTO reader(reader_no, name, phone, email, status) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, request.readerNo(), request.name(), request.phone(), request.email(), request.status());
    }

    /**
     * 修改读者信息。
     *
     * @param id 读者ID
     * @param request 读者请求参数
     * @return 受影响行数
     */
    public int update(Long id, ReaderRequest request) {
        String sql = "UPDATE reader SET reader_no = ?, name = ?, phone = ?, email = ?, status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, request.readerNo(), request.name(), request.phone(), request.email(), request.status(), id);
    }

    /**
     * 删除读者。
     *
     * @param id 读者ID
     * @return 受影响行数
     */
    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM reader WHERE id = ?", id);
    }
}
