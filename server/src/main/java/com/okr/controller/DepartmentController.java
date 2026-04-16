package com.okr.controller;

import com.okr.common.Result;
import com.okr.dto.CreateDepartmentRequest;
import com.okr.dto.DepartmentDTO;
import com.okr.dto.UpdateDepartmentRequest;
import com.okr.service.DepartmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @GetMapping
    public Result<List<DepartmentDTO>> getAllDepartments() {
        return Result.success(departmentService.getAllDepartments());
    }

    @GetMapping("/tree")
    public Result<DepartmentDTO> getDepartmentTree() {
        return Result.success(departmentService.getDepartmentTree());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DepartmentDTO> createDepartment(@Valid @RequestBody CreateDepartmentRequest request) {
        return Result.success(departmentService.createDepartment(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<DepartmentDTO> updateDepartment(@PathVariable Long id,
                                                   @RequestBody UpdateDepartmentRequest request) {
        return Result.success(departmentService.updateDepartment(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return Result.success();
    }
}
