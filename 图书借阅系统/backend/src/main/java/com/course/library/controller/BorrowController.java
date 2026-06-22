package com.course.library.controller;

import com.course.library.common.ApiResponse;
import com.course.library.dto.BorrowRequest;
import com.course.library.service.BorrowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrows")
public class BorrowController {
    private final BorrowService borrowService;

    /**
     * 创建借阅控制器。
     *
     * @param borrowService 借阅服务
     */
    public BorrowController(BorrowService borrowService) {
        this.borrowService = borrowService;
    }

    /**
     * 查询借阅记录。
     *
     * @return 借阅记录响应
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.success(borrowService.list());
    }

    /**
     * 借出图书。
     *
     * @param request 借阅请求参数
     * @return 操作结果
     */
    @PostMapping
    public ApiResponse<String> borrow(@RequestBody BorrowRequest request) {
        borrowService.borrow(request);
        return ApiResponse.success("借阅成功");
    }

    /**
     * 归还图书。
     *
     * @param id 借阅记录ID
     * @return 操作结果
     */
    @PutMapping("/{id}/return")
    public ApiResponse<String> returnBook(@PathVariable Long id) {
        borrowService.returnBook(id);
        return ApiResponse.success("归还成功");
    }

    /**
     * 查询借阅排行榜。
     *
     * @return 排行榜响应
     */
    @GetMapping("/ranking")
    public ApiResponse<List<Map<String, Object>>> ranking() {
        return ApiResponse.success(borrowService.ranking());
    }
}
