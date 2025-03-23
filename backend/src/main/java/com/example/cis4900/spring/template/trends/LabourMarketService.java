package com.example.cis4900.spring.template.trends;

import java.util.List;
import java.util.Map;


import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;

public interface LabourMarketService {
    List<LabourMarketModel> getUnemploymentData(String city, String after, String before);
    Integer aggregateStarts(List<HousingStartsAndCompletionsModel> startsData);
    Double calculateUnemploymentRate(List<LabourMarketModel> labourData);
    Integer getCmaCode(String cityName);

    // User Story 6
    Map<Integer, Long> getLabourDataGroupedByAge(String city, String after, String before);

    // List<LabourMarketModel> getEmploymentData(Integer cma, Integer after, Integer before);

}
