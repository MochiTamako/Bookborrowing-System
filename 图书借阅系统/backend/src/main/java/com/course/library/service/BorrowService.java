package com.course.library.service;

import com.course.library.dto.BorrowRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class BorrowService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * 创建借阅服务。
     *
     * @param jdbcTemplate 数据库访问模板
     */
    public BorrowService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 查询借阅记录，包含图书和读者关联信息。
     *
     * @return 借阅记录列表
     */
    public List<Map<String, Object>> list() {
        String sql = """
                SELECT br.id, b.title AS bookTitle, r.name AS readerName,
                       br.borrow_time AS borrowTime, br.due_time AS dueTime,
                       br.return_time AS returnTime,
                       CASE
                         WHEN br.status = 'BORROWED' AND br.due_time < NOW() THEN 'OVERDUE'
                         ELSE br.status
                       END AS status,
                       br.note
                FROM borrow_record br
                JOIN book b ON br.book_id = b.id
                JOIN reader r ON br.reader_id = r.id
                ORDER BY br.id DESC
                """;
        return jdbcTemplate.queryForList(sql);
    }

    /**
     * 借出图书，调用数据库存储过程完成库存扣减和记录写入。
     *
     * @param request 借阅请求参数
     */
    public void borrow(BorrowRequest request) {
        jdbcTemplate.update("CALL sp_borrow_book(?, ?, ?)", request.bookId(), request.readerId(), request.days());
    }

    /**
     * 归还图书，保证借阅状态和图书库存同步更新。
     *
     * @param recordId 借阅记录ID
     */
    @Transactional
    public void returnBook(Long recordId) {
        Long bookId = jdbcTemplate.queryForObject(
                "SELECT book_id FROM borrow_record WHERE id = ? AND status = 'BORROWED'",
                Long.class,
                recordId
        );
        jdbcTemplate.update("UPDATE borrow_record SET status = 'RETURNED', return_time = NOW() WHERE id = ?", recordId);
        jdbcTemplate.update("UPDATE book SET available_count = available_count + 1 WHERE id = ?", bookId);
    }

    /**
     * 查询图书借阅排行榜，体现复杂分组统计查询。
     *
     * @return 借阅排行数据
     */
    public List<Map<String, Object>> ranking() {
        String sql = """
                SELECT b.title, b.author, COUNT(br.id) AS borrowCount
                FROM book b
                LEFT JOIN borrow_record br ON b.id = br.book_id
                GROUP BY b.id, b.title, b.author
                ORDER BY borrowCount DESC, b.id ASC
                LIMIT 10
                """;
        return jdbcTemplate.queryForList(sql);
    }
}
