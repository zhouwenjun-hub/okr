package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.*;
import com.okr.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<DashboardOverviewDTO> getOverview(
            @RequestParam Long periodId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String personnelType) {
        return Result.success(dashboardService.getOverview(periodId, deptId, personnelType));
    }

    @GetMapping("/attention-items")
    public Result<List<DashboardAttentionItemDTO>> getAttentionItems(
            @RequestParam Long periodId) {
        return Result.success(dashboardService.getAttentionItems(periodId));
    }

    @GetMapping("/distribution")
    public Result<DashboardDistributionDTO> getDistribution(
            @RequestParam Long periodId,
            @RequestParam(required = false) Long deptId) {
        return Result.success(dashboardService.getDistribution(periodId, deptId));
    }

    @GetMapping("/details")
    public Result<PageResult<DashboardDetailRowDTO>> getDetails(
            @RequestParam Long periodId,
            @RequestParam(required = false) Long deptId,
            @RequestParam(required = false) String personnelType,
            @RequestParam(defaultValue = "department") String tab,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return Result.success(dashboardService.getDetails(periodId, deptId, personnelType, tab, keyword, pageNum, pageSize));
    }
}
