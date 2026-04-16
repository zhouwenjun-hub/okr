package com.okr.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("okr_objective")
public class OkrObjective {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long periodId;
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;
    private String progressLog;
    private Long superiorObjId;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    // Non-persistent: key results loaded separately
    @TableField(exist = false)
    private java.util.List<OkrKeyResult> keyResults;

    // Non-persistent: aligned-to info for API response
    @TableField(exist = false)
    private AlignedToInfo alignedTo;

    @Data
    public static class AlignedToInfo {
        private Long superiorObjId;
        private String superiorName;
        private String objectiveTitle;
    }
}
