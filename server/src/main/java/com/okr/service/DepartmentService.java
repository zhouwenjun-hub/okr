package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.okr.dto.CreateDepartmentRequest;
import com.okr.dto.DepartmentDTO;
import com.okr.dto.UpdateDepartmentRequest;
import com.okr.entity.SysDepartment;
import com.okr.entity.SysUser;
import com.okr.mapper.SysDepartmentMapper;
import com.okr.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepartmentService {

    private final SysDepartmentMapper departmentMapper;
    private final SysUserMapper userMapper;

    public List<DepartmentDTO> getAllDepartments() {
        List<SysDepartment> departments = departmentMapper.selectList(
                new LambdaQueryWrapper<SysDepartment>().orderByAsc(SysDepartment::getSortOrder)
        );
        return departments.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public DepartmentDTO getDepartmentTree() {
        List<SysDepartment> departments = departmentMapper.selectList(
                new LambdaQueryWrapper<SysDepartment>().orderByAsc(SysDepartment::getSortOrder)
        );
        List<DepartmentDTO> dtoList = departments.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
        return buildTree(dtoList);
    }

    public DepartmentDTO createDepartment(CreateDepartmentRequest request) {
        SysDepartment dept = new SysDepartment();
        dept.setName(request.getName());
        dept.setParentId(request.getParentId());
        dept.setLeaderId(request.getLeaderId());
        dept.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        departmentMapper.insert(dept);
        return toDTO(dept);
    }

    public DepartmentDTO updateDepartment(Long id, UpdateDepartmentRequest request) {
        SysDepartment dept = departmentMapper.selectById(id);
        if (dept == null) {
            throw new RuntimeException("部门不存在");
        }
        if (request.getName() != null) {
            dept.setName(request.getName());
        }
        if (request.getParentId() != null) {
            // 防止将自己设为自己的上级（循环引用）
            if (request.getParentId().equals(id)) {
                throw new RuntimeException("不能将自己设为上级部门");
            }
            dept.setParentId(request.getParentId());
        }
        if (request.getLeaderId() != null) {
            dept.setLeaderId(request.getLeaderId());
        }
        if (request.getSortOrder() != null) {
            dept.setSortOrder(request.getSortOrder());
        }
        departmentMapper.updateById(dept);
        return toDTO(dept);
    }

    public void deleteDepartment(Long id) {
        // 检查是否有子部门
        Long childCount = departmentMapper.selectCount(
                new LambdaQueryWrapper<SysDepartment>().eq(SysDepartment::getParentId, id)
        );
        if (childCount > 0) {
            throw new RuntimeException("该部门下有子部门，无法删除");
        }
        // 检查是否有员工
        Long userCount = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeptId, id)
        );
        if (userCount > 0) {
            throw new RuntimeException("该部门下有员工，无法删除");
        }
        departmentMapper.deleteById(id);
    }

    private DepartmentDTO toDTO(SysDepartment dept) {
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(dept.getId());
        dto.setName(dept.getName());
        dto.setParentId(dept.getParentId());
        dto.setLeaderId(dept.getLeaderId());
        dto.setSortOrder(dept.getSortOrder());
        // 查询负责人姓名
        if (dept.getLeaderId() != null) {
            SysUser leader = userMapper.selectById(dept.getLeaderId());
            if (leader != null) {
                dto.setLeaderName(leader.getDisplayName());
            }
        }
        return dto;
    }

    /**
     * 将扁平列表构建为树形结构，返回虚拟根节点
     */
    private DepartmentDTO buildTree(List<DepartmentDTO> dtoList) {
        Map<Long, DepartmentDTO> map = new LinkedHashMap<>();
        for (DepartmentDTO dto : dtoList) {
            map.put(dto.getId(), dto);
            dto.setChildren(new ArrayList<>());
        }
        DepartmentDTO root = new DepartmentDTO();
        root.setId(0L);
        root.setName("根");
        root.setChildren(new ArrayList<>());

        for (DepartmentDTO dto : dtoList) {
            if (dto.getParentId() == null) {
                root.getChildren().add(dto);
            } else {
                DepartmentDTO parent = map.get(dto.getParentId());
                if (parent != null) {
                    parent.getChildren().add(dto);
                } else {
                    // 父部门不存在，挂在根下
                    root.getChildren().add(dto);
                }
            }
        }
        return root;
    }
}
