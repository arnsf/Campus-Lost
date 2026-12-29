package com.itheima.found.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统计概览视图：各类计数与成功率、归还率，供管理端图表展示。
 */
@Schema(description = "统计概览视图（供前端 ECharts 使用）")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatsVO {

    @Schema(description = "失物数：type=1 且未删除")
    private long lostCount;

    @Schema(description = "招领数：type=2 且未删除")
    private long foundCount;

    @Schema(description = "已认领数：status=1 且未删除")
    private long claimedCount;

    @Schema(description = "已归还数：status=3 且未删除（完成结案）")
    private long returnedCount;

    @Schema(description = "已关闭数：status=2 且未删除")
    private long closedCount;

    @Schema(description = "总信息数：未删除的全部信息")
    private long totalCount;

    @Schema(description = "认领成功率（%）：已认领数 / 总信息数 × 100，保留 2 位小数；总数为 0 时为 0.0")
    private double successRate;

    @Schema(description = "归还率（%）：已归还数 / 总信息数 × 100，保留 2 位小数；总数为 0 时为 0.0")
    private double returnRate;
}