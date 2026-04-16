package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.okr.dto.CommentDTO;
import com.okr.dto.CreateCommentRequest;
import com.okr.entity.OkrComment;
import com.okr.entity.SysUser;
import com.okr.mapper.OkrCommentMapper;
import com.okr.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final OkrCommentMapper okrCommentMapper;
    private final SysUserMapper sysUserMapper;

    public List<CommentDTO> getCommentsByUserAndPeriod(Long targetUserId, Long periodId) {
        List<OkrComment> comments = okrCommentMapper.selectList(
                new LambdaQueryWrapper<OkrComment>()
                        .eq(OkrComment::getTargetUserId, targetUserId)
                        .eq(OkrComment::getPeriodId, periodId)
                        .orderByDesc(OkrComment::getCreatedAt)
        );

        return comments.stream()
                .map(comment -> {
                    CommentDTO dto = new CommentDTO();
                    dto.setId(comment.getId());
                    dto.setUserId(comment.getUserId());
                    dto.setTargetUserId(comment.getTargetUserId());
                    dto.setPeriodId(comment.getPeriodId());
                    dto.setContent(comment.getContent());
                    dto.setCreatedAt(comment.getCreatedAt());

                    // Fetch commenter user info
                    SysUser commenter = sysUserMapper.selectById(comment.getUserId());
                    if (commenter != null) {
                        dto.setUserName(commenter.getDisplayName());
                        dto.setUserAvatar(commenter.getAvatar());
                    }

                    return dto;
                })
                .collect(Collectors.toList());
    }

    public CommentDTO createComment(Long targetUserId, CreateCommentRequest request, Long currentUserId) {
        OkrComment comment = new OkrComment();
        comment.setUserId(currentUserId);
        comment.setTargetUserId(targetUserId);
        comment.setPeriodId(request.getPeriodId());
        comment.setContent(request.getContent());
        okrCommentMapper.insert(comment);

        CommentDTO dto = new CommentDTO();
        dto.setId(comment.getId());
        dto.setUserId(currentUserId);
        dto.setTargetUserId(targetUserId);
        dto.setPeriodId(request.getPeriodId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());

        SysUser commenter = sysUserMapper.selectById(currentUserId);
        if (commenter != null) {
            dto.setUserName(commenter.getDisplayName());
            dto.setUserAvatar(commenter.getAvatar());
        }

        return dto;
    }
}
