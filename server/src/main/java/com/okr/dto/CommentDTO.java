package com.okr.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CommentDTO {
    private Long id;
    private Long userId;
    private Long targetUserId;
    private Long periodId;
    private String content;
    private LocalDateTime createdAt;
    private String userName;
    private String userAvatar;
}
