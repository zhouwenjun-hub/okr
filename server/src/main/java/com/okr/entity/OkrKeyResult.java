package com.okr.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("okr_key_result")
public class OkrKeyResult {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long objectiveId;
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
