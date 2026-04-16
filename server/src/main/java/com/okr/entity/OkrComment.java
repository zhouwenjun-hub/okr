package com.okr.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("okr_comment")
public class OkrComment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long targetUserId;
    private Long periodId;
    private String content;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    // Non-persistent: user info for API response
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userAvatar;
}
