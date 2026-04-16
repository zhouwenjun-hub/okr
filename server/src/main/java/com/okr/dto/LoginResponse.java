package com.okr.dto;

import lombok.Data;
import java.util.List;

@Data
public class LoginResponse {
    private String token;
    private UserDTO user;

    @Data
    public static class UserDTO {
        private Long id;
        private String username;
        private String displayName;
        private String avatar;
        private String role;
        private String color;
        private Boolean isAdmin;
    }
}
