package com.okr.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class UpdateKeyResultRequest {
    private String title;
    private Integer progress;
    private BigDecimal weight;
    private BigDecimal score;
}
