package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.okr.dto.CreateKeyResultRequest;
import com.okr.dto.KeyResultDTO;
import com.okr.dto.UpdateKeyResultRequest;
import com.okr.entity.OkrKeyResult;
import com.okr.entity.OkrObjective;
import com.okr.mapper.OkrKeyResultMapper;
import com.okr.mapper.OkrObjectiveMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KeyResultService {

    private final OkrKeyResultMapper okrKeyResultMapper;
    private final OkrObjectiveMapper okrObjectiveMapper;

    public List<KeyResultDTO> getKeyResultsByObjective(Long objectiveId) {
        List<OkrKeyResult> keyResults = okrKeyResultMapper.selectList(
                new LambdaQueryWrapper<OkrKeyResult>()
                        .eq(OkrKeyResult::getObjectiveId, objectiveId)
        );
        return keyResults.stream()
                .map(this::toKeyResultDTO)
                .collect(Collectors.toList());
    }

    public KeyResultDTO createKeyResult(Long objectiveId, CreateKeyResultRequest request, Long currentUserId) {
        checkObjectiveOwnership(objectiveId, currentUserId);

        OkrKeyResult kr = new OkrKeyResult();
        kr.setObjectiveId(objectiveId);
        kr.setTitle(request.getTitle());
        kr.setProgress(0);
        kr.setWeight(request.getWeight());
        okrKeyResultMapper.insert(kr);
        return toKeyResultDTO(kr);
    }

    public KeyResultDTO updateKeyResult(Long id, UpdateKeyResultRequest request, Long currentUserId) {
        OkrKeyResult kr = okrKeyResultMapper.selectById(id);
        if (kr == null) {
            throw new RuntimeException("关键结果不存在");
        }
        checkObjectiveOwnership(kr.getObjectiveId(), currentUserId);

        if (request.getTitle() != null) {
            kr.setTitle(request.getTitle());
        }
        if (request.getProgress() != null) {
            kr.setProgress(request.getProgress());
        }
        if (request.getWeight() != null) {
            kr.setWeight(request.getWeight());
        }
        if (request.getScore() != null) {
            kr.setScore(request.getScore());
        }
        okrKeyResultMapper.updateById(kr);
        return toKeyResultDTO(kr);
    }

    public void deleteKeyResult(Long id, Long currentUserId) {
        OkrKeyResult kr = okrKeyResultMapper.selectById(id);
        if (kr == null) {
            throw new RuntimeException("关键结果不存在");
        }
        checkObjectiveOwnership(kr.getObjectiveId(), currentUserId);
        okrKeyResultMapper.deleteById(id);
    }

    private void checkObjectiveOwnership(Long objectiveId, Long currentUserId) {
        OkrObjective obj = okrObjectiveMapper.selectById(objectiveId);
        if (obj == null) {
            throw new RuntimeException("目标不存在");
        }
        if (!obj.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("无权操作此目标下的关键结果");
        }
    }

    private KeyResultDTO toKeyResultDTO(OkrKeyResult kr) {
        KeyResultDTO dto = new KeyResultDTO();
        dto.setId(kr.getId());
        dto.setObjectiveId(kr.getObjectiveId());
        dto.setTitle(kr.getTitle());
        dto.setProgress(kr.getProgress());
        dto.setWeight(kr.getWeight());
        dto.setScore(kr.getScore());
        return dto;
    }
}
