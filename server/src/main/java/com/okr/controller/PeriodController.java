package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CreatePeriodRequest;
import com.okr.dto.PeriodDTO;
import com.okr.service.PeriodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/periods")
@RequiredArgsConstructor
public class PeriodController {

    private final PeriodService periodService;

    @GetMapping
    public Result<List<PeriodDTO>> getAllPeriods() {
        return Result.success(periodService.getAllPeriods());
    }

    @GetMapping("/{id}")
    public Result<PeriodDTO> getPeriodById(@PathVariable Long id) {
        return Result.success(periodService.getPeriodById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PeriodDTO> createPeriod(@Valid @RequestBody CreatePeriodRequest request) {
        return Result.success(periodService.createPeriod(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<PeriodDTO> updatePeriod(@PathVariable Long id, @Valid @RequestBody CreatePeriodRequest request) {
        return Result.success(periodService.updatePeriod(id, request));
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> archivePeriod(@PathVariable Long id) {
        periodService.archivePeriod(id);
        return Result.success();
    }
}
