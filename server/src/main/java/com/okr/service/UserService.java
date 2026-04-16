package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.okr.dto.CreateUserRequest;
import com.okr.dto.PageResult;
import com.okr.dto.UpdateUserRequest;
import com.okr.dto.UserDTO;
import com.okr.entity.SysDepartment;
import com.okr.entity.SysUser;
import com.okr.mapper.SysDepartmentMapper;
import com.okr.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper sysUserMapper;
    private final SysDepartmentMapper departmentMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public List<UserDTO> getAllUsers() {
        List<SysUser> users = sysUserMapper.selectList(null);
        return users.stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getUserById(Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        return toUserDTO(user);
    }

    public List<UserDTO> getSubordinates(Long userId) {
        List<SysUser> subordinates = sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getSuperiorId, userId)
        );
        return subordinates.stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
    }

    public UserDTO getSuperior(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || user.getSuperiorId() == null) {
            return null;
        }
        SysUser superior = sysUserMapper.selectById(user.getSuperiorId());
        if (superior == null) {
            return null;
        }
        return toUserDTO(superior);
    }

    public UserDTO createUser(CreateUserRequest request) {
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setDisplayName(request.getDisplayName());
        user.setAvatar(request.getAvatar());
        user.setRole(request.getRole());
        user.setColor(request.getColor());
        user.setSuperiorId(request.getSuperiorId());
        user.setDeptId(request.getDeptId());
        user.setIsAdmin(false);
        sysUserMapper.insert(user);
        return toUserDTO(user);
    }

    public UserDTO updateUser(Long id, UpdateUserRequest request) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }
        if (request.getColor() != null) {
            user.setColor(request.getColor());
        }
        if (request.getSuperiorId() != null) {
            user.setSuperiorId(request.getSuperiorId());
        }
        if (request.getDeptId() != null) {
            user.setDeptId(request.getDeptId());
        }
        if (request.getClearDeptId() != null && request.getClearDeptId()) {
            sysUserMapper.update(null, new LambdaUpdateWrapper<SysUser>()
                    .eq(SysUser::getId, id)
                    .set(SysUser::getDeptId, null));
            return toUserDTO(sysUserMapper.selectById(id));
        }
        sysUserMapper.updateById(user);
        return toUserDTO(user);
    }

    public PageResult<UserDTO> getUndepartedUsers(int pageNum, int pageSize, String keyword) {
        Page<SysUser> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .isNull(SysUser::getDeptId);
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(SysUser::getDisplayName, keyword)
                    .or()
                    .like(SysUser::getUsername, keyword)
            );
        }
        Page<SysUser> result = sysUserMapper.selectPage(page, wrapper);
        List<UserDTO> list = result.getRecords().stream()
                .map(this::toUserDTO)
                .collect(Collectors.toList());
        return new PageResult<>(list, result.getTotal(), pageNum, pageSize);
    }

    public UserDTO toUserDTO(SysUser user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setDisplayName(user.getDisplayName());
        dto.setAvatar(user.getAvatar());
        dto.setRole(user.getRole());
        dto.setColor(user.getColor());
        dto.setSuperiorId(user.getSuperiorId());
        dto.setDeptId(user.getDeptId());
        dto.setIsAdmin(user.getIsAdmin());
        // 填充部门名称
        if (user.getDeptId() != null) {
            SysDepartment dept = departmentMapper.selectById(user.getDeptId());
            if (dept != null) {
                dto.setDeptName(dept.getName());
            }
        }
        return dto;
    }
}
