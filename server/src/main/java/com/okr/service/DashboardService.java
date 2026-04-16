package com.okr.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.okr.dto.*;
import com.okr.entity.OkrObjective;
import com.okr.entity.SysDepartment;
import com.okr.entity.SysUser;
import com.okr.mapper.OkrObjectiveMapper;
import com.okr.mapper.SysDepartmentMapper;
import com.okr.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final OkrObjectiveMapper objectiveMapper;
    private final SysUserMapper userMapper;
    private final SysDepartmentMapper departmentMapper;

    /**
     * 获取看板概览：填写率、对齐率、进度更新率、打分率
     */
    public DashboardOverviewDTO getOverview(Long periodId, Long deptId, String personnelType) {
        List<SysUser> users = getFilteredUsers(deptId, personnelType);
        long totalUsers = users.size();
        if (totalUsers == 0) {
            return buildEmptyOverview();
        }

        List<Long> userIds = users.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> objectives = getObjectivesInPeriod(periodId, userIds);

        // 公司全域统计
        List<SysUser> allUsers = userMapper.selectList(null);
        List<Long> allUserIds = allUsers.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> allObjectives = getObjectivesInPeriod(periodId, allUserIds);

        return buildOverview(objectives, totalUsers, allObjectives, allUsers.size());
    }

    /**
     * 获取关注事项
     */
    public List<DashboardAttentionItemDTO> getAttentionItems(Long periodId) {
        List<DashboardAttentionItemDTO> items = new ArrayList<>();
        long idSeq = 1;

        // 1. 未填写 OKR 的员工
        List<SysUser> allUsers = userMapper.selectList(null);
        List<Long> allUserIds = allUsers.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> allObjectives = getObjectivesInPeriod(periodId, allUserIds);
        Set<Long> usersWithOkr = allObjectives.stream().map(OkrObjective::getUserId).collect(Collectors.toSet());
        List<String> noOkrNames = allUsers.stream()
                .filter(u -> !usersWithOkr.contains(u.getId()))
                .map(SysUser::getDisplayName)
                .collect(Collectors.toList());
        if (!noOkrNames.isEmpty()) {
            String names = noOkrNames.size() > 3
                    ? String.join("、", noOkrNames.subList(0, 3)) + " 等"
                    : String.join("、", noOkrNames);
            items.add(new DashboardAttentionItemDTO(idSeq++, "no_okr",
                    noOkrNames.size() + " 名员工尚未填写 OKR",
                    "以下员工在当前周期尚未创建任何目标：" + names,
                    "建议及时跟进，提醒填写"));
        }

        // 2. 未对齐的目标
        long noAlignCount = allObjectives.stream()
                .filter(o -> o.getSuperiorObjId() == null)
                .count();
        if (noAlignCount > 0) {
            items.add(new DashboardAttentionItemDTO(idSeq++, "no_alignment",
                    noAlignCount + " 个目标未对齐上级目标",
                    "当前周期有 " + noAlignCount + " 个目标未设置对齐关系",
                    "建议检查并补充对齐关系，确保上下一致"));
        }

        // 3. 超过7天未更新进度
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minus(7, ChronoUnit.DAYS);
        long staleCount = allObjectives.stream()
                .filter(o -> o.getUpdatedAt() != null && o.getUpdatedAt().isBefore(sevenDaysAgo))
                .count();
        if (staleCount > 0) {
            items.add(new DashboardAttentionItemDTO(idSeq++, "stale_progress",
                    staleCount + " 个目标超过 7 天未更新进度",
                    "当前周期有 " + staleCount + " 个目标进度停滞超过一周",
                    "建议提醒负责人更新进度"));
        }

        // 4. 进度低于30%
        long lowProgressCount = allObjectives.stream()
                .filter(o -> o.getProgress() != null && o.getProgress() < 30)
                .count();
        if (lowProgressCount > 0) {
            items.add(new DashboardAttentionItemDTO(idSeq++, "low_progress",
                    lowProgressCount + " 个目标进度低于 30%",
                    "当前周期有 " + lowProgressCount + " 个目标进度低于 30%，存在延期风险",
                    "建议关注并协助推进"));
        }

        return items;
    }

    /**
     * 获取数据分布
     */
    public DashboardDistributionDTO getDistribution(Long periodId, Long deptId) {
        List<SysUser> users = deptId != null
                ? getFilteredUsers(deptId, null)
                : userMapper.selectList(null);
        List<Long> userIds = users.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> objectives = getObjectivesInPeriod(periodId, userIds);

        DashboardDistributionDTO dto = new DashboardDistributionDTO();

        // Objective 数量分布：按人统计目标数，分桶
        dto.setObjectiveCount(buildObjectiveCountDistribution(objectives, users));

        // Objective 状态分布
        dto.setObjectiveStatus(buildStatusDistribution(objectives));

        // Objective 进度分布
        dto.setObjectiveProgress(buildProgressDistribution(objectives));

        // Objective 打分分布
        dto.setObjectiveScore(buildScoreDistribution(objectives));

        return dto;
    }

    /**
     * 获取数据详情
     */
    public PageResult<DashboardDetailRowDTO> getDetails(Long periodId, Long deptId,
            String personnelType, String tab, String keyword, int pageNum, int pageSize) {
        List<DashboardDetailRowDTO> rows;

        if ("person".equals(tab)) {
            rows = buildPersonDetails(periodId, deptId, personnelType, keyword);
        } else {
            rows = buildDeptDetails(periodId, tab);
        }

        // 分页
        int total = rows.size();
        int fromIndex = (pageNum - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<DashboardDetailRowDTO> paged = fromIndex < total
                ? rows.subList(fromIndex, toIndex)
                : Collections.emptyList();

        return new PageResult<>(paged, total, pageNum, pageSize);
    }

    // ============ 私有方法 ============

    private List<SysUser> getFilteredUsers(Long deptId, String personnelType) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (deptId != null) {
            wrapper.eq(SysUser::getDeptId, deptId);
        }
        if ("leader".equals(personnelType)) {
            wrapper.isNotNull(SysUser::getSuperiorId).ne(SysUser::getSuperiorId, 0);
        }
        List<SysUser> users = userMapper.selectList(wrapper);

        if ("leader".equals(personnelType)) {
            // 有下属的为管理者
            Set<Long> leaderIds = new HashSet<>();
            for (SysUser u : userMapper.selectList(null)) {
                if (u.getSuperiorId() != null) {
                    leaderIds.add(u.getSuperiorId());
                }
            }
            return users.stream().filter(u -> leaderIds.contains(u.getId())).collect(Collectors.toList());
        } else if ("employee".equals(personnelType)) {
            Set<Long> leaderIds = new HashSet<>();
            for (SysUser u : userMapper.selectList(null)) {
                if (u.getSuperiorId() != null) {
                    leaderIds.add(u.getSuperiorId());
                }
            }
            return users.stream().filter(u -> !leaderIds.contains(u.getId())).collect(Collectors.toList());
        }

        return users;
    }

    private List<OkrObjective> getObjectivesInPeriod(Long periodId, List<Long> userIds) {
        if (userIds.isEmpty()) return Collections.emptyList();
        return objectiveMapper.selectList(
                new LambdaQueryWrapper<OkrObjective>()
                        .eq(OkrObjective::getPeriodId, periodId)
                        .in(OkrObjective::getUserId, userIds)
        );
    }

    private DashboardOverviewDTO buildEmptyOverview() {
        DashboardOverviewDTO dto = new DashboardOverviewDTO();
        dto.setFillRate(new DashboardOverviewDTO.MetricValue(0, 0));
        dto.setAlignmentRate(new DashboardOverviewDTO.MetricValue(0, 0));
        dto.setUpdateRate(new DashboardOverviewDTO.MetricValue(0, 0));
        dto.setScoringRate(new DashboardOverviewDTO.MetricValue(0, 0));
        return dto;
    }

    private DashboardOverviewDTO buildOverview(List<OkrObjective> objectives, long totalUsers,
            List<OkrObjective> allObjectives, long allTotalUsers) {
        DashboardOverviewDTO dto = new DashboardOverviewDTO();

        // 填写率
        long fillCount = objectives.stream().map(OkrObjective::getUserId).distinct().count();
        long allFillCount = allObjectives.stream().map(OkrObjective::getUserId).distinct().count();
        dto.setFillRate(new DashboardOverviewDTO.MetricValue(
                totalUsers > 0 ? round1(fillCount * 100.0 / totalUsers) : 0,
                allTotalUsers > 0 ? round1(allFillCount * 100.0 / allTotalUsers) : 0));

        // 对齐率
        long alignCount = objectives.stream().filter(o -> o.getSuperiorObjId() != null).count();
        long allAlignCount = allObjectives.stream().filter(o -> o.getSuperiorObjId() != null).count();
        dto.setAlignmentRate(new DashboardOverviewDTO.MetricValue(
                !objectives.isEmpty() ? round1(alignCount * 100.0 / objectives.size()) : 0,
                !allObjectives.isEmpty() ? round1(allAlignCount * 100.0 / allObjectives.size()) : 0));

        // 近7天更新率
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minus(7, ChronoUnit.DAYS);
        long updateCount = objectives.stream()
                .filter(o -> o.getUpdatedAt() != null && !o.getUpdatedAt().isBefore(sevenDaysAgo))
                .count();
        long allUpdateCount = allObjectives.stream()
                .filter(o -> o.getUpdatedAt() != null && !o.getUpdatedAt().isBefore(sevenDaysAgo))
                .count();
        dto.setUpdateRate(new DashboardOverviewDTO.MetricValue(
                !objectives.isEmpty() ? round1(updateCount * 100.0 / objectives.size()) : 0,
                !allObjectives.isEmpty() ? round1(allUpdateCount * 100.0 / allObjectives.size()) : 0));

        // 打分率
        long scoreCount = objectives.stream()
                .filter(o -> o.getScore() != null && o.getScore().doubleValue() > 0)
                .count();
        long allScoreCount = allObjectives.stream()
                .filter(o -> o.getScore() != null && o.getScore().doubleValue() > 0)
                .count();
        dto.setScoringRate(new DashboardOverviewDTO.MetricValue(
                !objectives.isEmpty() ? round1(scoreCount * 100.0 / objectives.size()) : 0,
                !allObjectives.isEmpty() ? round1(allScoreCount * 100.0 / allObjectives.size()) : 0));

        return dto;
    }

    private DashboardDistributionDTO.ChartData buildObjectiveCountDistribution(
            List<OkrObjective> objectives, List<SysUser> users) {
        // 按用户统计目标数量
        Map<Long, Long> userObjCount = objectives.stream()
                .collect(Collectors.groupingBy(OkrObjective::getUserId, Collectors.counting()));

        // 分桶：0, 1, 2, 3, 4, 5+
        int[] buckets = new int[6]; // 0, 1, 2, 3, 4, 5+
        for (SysUser user : users) {
            long count = userObjCount.getOrDefault(user.getId(), 0L);
            if (count >= 5) buckets[5]++;
            else buckets[(int) count]++;
        }

        return new DashboardDistributionDTO.ChartData(
                Arrays.asList("0", "1", "2", "3", "4", "5+"),
                Arrays.asList(buckets[0], buckets[1], buckets[2], buckets[3], buckets[4], buckets[5])
        );
    }

    private DashboardDistributionDTO.ChartData buildStatusDistribution(List<OkrObjective> objectives) {
        int delayed = 0, atRisk = 0, normal = 0, completed = 0;
        for (OkrObjective obj : objectives) {
            int p = obj.getProgress() != null ? obj.getProgress() : 0;
            if (p >= 90) completed++;
            else if (p >= 60) normal++;
            else if (p >= 30) atRisk++;
            else delayed++;
        }
        return new DashboardDistributionDTO.ChartData(
                Arrays.asList("已延期", "有风险", "正常", "已完成"),
                Arrays.asList(delayed, atRisk, normal, completed),
                Arrays.asList("#f5222d", "#fa8c16", "#3370ff", "#52c41a")
        );
    }

    private DashboardDistributionDTO.ChartData buildProgressDistribution(List<OkrObjective> objectives) {
        int[] buckets = new int[5]; // 0%, 0-30%, 30-60%, 60-90%, 90%+
        for (OkrObjective obj : objectives) {
            int p = obj.getProgress() != null ? obj.getProgress() : 0;
            if (p == 0) buckets[0]++;
            else if (p < 30) buckets[1]++;
            else if (p < 60) buckets[2]++;
            else if (p < 90) buckets[3]++;
            else buckets[4]++;
        }
        return new DashboardDistributionDTO.ChartData(
                Arrays.asList("0%", "0-30%", "30-60%", "60-90%", "90%+"),
                Arrays.asList(buckets[0], buckets[1], buckets[2], buckets[3], buckets[4])
        );
    }

    private DashboardDistributionDTO.ChartData buildScoreDistribution(List<OkrObjective> objectives) {
        int[] buckets = new int[5]; // 0.0, 0.0-0.3, 0.3-0.6, 0.6-0.9, 0.9+
        for (OkrObjective obj : objectives) {
            double s = obj.getScore() != null ? obj.getScore().doubleValue() : 0;
            if (s == 0) buckets[0]++;
            else if (s < 0.3) buckets[1]++;
            else if (s < 0.6) buckets[2]++;
            else if (s < 0.9) buckets[3]++;
            else buckets[4]++;
        }
        return new DashboardDistributionDTO.ChartData(
                Arrays.asList("0.0", "0.0-0.3", "0.3-0.6", "0.6-0.9", "0.9+"),
                Arrays.asList(buckets[0], buckets[1], buckets[2], buckets[3], buckets[4])
        );
    }

    private List<DashboardDetailRowDTO> buildPersonDetails(Long periodId, Long deptId,
            String personnelType, String keyword) {
        List<SysUser> users = getFilteredUsers(deptId, personnelType);
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            users = users.stream()
                    .filter(u -> u.getDisplayName().toLowerCase().contains(kw)
                            || u.getUsername().toLowerCase().contains(kw))
                    .collect(Collectors.toList());
        }

        List<Long> userIds = users.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> objectives = getObjectivesInPeriod(periodId, userIds);
        Map<Long, List<OkrObjective>> objsByUser = objectives.stream()
                .collect(Collectors.groupingBy(OkrObjective::getUserId));

        // 判断管理者
        Set<Long> leaderIds = new HashSet<>();
        for (SysUser u : userMapper.selectList(null)) {
            if (u.getSuperiorId() != null) leaderIds.add(u.getSuperiorId());
        }

        List<DashboardDetailRowDTO> rows = new ArrayList<>();
        for (SysUser user : users) {
            DashboardDetailRowDTO row = new DashboardDetailRowDTO();
            row.setId(user.getId());
            row.setName(user.getDisplayName());
            row.setPersonnelType(leaderIds.contains(user.getId()) ? "管理者" : "普通员工");

            List<OkrObjective> userObjs = objsByUser.getOrDefault(user.getId(), Collections.emptyList());
            row.setFillCount((int) userObjs.stream().map(OkrObjective::getId).distinct().count());
            row.setFillTotal(1); // 每人应填写1个以上
            row.setFillTotal(userObjs.isEmpty() ? 1 : 1); // 填写了就为1
            row.setFillCount(userObjs.isEmpty() ? 0 : 1);

            row.setAlignCount((int) userObjs.stream().filter(o -> o.getSuperiorObjId() != null).count());
            row.setAlignTotal(userObjs.size());

            double avgDays = userObjs.stream()
                    .filter(o -> o.getUpdatedAt() != null)
                    .mapToLong(o -> ChronoUnit.DAYS.between(o.getUpdatedAt(), LocalDateTime.now()))
                    .average().orElse(0);
            row.setAvgUpdateDaysAgo(Math.round(avgDays * 10.0) / 10.0);

            row.setScoreCount((int) userObjs.stream()
                    .filter(o -> o.getScore() != null && o.getScore().doubleValue() > 0).count());
            row.setScoreTotal(userObjs.size());

            rows.add(row);
        }
        return rows;
    }

    private List<DashboardDetailRowDTO> buildDeptDetails(Long periodId, String tab) {
        List<SysDepartment> departments = departmentMapper.selectList(null);

        // 获取所有用户的目标
        List<SysUser> allUsers = userMapper.selectList(null);
        List<Long> allUserIds = allUsers.stream().map(SysUser::getId).collect(Collectors.toList());
        List<OkrObjective> allObjectives = getObjectivesInPeriod(periodId, allUserIds);
        Map<Long, List<OkrObjective>> objsByUser = allObjectives.stream()
                .collect(Collectors.groupingBy(OkrObjective::getUserId));

        // 按部门分组用户
        Map<Long, List<SysUser>> usersByDept = allUsers.stream()
                .filter(u -> u.getDeptId() != null)
                .collect(Collectors.groupingBy(SysUser::getDeptId));

        List<DashboardDetailRowDTO> rows = new ArrayList<>();
        for (SysDepartment dept : departments) {
            List<SysUser> deptUsers = usersByDept.getOrDefault(dept.getId(), Collections.emptyList());
            List<OkrObjective> deptObjs = deptUsers.stream()
                    .flatMap(u -> objsByUser.getOrDefault(u.getId(), Collections.emptyList()).stream())
                    .collect(Collectors.toList());

            DashboardDetailRowDTO row = new DashboardDetailRowDTO();
            row.setId(dept.getId());
            row.setName(dept.getName());
            row.setPersonnelType("-");

            long fillCount = deptUsers.stream()
                    .filter(u -> !objsByUser.getOrDefault(u.getId(), Collections.emptyList()).isEmpty())
                    .count();
            row.setFillCount((int) fillCount);
            row.setFillTotal(deptUsers.size());

            row.setAlignCount((int) deptObjs.stream().filter(o -> o.getSuperiorObjId() != null).count());
            row.setAlignTotal(deptObjs.size());

            double avgDays = deptObjs.stream()
                    .filter(o -> o.getUpdatedAt() != null)
                    .mapToLong(o -> ChronoUnit.DAYS.between(o.getUpdatedAt(), LocalDateTime.now()))
                    .average().orElse(0);
            row.setAvgUpdateDaysAgo(Math.round(avgDays * 10.0) / 10.0);

            row.setScoreCount((int) deptObjs.stream()
                    .filter(o -> o.getScore() != null && o.getScore().doubleValue() > 0).count());
            row.setScoreTotal(deptObjs.size());

            rows.add(row);
        }
        return rows;
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
