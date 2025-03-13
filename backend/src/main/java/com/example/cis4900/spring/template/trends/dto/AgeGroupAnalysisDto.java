package com.example.cis4900.spring.template.trends.dto;

import java.util.Map;
import java.util.List;

public class AgeGroupAnalysisDto {

    // Aggregated labour data: key = age group, value = count of records
    private Map<Integer, Long> labourData;

    // Housing data can be structured as needed; here, we use a list of monthly records.
    private List<MonthlyHousingData> housingData;

    // Constructors
    public AgeGroupAnalysisDto() {}

    public AgeGroupAnalysisDto(Map<Integer, Long> labourData, List<MonthlyHousingData> housingData) {
        this.labourData = labourData;
        this.housingData = housingData;
    }

    // Getters and Setters
    public Map<Integer, Long> getLabourData() {
        return labourData;
    }

    public void setLabourData(Map<Integer, Long> labourData) {
        this.labourData = labourData;
    }

    public List<MonthlyHousingData> getHousingData() {
        return housingData;
    }

    public void setHousingData(List<MonthlyHousingData> housingData) {
        this.housingData = housingData;
    }

    // Define a nested DTO (or create it as a separate class) for monthly housing data.
    public static class MonthlyHousingData {
        private int year;
        private int month;
        private Integer completions;

        public MonthlyHousingData() {}

        public MonthlyHousingData(int year, int month, Integer completions) {
            this.year = year;
            this.month = month;
            this.completions = completions;
        }

        public int getYear() {
            return year;
        }

        public void setYear(int year) {
            this.year = year;
        }

        public int getMonth() {
            return month;
        }

        public void setMonth(int month) {
            this.month = month;
        }

        public Integer getCompletions() {
            return completions;
        }

        public void setCompletions(Integer completions) {
            this.completions = completions;
        }
    }
}
