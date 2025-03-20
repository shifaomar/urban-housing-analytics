package com.example.cis4900.spring.template.trends.dto.heatmap;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MonthlyEmploymentDataDto {
    private int year;
    private int month;
    private BigDecimal avgHourlyEarnings;

    // Modified constructor accepts a Double for avgHourlyEarnings
    public MonthlyEmploymentDataDto(int year, int month, Double avgHourlyEarnings) {
        this.year = year;
        this.month = month;
        this.avgHourlyEarnings = BigDecimal.valueOf(avgHourlyEarnings).setScale(2, RoundingMode.HALF_UP);

    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public BigDecimal getAvgHourlyEarnings() {
        return avgHourlyEarnings;
    }
}
