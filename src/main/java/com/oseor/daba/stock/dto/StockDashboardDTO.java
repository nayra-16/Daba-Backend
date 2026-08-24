package com.oseor.daba.stock.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockDashboardDTO {
    private Integer totalFinishedProducts;
    private Integer totalRawMaterials;
    private Integer lowStockCount;
    private Integer criticalAlertCount;
    private Integer totalAlerts;
    private Double totalStockValueEur;
    private Integer todayEntries;
    private Integer todayExits;
    private Double totalWeightKg;

    private List<CategoryDistribution> categoryDistribution;
    private List<TimeSeriesPoint> weeklyMovements;
    private List<TopProduct> topProducts;
    private List<AlertSummary> recentAlerts;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimeSeriesPoint {
        private String date;
        private Double entrees;
        private Double sorties;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryDistribution {
        private String name;
        private Integer value;
        private String color;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TopProduct {
        private String productName;
        private Integer quantity;
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AlertSummary {
        private String message;
        private String level;
        private String alertType;
    }
}
