package com.okr.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class CreateKeyResultRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private BigDecimal weight = BigDecimal.valueOf(33.3);
}
