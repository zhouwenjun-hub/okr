package com.okr.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class KeyResultDTO {
    private Long id;
    private Long objectiveId;
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;
}
