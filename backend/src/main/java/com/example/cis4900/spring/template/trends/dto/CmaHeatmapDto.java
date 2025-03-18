package com.example.cis4900.spring.template.trends.dto;

import java.math.BigDecimal;
import java.util.List;

public class CmaHeatmapDto {

    private List<MonthlyEmploymentData> employmentData;
    private List<MonthlyHousingData> housingData;

    public CmaHeatmapDto(List<MonthlyEmploymentData> employmentData, List<MonthlyHousingData> housingData) {
        this.employmentData = employmentData;
        this.housingData = housingData;
    }

    public static class MonthlyEmploymentData {
        private int year;
        private int month;
        private BigDecimal avgHourlyEarnings;

        public MonthlyEmploymentData(int year, int month, BigDecimal avgHourlyEarnings) {
            this.year = year;
            this.month = month;
            this.avgHourlyEarnings = avgHourlyEarnings;
        }

        public int getYear() { return year; }
        public int getMonth() { return month; }
        public BigDecimal getAvgHourlyEarnings() { return avgHourlyEarnings; }
    }

    public static class MonthlyHousingData {
        private int year;
        private int month;
        private int totalCompletions;

        public MonthlyHousingData(int year, int month, int totalCompletions) {
            this.year = year;
            this.month = month;
            this.totalCompletions = totalCompletions;
        }

        public int getYear() { return year; }
        public int getMonth() { return month; }
        public int getTotalCompletions() { return totalCompletions; }
    }
}
