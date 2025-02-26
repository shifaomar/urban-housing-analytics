package com.example.cis4900.spring.template.trends.models;

import java.io.Serializable;
import java.util.Objects;


public class HousingStartsAndCompletionsId implements Serializable{
    private int year;
    private int month;
    private String cma;

    public HousingStartsAndCompletionsId() {}
    
    public HousingStartsAndCompletionsId(int year, int month, String cma) {
        this.year = year;
        this.month = month;
        this.cma = cma;
    }

    @Override
    public boolean equals(Object object) 
    {
        if(this == object)
        {
            return true;
        }

        if(!(object instanceof HousingStartsAndCompletionsId)) 
        {   
            return false;
        }

        HousingStartsAndCompletionsId that = (HousingStartsAndCompletionsId) object;
        return year == that.year && month == that.month && Objects.equals(cma, that.cma);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(year, month, cma);
    }


}   
