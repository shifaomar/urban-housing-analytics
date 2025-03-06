package com.example.cis4900.spring.template.trends.models;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "employment_data")
public class LabourMarketModel {

    @Id
    @Column(name = "rec_num")
    private Integer recNum; // Primary key representing the record number

    @Column(name = "survyear")
    private Integer surveyYear; // Survey year

    @Column(name = "survmnth")
    private Integer surveyMonth; // Survey month (1-12)

    @Column(name = "lfsstat")
    private Integer labourForceStatus; // Labour force status (1-4)

    @Column(name = "prov")
    private Integer provinceCode; // Province code (10-59)

    @Column(name = "cma")
    private Integer cma; // Census Metropolitan Area code (0-9)

    @Column(name = "age_12")
    private Integer age12; // Five-year age group (1-12)

    @Column(name = "age_6")
    private Integer age6; // Age in 2-3 year groups (1-6)

    @Column(name = "sex")
    private Integer sex; // Sex (1 = Male, 2 = Female)

    @Column(name = "marstat")
    private Integer maritalStatus; // Marital status (1-6)

    @Column(name = "educ")
    private Integer education; // Highest education level (0-6)

    @Column(name = "mjh")
    private Integer multipleJobHolder; // Single/multiple jobholder (1-2)

    @Column(name = "everwork")
    private Integer everWorked; // Has worked in the last year (1-3)

    @Column(name = "ftptlast")
    private Integer fullTimePartTime; // Full-time/part-time last job (1-2)

    @Column(name = "cowmain")
    private Integer classOfWorker; // Class of worker (1-7)

    @Column(name = "immig")
    private Integer immigrantStatus; // Immigrant status (1-3)

    @Column(name = "NAICS_21")
    private Integer naics21; // Industry code (1-21)

    @Column(name = "NOC_10")
    private Integer noc10; // Occupation code (1-10)

    @Column(name = "HRLYEARN")
    private BigDecimal hourlyEarnings; // Hourly wages

    @Column(name = "UNIONN")
    private Integer unionStatus; // Union status (1-3)

    @Column(name = "PERMTEMP")
    private Integer jobPermanency; // Job permanency (1-4)

    @Column(name = "FIRMSIZE")
    private Integer firmSize; // Firm size (1-4)

    @Column(name = "DURUNEMP")
    private Integer durationUnemployment; // Duration of unemployment (weeks)

    @Column(name = "FLOWUNEM")
    private Integer flowsIntoUnemployment; // Flows into unemployment (1-8)

    @Column(name = "SCHOOLN")
    private Integer studentStatus; // Student status (1-3)

    @Column(name = "EFAMTYPE")
    private Integer economicFamilyType; // Economic family type (1-18)

    @Column(name = "FINALWT")
    private BigDecimal finalWeight; // Weight for statistical adjustments

    // Default constructor required by JPA
    public LabourMarketModel() {}

    // Getters and Setters

    public Integer getRecNum() {
        return recNum;
    }

    public void setRecNum(Integer recNum) {
        this.recNum = recNum;
    }

    public Integer getSurveyYear() {
        return surveyYear;
    }

    public void setSurveyYear(Integer surveyYear) {
        this.surveyYear = surveyYear;
    }

    public Integer getSurveyMonth() {
        return surveyMonth;
    }

    public void setSurveyMonth(Integer surveyMonth) {
        this.surveyMonth = surveyMonth;
    }

    public Integer getLabourForceStatus() {
        return labourForceStatus;
    }

    public void setLabourForceStatus(Integer labourForceStatus) {
        this.labourForceStatus = labourForceStatus;
    }

    public Integer getProvinceCode() {
        return provinceCode;
    }

    public void setProvinceCode(Integer provinceCode) {
        this.provinceCode = provinceCode;
    }

    public Integer getCma() {
        return cma;
    }

    public void setCma(Integer cma) {
        this.cma = cma;
    }

    public Integer getAge12() {
        return age12;
    }

    public void setAge12(Integer age12) {
        this.age12 = age12;
    }

    public Integer getAge6() {
        return age6;
    }

    public void setAge6(Integer age6) {
        this.age6 = age6;
    }

    public Integer getSex() {
        return sex;
    }

    public void setSex(Integer sex) {
        this.sex = sex;
    }

    public Integer getMaritalStatus() {
        return maritalStatus;
    }

    public void setMaritalStatus(Integer maritalStatus) {
        this.maritalStatus = maritalStatus;
    }

