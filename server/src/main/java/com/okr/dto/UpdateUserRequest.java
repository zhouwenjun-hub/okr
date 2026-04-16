package com.okr.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String displayName;
    private String avatar;
    private String role;
    private String color;
    private Long superiorId;
    private Long deptId;
    private Boolean clearDeptId;
}
