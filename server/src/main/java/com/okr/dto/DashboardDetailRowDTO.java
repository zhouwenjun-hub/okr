package com.okr.dto;

import lombok.Data;

@Data
public class DashboardDetailRowDTO {
    private Long id;
    private String name;
    private String personnelType;
    private int fillCount;
    private int fillTotal;
    private int alignCount;
    private int alignTotal;
    private double avgUpdateDaysAgo;
    private int scoreCount;
    private int scoreTotal;
}
