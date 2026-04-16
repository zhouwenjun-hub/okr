package com.okr.dto;

import lombok.Data;
import java.util.List;

@Data
public class DepartmentDTO {
    private Long id;
    private String name;
    private Long parentId;
    private Long leaderId;
    private String leaderName;
    private Integer sortOrder;
    private List<DepartmentDTO> children;
}
