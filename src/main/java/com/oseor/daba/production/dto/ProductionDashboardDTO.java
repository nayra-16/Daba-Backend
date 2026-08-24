package com.oseor.daba.production.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionDashboardDTO {
    private Integer receivedToday;
    private Integer waitingLots;
    private Integer inSlaughter;
    private Integer inCutting;
    private Integer inProcessing;
    private Integer inPackaging;
    private Integer inQualityCheck;
    private Integer finishedProducts;
    private Integer rejectedProducts;
    private Double dailyProductionKg;
    private Double monthlyProductionKg;
    private Double averageProductionTimeHours;

    private List<TimeSeriesPoint> dailyProduction;
    private List<TimeSeriesPoint> monthlyProduction;
    private List<DistributionPoint> productDistribution;
    private List<TimePerStep> averageTimePerStep;
    private List<TimeSeriesPoint> yieldRate;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimeSeriesPoint {
        private String date;
        private Double value;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DistributionPoint {
        private String name;
        private Double value;
        private String color;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimePerStep {
        private String step;
        private Double hours;
    }
}
