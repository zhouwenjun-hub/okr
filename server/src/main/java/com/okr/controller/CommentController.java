package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CommentDTO;
import com.okr.dto.CreateCommentRequest;
import com.okr.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users/{userId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping
    public Result<List<CommentDTO>> getCommentsByUserAndPeriod(
            @PathVariable Long userId,
            @RequestParam Long periodId) {
        return Result.success(commentService.getCommentsByUserAndPeriod(userId, periodId));
    }

    @PostMapping
    public Result<CommentDTO> createComment(@PathVariable Long userId,
                                            @Valid @RequestBody CreateCommentRequest request) {
        Long currentUserId = getCurrentUserId();
        return Result.success(commentService.createComment(userId, request, currentUserId));
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
