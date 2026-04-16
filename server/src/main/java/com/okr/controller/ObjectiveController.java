package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CreateObjectiveRequest;
import com.okr.dto.ObjectiveDTO;
import com.okr.dto.UpdateObjectiveRequest;
import com.okr.service.ObjectiveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ObjectiveController {

    private final ObjectiveService objectiveService;

    @GetMapping("/api/periods/{periodId}/objectives")
    public Result<List<ObjectiveDTO>> getObjectivesByUserAndPeriod(
            @PathVariable Long periodId,
            @RequestParam Long userId) {
        return Result.success(objectiveService.getObjectivesByUserAndPeriod(userId, periodId));
    }

    @PostMapping("/api/objectives")
    public Result<ObjectiveDTO> createObjective(@Valid @RequestBody CreateObjectiveRequest request) {
        Long userId = getCurrentUserId();
        return Result.success(objectiveService.createObjective(userId, request));
    }

    @PutMapping("/api/objectives/{id}")
    public Result<ObjectiveDTO> updateObjective(@PathVariable Long id,
                                                @Valid @RequestBody UpdateObjectiveRequest request) {
        return Result.success(objectiveService.updateObjective(id, request, getCurrentUserId()));
    }

    @DeleteMapping("/api/objectives/{id}")
    public Result<Void> deleteObjective(@PathVariable Long id) {
        objectiveService.deleteObjective(id, getCurrentUserId());
        return Result.success();
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
