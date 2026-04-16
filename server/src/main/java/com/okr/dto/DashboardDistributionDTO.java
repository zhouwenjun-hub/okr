package com.okr.dto;

import lombok.Data;

import java.util.List;

@Data
public class DashboardDistributionDTO {
    private ChartData objectiveCount;
    private ChartData objectiveStatus;
    private ChartData objectiveProgress;
    private ChartData objectiveScore;

    @Data
    public static class ChartData {
        private List<String> labels;
        private List<Integer> values;
        private List<String> colors;

        public ChartData() {}

        public ChartData(List<String> labels, List<Integer> values) {
            this.labels = labels;
            this.values = values;
        }

        public ChartData(List<String> labels, List<Integer> values, List<String> colors) {
            this.labels = labels;
            this.values = values;
            this.colors = colors;
        }
    }
}
