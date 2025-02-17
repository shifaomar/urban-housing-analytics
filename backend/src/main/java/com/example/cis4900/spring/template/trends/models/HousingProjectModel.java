package com.example.cis4900.spring.template.trends.models;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "HousingProjects")
public class HousingProjectModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String city;
    private String projectType;
    private LocalDate startDate;
    private LocalDate completionDate;
    private Integer unitsCompleted;

    public HousingProjectModel() {   
    }

    public HousingProjectModel(String city, String projectType, LocalDate startDate, LocalDate completionDate, Integer unitsCompleted) {
        this.city = city;
        this.projectType = projectType;
        this.startDate = startDate;
        this.completionDate = completionDate;
        this.unitsCompleted = unitsCompleted;
    }

    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }

    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }

    public String getProjectType() {
        return projectType;
    }
    
    public void setProjectType(String projectType) {
        this.projectType = projectType;
    }

    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }
    
    public void setCompletionDate(LocalDate completionDate) {
        this.completionDate = completionDate;
    }

    public Integer getUnitsCompleted() {
        return unitsCompleted;
    }
    
    public void setUnitsCompleted(Integer unitsCompleted) {
        this.unitsCompleted = unitsCompleted;
    }
}