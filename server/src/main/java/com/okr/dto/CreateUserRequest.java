package com.okr.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateUserRequest {
    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    @NotBlank(message = "显示名不能为空")
    private String displayName;

    @NotBlank(message = "头像不能为空")
    private String avatar;

    @NotBlank(message = "角色不能为空")
    private String role;

    @NotBlank(message = "颜色不能为空")
    private String color;

    private Long superiorId;
    private Long deptId;
}
