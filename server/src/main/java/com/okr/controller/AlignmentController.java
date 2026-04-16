package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.AlignmentTreeNode;
import com.okr.dto.SetAlignmentRequest;
import com.okr.service.ObjectiveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AlignmentController {

    private final ObjectiveService objectiveService;

    @PutMapping("/api/objectives/{id}/alignment")
    public Result<Void> setAlignment(@PathVariable Long id,
                                     @Valid @RequestBody SetAlignmentRequest request) {
        Long currentUserId = getCurrentUserId();
        objectiveService.setAlignment(id, request.getSuperiorObjId(), currentUserId);
        return Result.success();
    }

    @DeleteMapping("/api/objectives/{id}/alignment")
    public Result<Void> removeAlignment(@PathVariable Long id) {
        Long currentUserId = getCurrentUserId();
        objectiveService.removeAlignment(id, currentUserId);
        return Result.success();
    }

    @GetMapping("/api/periods/{periodId}/alignment-tree")
    public Result<AlignmentTreeNode> getAlignmentTree(@PathVariable Long periodId,
                                                      @RequestParam Long userId) {
        return Result.success(objectiveService.getAlignmentTree(userId, periodId));
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
