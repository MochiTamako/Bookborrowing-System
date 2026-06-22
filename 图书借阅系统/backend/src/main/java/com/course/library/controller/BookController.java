package com.course.library.controller;

import com.course.library.common.ApiResponse;
import com.course.library.dto.BookRequest;
import com.course.library.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookService bookService;

    /**
     * 创建图书控制器。
     *
     * @param bookService 图书服务
     */
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * 查询图书列表。
     *
     * @param keyword 查询关键字
     * @return 图书列表响应
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.success(bookService.list(keyword));
    }

    /**
     * 新增图书。
     *
     * @param request 图书请求参数
     * @return 操作结果
     */
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody BookRequest request) {
        return ApiResponse.success(bookService.create(request));
    }

    /**
     * 修改图书。
     *
     * @param id 图书ID
     * @param request 图书请求参数
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public ApiResponse<Integer> update(@PathVariable Long id, @RequestBody BookRequest request) {
        return ApiResponse.success(bookService.update(id, request));
    }

    /**
     * 删除图书。
     *
     * @param id 图书ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Integer> delete(@PathVariable Long id) {
        return ApiResponse.success(bookService.delete(id));
    }

    /**
     * 查询图书分类。
     *
     * @return 分类列表响应
     */
    @GetMapping("/categories")
    public ApiResponse<List<Map<String, Object>>> categories() {
        return ApiResponse.success(bookService.categories());
    }
}
