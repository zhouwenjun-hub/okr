package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.LoginRequest;
import com.okr.dto.LoginResponse;
import com.okr.dto.UserDTO;
import com.okr.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return Result.success(response);
    }

    @GetMapping("/me")
    public Result<UserDTO> me() {
        Long userId = getCurrentUserId();
        UserDTO userDTO = authService.getMe(userId);
        return Result.success(userDTO);
    }

    private Long getCurrentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
