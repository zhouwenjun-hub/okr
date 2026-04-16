package com.okr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class ObjectiveDTO {
    private Long id;
    private Long userId;
    private Long periodId;
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;
    private String progressLog;
    private Long superiorObjId;
    private java.util.List<KeyResultDTO> keyResults;
    private AlignedToInfo alignedTo;

    @Data
    public static class AlignedToInfo {
        private Long superiorObjId;
        private String superiorName;
        private String objectiveTitle;
    }
}
