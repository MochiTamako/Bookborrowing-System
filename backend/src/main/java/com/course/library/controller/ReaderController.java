package com.course.library.controller;

import com.course.library.common.ApiResponse;
import com.course.library.dto.ReaderRequest;
import com.course.library.service.ReaderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/readers")
public class ReaderController {
    private final ReaderService readerService;

    /**
     * 创建读者控制器。
     *
     * @param readerService 读者服务
     */
    public ReaderController(ReaderService readerService) {
        this.readerService = readerService;
    }

    /**
     * 查询读者列表。
     *
     * @param keyword 查询关键字
     * @return 读者列表响应
     */
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> list(@RequestParam(required = false) String keyword) {
        return ApiResponse.success(readerService.list(keyword));
    }

    /**
     * 新增读者。
     *
     * @param request 读者请求参数
     * @return 操作结果
     */
    @PostMapping
    public ApiResponse<Integer> create(@RequestBody ReaderRequest request) {
        return ApiResponse.success(readerService.create(request));
    }

    /**
     * 修改读者。
     *
     * @param id 读者ID
     * @param request 读者请求参数
     * @return 操作结果
     */
    @PutMapping("/{id}")
    public ApiResponse<Integer> update(@PathVariable Long id, @RequestBody ReaderRequest request) {
        return ApiResponse.success(readerService.update(id, request));
    }

    /**
     * 删除读者。
     *
     * @param id 读者ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public ApiResponse<Integer> delete(@PathVariable Long id) {
        return ApiResponse.success(readerService.delete(id));
    }
}
