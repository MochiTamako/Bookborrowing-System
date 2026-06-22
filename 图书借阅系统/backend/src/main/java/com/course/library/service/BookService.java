package com.course.library.service;

import com.course.library.dto.BookRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BookService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * 创建图书服务。
     *
     * @param jdbcTemplate 数据库访问模板
     */
    public BookService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 按关键字查询图书，支持简单查询和关联分类查询。
     *
     * @param keyword 查询关键字
     * @return 图书列表
     */
    public List<Map<String, Object>> list(String keyword) {
        String like = "%" + (keyword == null ? "" : keyword) + "%";
        String sql = """
                SELECT b.id, b.book_no AS bookNo, b.title, b.author, b.publisher,
                       b.category_id AS categoryId, c.name AS categoryName,
                       b.price, b.total_count AS totalCount, b.available_count AS availableCount,
                       b.status, b.created_time AS createdTime
                FROM book b
                JOIN category c ON b.category_id = c.id
                WHERE b.title LIKE ? OR b.author LIKE ? OR c.name LIKE ? OR b.book_no LIKE ?
                ORDER BY b.id DESC
                """;
        return jdbcTemplate.queryForList(sql, like, like, like, like);
    }

    /**
     * 新增图书。
     *
     * @param request 图书请求参数
     * @return 受影响行数
     */
    public int create(BookRequest request) {
        String sql = """
                INSERT INTO book(book_no, title, author, publisher, category_id, price, total_count, available_count, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        return jdbcTemplate.update(sql, request.bookNo(), request.title(), request.author(), request.publisher(),
                request.categoryId(), request.price(), request.totalCount(), request.availableCount(), request.status());
    }

    /**
     * 修改图书信息。
     *
     * @param id 图书ID
     * @param request 图书请求参数
     * @return 受影响行数
     */
    public int update(Long id, BookRequest request) {
        String sql = """
                UPDATE book
                SET book_no = ?, title = ?, author = ?, publisher = ?, category_id = ?,
                    price = ?, total_count = ?, available_count = ?, status = ?
                WHERE id = ?
                """;
        return jdbcTemplate.update(sql, request.bookNo(), request.title(), request.author(), request.publisher(),
                request.categoryId(), request.price(), request.totalCount(), request.availableCount(), request.status(), id);
    }

    /**
     * 删除图书。
     *
     * @param id 图书ID
     * @return 受影响行数
     */
    public int delete(Long id) {
        return jdbcTemplate.update("DELETE FROM book WHERE id = ?", id);
    }

    /**
     * 查询全部图书分类。
     *
     * @return 分类列表
     */
    public List<Map<String, Object>> categories() {
        return jdbcTemplate.queryForList("SELECT id, name, description FROM category ORDER BY id");
    }
}
