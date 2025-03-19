package com.example.cis4900.spring.template.trends.dto.heatmap;

import java.util.List;

public class CmaHeatMapDto {
    private List<MonthlyEmploymentDataDto> employmentData;
    private List<MonthlyHousingDataDto> housingData;

    public CmaHeatMapDto(List<MonthlyEmploymentDataDto> employmentData, List<MonthlyHousingDataDto> housingData) {
        this.employmentData = employmentData;
        this.housingData = housingData;
    }

    public List<MonthlyEmploymentDataDto> getEmploymentData() {
        return employmentData;
    }

    public List<MonthlyHousingDataDto> getHousingData() {
        return housingData;
    }

    public void setEmploymentData(List<MonthlyEmploymentDataDto> employmentData) {
        this.employmentData = employmentData;
    }

    public void setHousingData(List<MonthlyHousingDataDto> housingData) {
        this.housingData = housingData;
    }
}
