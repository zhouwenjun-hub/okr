package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.okr.dto.CreatePeriodRequest;
import com.okr.dto.PeriodDTO;
import com.okr.entity.OkrPeriod;
import com.okr.mapper.OkrPeriodMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeriodService {

    private final OkrPeriodMapper okrPeriodMapper;

    public List<PeriodDTO> getAllPeriods() {
        List<OkrPeriod> periods = okrPeriodMapper.selectList(null);
        return periods.stream()
                .map(PeriodService::toPeriodDTO)
                .collect(Collectors.toList());
    }

    public PeriodDTO getPeriodById(Long id) {
        OkrPeriod period = okrPeriodMapper.selectById(id);
        if (period == null) {
            throw new RuntimeException("周期不存在");
        }
        return toPeriodDTO(period);
    }

    public PeriodDTO createPeriod(CreatePeriodRequest request) {
        OkrPeriod period = new OkrPeriod();
        period.setName(request.getName());
        period.setStartDate(request.getStartDate());
        period.setEndDate(request.getEndDate());
        period.setStatus(1);
        okrPeriodMapper.insert(period);
        return toPeriodDTO(period);
    }

    public PeriodDTO updatePeriod(Long id, CreatePeriodRequest request) {
        OkrPeriod period = okrPeriodMapper.selectById(id);
        if (period == null) {
            throw new RuntimeException("周期不存在");
        }
        period.setName(request.getName());
        period.setStartDate(request.getStartDate());
        period.setEndDate(request.getEndDate());
        okrPeriodMapper.updateById(period);
        return toPeriodDTO(period);
    }

    public void archivePeriod(Long id) {
        OkrPeriod period = okrPeriodMapper.selectById(id);
        if (period == null) {
            throw new RuntimeException("周期不存在");
        }
        okrPeriodMapper.update(
                new LambdaUpdateWrapper<OkrPeriod>()
                        .eq(OkrPeriod::getId, id)
                        .set(OkrPeriod::getStatus, 0)
        );
    }

    public static PeriodDTO toPeriodDTO(OkrPeriod period) {
        PeriodDTO dto = new PeriodDTO();
        dto.setId(period.getId());
        dto.setName(period.getName());
        dto.setStartDate(period.getStartDate());
        dto.setEndDate(period.getEndDate());
        dto.setStatus(period.getStatus());
        return dto;
    }
}
