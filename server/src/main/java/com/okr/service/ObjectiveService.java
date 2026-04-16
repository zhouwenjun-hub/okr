package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.okr.dto.*;
import com.okr.entity.OkrKeyResult;
import com.okr.entity.OkrObjective;
import com.okr.entity.SysDepartment;
import com.okr.entity.SysUser;
import com.okr.mapper.OkrKeyResultMapper;
import com.okr.mapper.OkrObjectiveMapper;
import com.okr.mapper.SysDepartmentMapper;
import com.okr.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ObjectiveService {

    private final OkrObjectiveMapper okrObjectiveMapper;
    private final OkrKeyResultMapper okrKeyResultMapper;
    private final SysUserMapper sysUserMapper;
    private final SysDepartmentMapper departmentMapper;
    private final UserService userService;

    public List<ObjectiveDTO> getObjectivesByUserAndPeriod(Long userId, Long periodId) {
        List<OkrObjective> objectives = okrObjectiveMapper.selectList(
                new LambdaQueryWrapper<OkrObjective>()
                        .eq(OkrObjective::getUserId, userId)
                        .eq(OkrObjective::getPeriodId, periodId)
        );

        for (OkrObjective obj : objectives) {
            // Load key results
            List<OkrKeyResult> keyResults = okrKeyResultMapper.selectList(
                    new LambdaQueryWrapper<OkrKeyResult>()
                            .eq(OkrKeyResult::getObjectiveId, obj.getId())
            );
            obj.setKeyResults(keyResults);

            // Build alignedTo info
            if (obj.getSuperiorObjId() != null) {
                OkrObjective superiorObj = okrObjectiveMapper.selectById(obj.getSuperiorObjId());
                if (superiorObj != null) {
                    SysUser superiorUser = sysUserMapper.selectById(superiorObj.getUserId());
                    OkrObjective.AlignedToInfo info = new OkrObjective.AlignedToInfo();
                    info.setSuperiorObjId(obj.getSuperiorObjId());
                    info.setSuperiorName(superiorUser != null ? superiorUser.getDisplayName() : null);
                    info.setObjectiveTitle(superiorObj.getTitle());
                    obj.setAlignedTo(info);
                }
            }
        }

        return objectives.stream()
                .map(this::toObjectiveDTO)
                .collect(Collectors.toList());
    }

    public ObjectiveDTO createObjective(Long userId, CreateObjectiveRequest request) {
        OkrObjective objective = new OkrObjective();
        objective.setUserId(userId);
        objective.setPeriodId(request.getPeriodId());
        objective.setTitle(request.getTitle());
        objective.setProgress(0);
        objective.setSuperiorObjId(request.getSuperiorObjId());
        okrObjectiveMapper.insert(objective);
        return toObjectiveDTO(objective);
    }

    public ObjectiveDTO updateObjective(Long id, UpdateObjectiveRequest request, Long currentUserId) {
        checkOwnership(id, currentUserId);
        OkrObjective objective = okrObjectiveMapper.selectById(id);
        if (request.getTitle() != null) {
            objective.setTitle(request.getTitle());
        }
        if (request.getProgress() != null) {
            objective.setProgress(request.getProgress());
        }
        if (request.getWeight() != null) {
            objective.setWeight(request.getWeight());
        }
        if (request.getScore() != null) {
            objective.setScore(request.getScore());
        }
        if (request.getProgressLog() != null) {
            objective.setProgressLog(request.getProgressLog());
        }
        okrObjectiveMapper.updateById(objective);
        return toObjectiveDTO(objective);
    }

    public void deleteObjective(Long id, Long currentUserId) {
        checkOwnership(id, currentUserId);
        okrObjectiveMapper.deleteById(id);
    }

    public void setAlignment(Long objectiveId, Long superiorObjId, Long currentUserId) {
        checkOwnership(objectiveId, currentUserId);
        OkrObjective objective = okrObjectiveMapper.selectById(objectiveId);
        objective.setSuperiorObjId(superiorObjId);
        okrObjectiveMapper.updateById(objective);
    }

    public void removeAlignment(Long objectiveId, Long currentUserId) {
        checkOwnership(objectiveId, currentUserId);
        OkrObjective objective = okrObjectiveMapper.selectById(objectiveId);
        objective.setSuperiorObjId(null);
        okrObjectiveMapper.updateById(objective);
    }

    public AlignmentTreeNode getAlignmentTree(Long userId, Long periodId) {
        // Load the target user
        SysUser targetUser = sysUserMapper.selectById(userId);
        if (targetUser == null) {
            throw new RuntimeException("用户不存在");
        }

        // Step 1: Load root user's objectives (走 idx_objective_period_user 索引)
        List<OkrObjective> rootObjectives = okrObjectiveMapper.selectList(
                new LambdaQueryWrapper<OkrObjective>()
                        .eq(OkrObjective::getUserId, userId)
                        .eq(OkrObjective::getPeriodId, periodId)
        );

        List<Long> rootObjIds = rootObjectives.stream()
                .map(OkrObjective::getId).collect(Collectors.toList());

        if (rootObjIds.isEmpty()) {
            AlignmentTreeNode tree = new AlignmentTreeNode();
            tree.setUser(toUserDTO(targetUser, Collections.emptyMap()));
            tree.setObjectives(Collections.emptyList());
            tree.setLeftData(Collections.emptyList());
            return tree;
        }

        // Step 2: 一次性查出当前周期所有有对齐关系的目标（走 idx_objective_period_superior 索引）
        List<OkrObjective> alignedObjectives = okrObjectiveMapper.selectList(
                new LambdaQueryWrapper<OkrObjective>()
                        .eq(OkrObjective::getPeriodId, periodId)
                        .isNotNull(OkrObjective::getSuperiorObjId)
        );

        // Step 3: 从 root 目标出发，在内存中沿 superiorObjId 链找到所有关联目标
        Set<Long> relatedObjIds = new HashSet<>(rootObjIds);
        Map<Long, List<OkrObjective>> superiorToChildren = alignedObjectives.stream()
                .collect(Collectors.groupingBy(OkrObjective::getSuperiorObjId));

        List<Long> queue = new ArrayList<>(rootObjIds);
        List<OkrObjective> allRelatedObjectives = new ArrayList<>(rootObjectives);
        Set<Long> allUserIds = new HashSet<>();
        allUserIds.add(userId);

        while (!queue.isEmpty()) {
            List<Long> nextQueue = new ArrayList<>();
            for (Long objId : queue) {
                List<OkrObjective> children = superiorToChildren.getOrDefault(objId, Collections.emptyList());
                for (OkrObjective child : children) {
                    if (relatedObjIds.add(child.getId())) {
                        allRelatedObjectives.add(child);
                        allUserIds.add(child.getUserId());
                        nextQueue.add(child.getId());
                    }
                }
            }
            queue = nextQueue;
        }

        // Step 4: 批量加载所有涉及的用户（一次查询）
        Map<Long, SysUser> userMap;
        if (!allUserIds.isEmpty()) {
            List<SysUser> users = sysUserMapper.selectBatchIds(allUserIds);
            userMap = users.stream().collect(Collectors.toMap(SysUser::getId, u -> u));
        } else {
            userMap = new HashMap<>();
        }

        // Step 5: 批量加载所有涉及的部门（一次查询，消除 N+1）
        Set<Long> deptIds = userMap.values().stream()
                .filter(u -> u.getDeptId() != null)
                .map(SysUser::getDeptId)
                .collect(Collectors.toSet());

        Map<Long, String> deptNameMap = new HashMap<>();
        if (!deptIds.isEmpty()) {
            departmentMapper.selectBatchIds(deptIds).forEach(
                    d -> deptNameMap.put(d.getId(), d.getName()));
        }

        // Step 6: 预构建所有用户的 UserDTO（避免重复转换和重复查库）
        Map<Long, UserDTO> userDTOMap = new HashMap<>();
        for (Long uid : allUserIds) {
            SysUser u = userMap.get(uid);
            if (u != null) {
                userDTOMap.put(uid, toUserDTO(u, deptNameMap));
            }
        }

        // Step 7: Build child index from all related objectives
        Map<Long, List<OkrObjective>> childMap = allRelatedObjectives.stream()
                .filter(o -> o.getSuperiorObjId() != null)
                .collect(Collectors.groupingBy(OkrObjective::getSuperiorObjId));

        // Step 8: Build tree
        AlignmentTreeNode tree = new AlignmentTreeNode();
        tree.setUser(userDTOMap.get(userId));

        List<AlignmentTreeNode.ObjectiveNode> objectiveNodes = new ArrayList<>();
        List<AlignmentTreeNode.AlignedObjective> leftData = new ArrayList<>();

        for (OkrObjective obj : rootObjectives) {
            AlignmentTreeNode.ObjectiveNode node = buildObjectiveNode(obj, childMap, userDTOMap);
            objectiveNodes.add(node);

            List<AlignmentTreeNode.AlignedObjective> alignedFromOthers = findAlignedChildren(obj.getId(), childMap, userDTOMap, userId);
            if (!alignedFromOthers.isEmpty()) {
                leftData.addAll(alignedFromOthers);
            }
        }

        tree.setObjectives(objectiveNodes);
        tree.setLeftData(leftData);

        return tree;
    }

    /**
     * 直接从 SysUser 构建 UserDTO，使用预加载的部门名称 Map，避免 N+1 查询
     */
    private UserDTO toUserDTO(SysUser user, Map<Long, String> deptNameMap) {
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
        if (user.getDeptId() != null && deptNameMap != null) {
            dto.setDeptName(deptNameMap.get(user.getDeptId()));
        }
        return dto;
    }

    private AlignmentTreeNode.ObjectiveNode buildObjectiveNode(OkrObjective obj,
            Map<Long, List<OkrObjective>> childMap, Map<Long, UserDTO> userDTOMap) {
        AlignmentTreeNode.ObjectiveNode node = new AlignmentTreeNode.ObjectiveNode();
        node.setId(obj.getId());
        node.setTitle(obj.getTitle());
        node.setProgress(obj.getProgress());
        node.setWeight(obj.getWeight());
        node.setScore(obj.getScore());

        List<OkrObjective> children = childMap.getOrDefault(obj.getId(), Collections.emptyList());
        List<AlignmentTreeNode.AlignedObjective> alignedChildren = new ArrayList<>();
        for (OkrObjective child : children) {
            AlignmentTreeNode.AlignedObjective alignedChild = new AlignmentTreeNode.AlignedObjective();
            alignedChild.setUser(userDTOMap.get(child.getUserId()));
            alignedChild.setObjectiveId(child.getId());
            alignedChild.setObjectiveTitle(child.getTitle());
            alignedChild.setObjectiveProgress(child.getProgress());
            alignedChild.setChildren(findAlignedChildren(child.getId(), childMap, userDTOMap, child.getUserId()));
            alignedChildren.add(alignedChild);
        }
        node.setChildren(alignedChildren);

        return node;
    }

    private List<AlignmentTreeNode.AlignedObjective> findAlignedChildren(Long parentObjId,
            Map<Long, List<OkrObjective>> childMap, Map<Long, UserDTO> userDTOMap, Long excludeUserId) {
        List<AlignmentTreeNode.AlignedObjective> result = new ArrayList<>();
        List<OkrObjective> children = childMap.getOrDefault(parentObjId, Collections.emptyList());
        for (OkrObjective obj : children) {
            if (obj.getUserId().equals(excludeUserId)) continue;
            AlignmentTreeNode.AlignedObjective aligned = new AlignmentTreeNode.AlignedObjective();
            aligned.setUser(userDTOMap.get(obj.getUserId()));
            aligned.setObjectiveId(obj.getId());
            aligned.setObjectiveTitle(obj.getTitle());
            aligned.setObjectiveProgress(obj.getProgress());
            aligned.setChildren(findAlignedChildren(obj.getId(), childMap, userDTOMap, obj.getUserId()));
            result.add(aligned);
        }
        return result;
    }

    public ObjectiveDTO toObjectiveDTO(OkrObjective obj) {
        ObjectiveDTO dto = new ObjectiveDTO();
        dto.setId(obj.getId());
        dto.setUserId(obj.getUserId());
        dto.setPeriodId(obj.getPeriodId());
        dto.setTitle(obj.getTitle());
        dto.setProgress(obj.getProgress());
        dto.setWeight(obj.getWeight());
        dto.setScore(obj.getScore());
        dto.setProgressLog(obj.getProgressLog());
        dto.setSuperiorObjId(obj.getSuperiorObjId());

        if (obj.getKeyResults() != null) {
            dto.setKeyResults(obj.getKeyResults().stream()
                    .map(this::toKeyResultDTO)
                    .collect(Collectors.toList()));
        }

        if (obj.getAlignedTo() != null) {
            ObjectiveDTO.AlignedToInfo info = new ObjectiveDTO.AlignedToInfo();
            info.setSuperiorObjId(obj.getAlignedTo().getSuperiorObjId());
            info.setSuperiorName(obj.getAlignedTo().getSuperiorName());
            info.setObjectiveTitle(obj.getAlignedTo().getObjectiveTitle());
            dto.setAlignedTo(info);
        }

        return dto;
    }

    public KeyResultDTO toKeyResultDTO(OkrKeyResult kr) {
        KeyResultDTO dto = new KeyResultDTO();
        dto.setId(kr.getId());
        dto.setObjectiveId(kr.getObjectiveId());
        dto.setTitle(kr.getTitle());
        dto.setProgress(kr.getProgress());
        dto.setWeight(kr.getWeight());
        dto.setScore(kr.getScore());
        return dto;
    }

    public void checkOwnership(Long objectiveId, Long currentUserId) {
        OkrObjective obj = okrObjectiveMapper.selectById(objectiveId);
        if (obj == null) {
            throw new RuntimeException("目标不存在");
        }
        if (!obj.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("无权操作此目标");
        }
    }
}
