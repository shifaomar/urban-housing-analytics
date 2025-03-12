package com.example.cis4900.spring.template.trends.models;

public class EmploymentDataDTO {
    private String ageGroup;
    private Long totalLaborForce;

    // Constructor
    public EmploymentDataDTO(String ageGroup, Long totalLaborForce) {
        this.ageGroup = ageGroup;
        this.totalLaborForce = totalLaborForce;
    }

    // Getters
    public String getAgeGroup() {
        return ageGroup;
    }

    public Long getTotalLaborForce() {
        return totalLaborForce;
    }

    // Setters
    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }

    public void setTotalLaborForce(Long totalLaborForce) {
        this.totalLaborForce = totalLaborForce;
    }
}
