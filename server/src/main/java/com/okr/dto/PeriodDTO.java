package com.okr.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class PeriodDTO {
    private Long id;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer status;
}
