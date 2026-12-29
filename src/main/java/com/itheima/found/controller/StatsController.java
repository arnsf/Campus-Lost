package com.itheima.found.controller;

import com.itheima.found.common.Result;
import com.itheima.found.service.StatsService;
import com.itheima.found.vo.StatsVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 统计接口：面向管理端的数据概览，供前端图表展示。
 */
@Tag(name = "数据统计", description = "统计概览（管理员）")
@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    @Operation(summary = "统计概览", description = "失物数、招领数、已认领数、总信息数、认领成功率（已认领数/总信息数×100，保留2位小数）")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/overview")
    public Result<StatsVO> overview() {
        return Result.success(statsService.overview());
    }
}