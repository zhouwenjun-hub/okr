package com.okr.dto;

import lombok.Data;

@Data
public class UpdateDepartmentRequest {
    private String name;
    private Long parentId;
    private Long leaderId;
    private Integer sortOrder;
}
