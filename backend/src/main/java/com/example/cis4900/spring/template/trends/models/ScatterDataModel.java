package com.example.cis4900.spring.template.trends.models;

public class ScatterDataModel {
    private String city;
    private Integer apartmentStarts;
    private Double unemploymentRate;

    public ScatterDataModel(String city, Integer apartmentStarts, Double unemploymentRate) {
        this.city = city;
        this.apartmentStarts = apartmentStarts;
        this.unemploymentRate = unemploymentRate;
    }

    public String getCity() {
        return city;
    }

    public Integer getApartmentStarts() {
        return apartmentStarts;
    }

    public Double getUnemploymentRate() {
        return unemploymentRate;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setApartmentStarts(Integer apartmentStarts) {
        this.apartmentStarts = apartmentStarts;
    }

    public void setUnemploymentRate(Double unemploymentRate) {
        this.unemploymentRate = unemploymentRate;
    }
}
