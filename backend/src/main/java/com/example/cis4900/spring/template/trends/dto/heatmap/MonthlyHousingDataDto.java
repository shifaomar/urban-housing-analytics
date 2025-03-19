package com.example.cis4900.spring.template.trends.dto.heatmap;

public class MonthlyHousingDataDto {
    private int year;
    private int month;
    private Long totalCompletions;

    public MonthlyHousingDataDto(int year, int month, Long totalCompletions) {
        this.year = year;
        this.month = month;
        this.totalCompletions = totalCompletions;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public Long getTotalCompletions() {
        return totalCompletions;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public void setTotalCompletions(Long totalCompletions) {
        this.totalCompletions = totalCompletions;
    }
}
