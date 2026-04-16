package com.okr.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class AlignmentTreeNode {
    private UserDTO user;
    private List<ObjectiveNode> objectives;
    private List<AlignedObjective> leftData;

    @Data
    public static class ObjectiveNode {
        private Long id;
        private String title;
        private Integer progress;
        private BigDecimal weight;
        private BigDecimal score;
        private List<AlignedObjective> children;
    }

    @Data
    public static class AlignedObjective {
        private UserDTO user;
        private Long objectiveId;
        private String objectiveTitle;
        private Integer objectiveProgress;
        private List<AlignedObjective> children;
    }
}
