package com.okr.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDepartmentRequest {
    @NotBlank(message = "部门名称不能为空")
    private String name;

    private Long parentId;
    private Long leaderId;
    private Integer sortOrder;
}
