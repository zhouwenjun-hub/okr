package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CreateKeyResultRequest;
import com.okr.dto.KeyResultDTO;
import com.okr.dto.UpdateKeyResultRequest;
import com.okr.service.KeyResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class KeyResultController {

    private final KeyResultService keyResultService;

    @GetMapping("/api/objectives/{objectiveId}/key-results")
    public Result<List<KeyResultDTO>> getKeyResultsByObjective(@PathVariable Long objectiveId) {
        return Result.success(keyResultService.getKeyResultsByObjective(objectiveId));
    }

    @PostMapping("/api/objectives/{objectiveId}/key-results")
    public Result<KeyResultDTO> createKeyResult(@PathVariable Long objectiveId,
                                                @Valid @RequestBody CreateKeyResultRequest request) {
        return Result.success(keyResultService.createKeyResult(objectiveId, request, getCurrentUserId()));
    }

    @PutMapping("/api/key-results/{id}")
    public Result<KeyResultDTO> updateKeyResult(@PathVariable Long id,
                                                @Valid @RequestBody UpdateKeyResultRequest request) {
        return Result.success(keyResultService.updateKeyResult(id, request, getCurrentUserId()));
    }

    @DeleteMapping("/api/key-results/{id}")
    public Result<Void> deleteKeyResult(@PathVariable Long id) {
        keyResultService.deleteKeyResult(id, getCurrentUserId());
        return Result.success();
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
