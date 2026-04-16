package com.okr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateObjectiveRequest {
    @NotNull(message = "周期ID不能为空")
    private Long periodId;

    @NotBlank(message = "标题不能为空")
    private String title;

    private Long superiorObjId;
}
