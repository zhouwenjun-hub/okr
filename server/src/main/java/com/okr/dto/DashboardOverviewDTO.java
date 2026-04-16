package com.okr.dto;

import lombok.Data;

@Data
public class DashboardOverviewDTO {
    private MetricValue fillRate;
    private MetricValue alignmentRate;
    private MetricValue updateRate;
    private MetricValue scoringRate;

    @Data
    public static class MetricValue {
        private double value;
        private double companyAvg;

        public MetricValue() {}

        public MetricValue(double value, double companyAvg) {
            this.value = value;
            this.companyAvg = companyAvg;
        }
    }
}
