package com.okr.dto;

import lombok.Data;

@Data
public class DashboardAttentionItemDTO {
    private Long id;
    private String type;
    private String title;
    private String description;
    private String suggestion;
    private boolean dismissed;

    public DashboardAttentionItemDTO() {}

    public DashboardAttentionItemDTO(Long id, String type, String title, String description, String suggestion) {
        this.id = id;
        this.type = type;
        this.title = title;
        this.description = description;
        this.suggestion = suggestion;
        this.dismissed = false;
    }
}