    public Integer getEducation() {
        return education;
    }

    public void setEducation(Integer education) {
        this.education = education;
    }

    public Integer getMultipleJobHolder() {
        return multipleJobHolder;
    }

    public void setMultipleJobHolder(Integer multipleJobHolder) {
        this.multipleJobHolder = multipleJobHolder;
    }

    public Integer getEverWorked() {
        return everWorked;
    }

    public void setEverWorked(Integer everWorked) {
        this.everWorked = everWorked;
    }

    public Integer getFullTimePartTime() {
        return fullTimePartTime;
    }

    public void setFullTimePartTime(Integer fullTimePartTime) {
        this.fullTimePartTime = fullTimePartTime;
    }

    public Integer getClassOfWorker() {
        return classOfWorker;
    }

    public void setClassOfWorker(Integer classOfWorker) {
        this.classOfWorker = classOfWorker;
    }

    public Integer getImmigrantStatus() {
        return immigrantStatus;
    }

    public void setImmigrantStatus(Integer immigrantStatus) {
        this.immigrantStatus = immigrantStatus;
    }

    public Integer getNaics21() {
        return naics21;
    }

    public void setNaics21(Integer naics21) {
        this.naics21 = naics21;
    }

    public Integer getNoc10() {
        return noc10;
    }

    public void setNoc10(Integer noc10) {
        this.noc10 = noc10;
    }

    public BigDecimal getHourlyEarnings() {
        return hourlyEarnings;
    }

    public void setHourlyEarnings(BigDecimal hourlyEarnings) {
        this.hourlyEarnings = hourlyEarnings;
    }

    public Integer getUnionStatus() {
        return unionStatus;
    }

    public void setUnionStatus(Integer unionStatus) {
        this.unionStatus = unionStatus;
    }

    public Integer getJobPermanency() {
        return jobPermanency;
    }

    public void setJobPermanency(Integer jobPermanency) {
        this.jobPermanency = jobPermanency;
    }

    public Integer getFirmSize() {
        return firmSize;
    }

    public void setFirmSize(Integer firmSize) {
        this.firmSize = firmSize;
    }

    public Integer getDurationUnemployment() {
        return durationUnemployment;
    }

    public void setDurationUnemployment(Integer durationUnemployment) {
        this.durationUnemployment = durationUnemployment;
    }

    public Integer getFlowsIntoUnemployment() {
        return flowsIntoUnemployment;
    }

    public void setFlowsIntoUnemployment(Integer flowsIntoUnemployment) {
        this.flowsIntoUnemployment = flowsIntoUnemployment;
    }

    public Integer getStudentStatus() {
        return studentStatus;
    }

    public void setStudentStatus(Integer studentStatus) {
        this.studentStatus = studentStatus;
    }

    public Integer getEconomicFamilyType() {
        return economicFamilyType;
    }

    public void setEconomicFamilyType(Integer economicFamilyType) {
        this.economicFamilyType = economicFamilyType;
    }

    public BigDecimal getFinalWeight() {
        return finalWeight;
    }

    public void setFinalWeight(BigDecimal finalWeight) {
        this.finalWeight = finalWeight;
    }

    @Override
    public String toString() {
        return "LabourMarketModel{" +
                "recNum=" + recNum +
                ", surveyYear=" + surveyYear +
                ", surveyMonth=" + surveyMonth +
                ", labourForceStatus=" + labourForceStatus +
                ", provinceCode=" + provinceCode +
                ", cma=" + cma +
                ", age12=" + age12 +
                ", age6=" + age6 +
                ", sex=" + sex +
                ", maritalStatus=" + maritalStatus +
                ", education=" + education +
                ", multipleJobHolder=" + multipleJobHolder +
                ", everWorked=" + everWorked +
                ", fullTimePartTime=" + fullTimePartTime +
                ", classOfWorker=" + classOfWorker +
                ", immigrantStatus=" + immigrantStatus +
                ", naics21=" + naics21 +
                ", noc10=" + noc10 +
                ", hourlyEarnings=" + hourlyEarnings +
                ", unionStatus=" + unionStatus +
                ", jobPermanency=" + jobPermanency +
                ", firmSize=" + firmSize +
                ", durationUnemployment=" + durationUnemployment +
                ", flowsIntoUnemployment=" + flowsIntoUnemployment +
                ", studentStatus=" + studentStatus +
                ", economicFamilyType=" + economicFamilyType +
                ", finalWeight=" + finalWeight +
                '}';
    }
}
