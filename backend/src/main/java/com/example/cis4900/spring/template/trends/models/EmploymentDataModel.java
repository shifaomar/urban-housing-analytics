package com.example.cis4900.spring.template.trends.models;

import jakarta.persistence.*;

@Entity
@Table(name = "employment_data")
// @IdClass(EmploymentDataId.class) // If you have a composite PK
public class EmploymentDataModel {

    @Id
    @Column(name = "\"year\"")
    private int year;

    @Id
    @Column(name = "\"month\"")
    private int month;

    @Id
    @Column(name = "cma")
    private String cma;

    @Id
    @Column(name = "age_12")
    private String age12;

    @Column(name = "labour_force")
    private Integer labourForce;

    @Column(name = "employment")
    private Integer employment;

    @Column(name = "unemployment")
    private Integer unemployment;

    public EmploymentDataModel() {}

    // Constructor, Getters & Setters (you can copy/paste your existing pattern here)
    
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }

    public String getCma() { return cma; }
    public void setCma(String cma) { this.cma = cma; }

    public String getAge12() { return age12; }
    public void setAge12(String age12) { this.age12 = age12; }

    public Integer getLabourForce() { return labourForce; }
    public void setLabourForce(Integer labourForce) { this.labourForce = labourForce; }

    public Integer getEmployment() { return employment; }
    public void setEmployment(Integer employment) { this.employment = employment; }

    public Integer getUnemployment() { return unemployment; }
    public void setUnemployment(Integer unemployment) { this.unemployment = unemployment; }
}
