package com.okr.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateObjectiveRequest {
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;
    private String progressLog;
}
