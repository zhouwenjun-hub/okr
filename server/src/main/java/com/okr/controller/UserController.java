package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CreateUserRequest;
import com.okr.dto.PageResult;
import com.okr.dto.UpdateUserRequest;
import com.okr.dto.UserDTO;
import com.okr.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public Result<List<UserDTO>> getAllUsers() {
        return Result.success(userService.getAllUsers());
    }

    @GetMapping("/undeparted")
    public Result<PageResult<UserDTO>> getUndepartedUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(userService.getUndepartedUsers(pageNum, pageSize, keyword));
    }

    @GetMapping("/{id}")
    public Result<UserDTO> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }

    @GetMapping("/{id}/subordinates")
    public Result<List<UserDTO>> getSubordinates(@PathVariable Long id) {
        return Result.success(userService.getSubordinates(id));
    }

    @GetMapping("/{id}/superior")
    public Result<UserDTO> getSuperior(@PathVariable Long id) {
        return Result.success(userService.getSuperior(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDTO> createUser(@Valid @RequestBody CreateUserRequest request) {
        return Result.success(userService.createUser(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<UserDTO> updateUser(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        return Result.success(userService.updateUser(id, request));
    }
}
