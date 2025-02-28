package com.example.cis4900.spring.template.trends.models;
import jakarta.persistence.*;


@Entity
@Table(name = "housing_starts_and_completions")
@IdClass(HousingStartsAndCompletionsId.class)
public class HousingStartsAndCompletionsModel {
    
    @Id
    @Column(name = "\"year\"")
    private int year;
    
    @Id
    @Column(name = "\"Month\"")
    private int month;

    @Id
    @Column(name = "CMA")
    private String cma;

    @Column(name = "Singles_starts")
    private Integer singlesStarts; 

    @Column(name = "Semis_starts")
    private Integer semisStarts;

    @Column(name = "Row_starts")
    private Integer rowStarts;

    @Column(name = "Apt_other_starts")
    private Integer aptOtherStarts;

    @Column(name = "Total_starts")
    private Integer totalStarts;

    // Housing Completions Fields
    @Column(name = "Singles_complete")
    private Integer singlesComplete;

    @Column(name = "Semis_complete")
    private Integer semisComplete;

    @Column(name = "Row_complete")
    private Integer rowComplete;

    @Column(name = "Apt_other_complete")
    private Integer aptOtherComplete;

    @Column(name = "Total_complete")
    private Integer totalComplete;

    public HousingStartsAndCompletionsModel() {}

    public HousingStartsAndCompletionsModel(int year, int month, String cma, Integer singlesStarts, Integer semisStarts, Integer rowStarts, Integer aptOtherStarts, Integer totalStarts,
    Integer singlesComplete, Integer semisComplete, Integer rowComplete, Integer aptOtherComplete, Integer totalComplete) {
        this.year = year;
        this.month = month;
        this.cma = cma;
        this.singlesStarts = singlesStarts;
        this.semisStarts = semisStarts;
        this.rowStarts = rowStarts;
        this.aptOtherStarts = aptOtherStarts;
        this.totalStarts = totalStarts;
        this.singlesComplete = singlesComplete;
        this.semisComplete = semisComplete;
        this.rowComplete = rowComplete;
        this.aptOtherComplete = aptOtherComplete;
        this.totalComplete = totalComplete;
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

    public String getCma() {
        return cma;
    }

    public void setCma(String cma) {
        this.cma = cma;
    }

    public Integer getSinglesStarts() {
        return singlesStarts;
    }

    public void setSinglesStarts(Integer singlesStarts) {
        this.singlesStarts = singlesStarts;
    }

    public Integer getSemisStarts() {
        return semisStarts;
    }

    public void setSemisStarts(Integer semisStarts) {
        this.semisStarts = semisStarts;
    }

    public Integer getRowStarts() {
        return rowStarts;
    }

    public void setRowStarts(Integer rowStarts) {
        this.rowStarts = rowStarts;
    }

    public Integer getAptOtherStarts() {
        return aptOtherStarts;
    }

    public void setAptOtherStarts(Integer aptOtherStarts) {
        this.aptOtherStarts = aptOtherStarts;
    }

    public Integer getTotalStarts() {
        return totalStarts;
    }

    public void setTotalStarts(Integer totalStarts) {
        this.totalStarts = totalStarts;
    }

    public Integer getSinglesComplete() {
        return singlesComplete;
    }

    public void setSinglesComplete(Integer singlesComplete) {
        this.singlesComplete = singlesComplete;
    }

    public Integer getSemisComplete() {
        return semisComplete;
    }

    public void setSemisComplete(Integer semisComplete) {
        this.semisComplete = semisComplete;
    }

    public Integer getRowComplete() {
        return rowComplete;
    }

    public void setRowComplete(Integer rowComplete) {
        this.rowComplete = rowComplete;
    }

    public Integer getAptOtherComplete() {
        return aptOtherComplete;
    }

    public void setAptOtherComplete(Integer aptOtherComplete) {
        this.aptOtherComplete = aptOtherComplete;
    }

    public Integer getTotalComplete() {
        return totalComplete;
    }

    public void setTotalComplete(Integer totalComplete) {
        this.totalComplete = totalComplete;
    }




}
