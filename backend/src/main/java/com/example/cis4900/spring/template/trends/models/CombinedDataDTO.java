package com.example.cis4900.spring.template.trends.models;

import java.util.List;

public class CombinedDataDTO {

    private List<EmploymentDataDTO> employmentData;
    private List<HousingStartsAndCompletionsModel> housingCompletions;

    // Constructor
    public CombinedDataDTO(List<EmploymentDataDTO> employmentData, List<HousingStartsAndCompletionsModel> housingCompletions) {
        this.employmentData = employmentData;
        this.housingCompletions = housingCompletions;
    }

    // Getters and Setters
    public List<EmploymentDataDTO> getEmploymentData() {
        return employmentData;
    }

    public void setEmploymentData(List<EmploymentDataDTO> employmentData) {
        this.employmentData = employmentData;
    }

    public List<HousingStartsAndCompletionsModel> getHousingCompletions() {
        return housingCompletions;
    }

    public void setHousingCompletions(List<HousingStartsAndCompletionsModel> housingCompletions) {
        this.housingCompletions = housingCompletions;
    }
}
