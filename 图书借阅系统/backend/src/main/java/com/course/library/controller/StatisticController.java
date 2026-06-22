package com.course.library.controller;

import com.course.library.common.ApiResponse;
import com.course.library.service.StatisticService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticController {
    private final StatisticService statisticService;

    /**
     * 创建统计控制器。
     *
     * @param statisticService 统计服务
     */
    public StatisticController(StatisticService statisticService) {
        this.statisticService = statisticService;
    }

    /**
     * 查询首页统计数据。
     *
     * @return 统计数据响应
     */
    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> dashboard() {
        return ApiResponse.success(statisticService.dashboard());
    }
}
