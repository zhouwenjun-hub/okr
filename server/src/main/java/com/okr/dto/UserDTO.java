package com.okr.dto;

import lombok.Data;

@Data
public class UserDTO {
    private Long id;
    private String username;
    private String displayName;
    private String avatar;
    private String role;
    private String color;
    private Long superiorId;
    private Long deptId;
    private String deptName;
    private Boolean isAdmin;
}
