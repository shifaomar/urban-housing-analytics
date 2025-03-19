package com.example.cis4900.spring.template.trends;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.cis4900.spring.template.trends.dao.LabourMarketDao;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;

@Service
public class LabourMarketServiceImpl implements LabourMarketService {

    @Autowired
    private LabourMarketDao labourMarketDao;

    @Override
    public List<LabourMarketModel> getUnemploymentData(String city, String after, String before) {
        // Expecting 'after' and 'before' in "YYYY-MM" format.
        if (after == null || after.isEmpty() || before == null || before.isEmpty()) {
            throw new IllegalArgumentException("Both 'after' and 'before' parameters must be provided in YYYY-MM format.");
        }
        
        // Parse 'after' into year and month
        String[] afterParts = after.split("-");
        if (afterParts.length != 2) {
            throw new IllegalArgumentException("Invalid 'after' date format. Expected YYYY-MM.");
        }
        int afterYear = Integer.parseInt(afterParts[0]);
        int afterMonth = Integer.parseInt(afterParts[1]);
        int afterYM = afterYear * 100 + afterMonth;

        // Parse 'before' into year and month
        String[] beforeParts = before.split("-");
        if (beforeParts.length != 2) {
            throw new IllegalArgumentException("Invalid 'before' date format. Expected YYYY-MM.");
        }
        int beforeYear = Integer.parseInt(beforeParts[0]);
        int beforeMonth = Integer.parseInt(beforeParts[1]);
        int beforeYM = beforeYear * 100 + beforeMonth;

        // Instead of converting the city string to a number directly,
        // map the city name to its corresponding CMA code.
        Integer cmaCode = getCmaCode(city);

        // Call the DAO method that filters by CMA code and the composite year-month range.
        return labourMarketDao.getUnemploymentDataInRange(cmaCode, afterYM, beforeYM);
    }
    
    // Helper method to map city name to CMA code
    private Integer getCmaCode(String cityName) {
        // Note: adjust these values as appropriate for your data.
        switch(cityName.toLowerCase()) {
            case "toronto": return 4;
            case "hamilton": return 5;
            case "montreal": return 2; // example
            case "ottawa": return 3;   // example
            // add more mappings as needed
            default: 
                throw new IllegalArgumentException("Unknown city: " + cityName);
        }
    }

    // Helper method: Aggregate housing starts (summing totalStarts)
    @Override
    public Integer aggregateStarts(List<HousingStartsAndCompletionsModel> startsData) {
        if (startsData == null || startsData.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (HousingStartsAndCompletionsModel model : startsData) {
            if (model.getTotalStarts() != null) {
                sum += model.getTotalStarts();
            }
        }
        return sum;
    }

    @Override
    public Double calculateUnemploymentRate(List<LabourMarketModel> labourData) {
        if (labourData == null || labourData.isEmpty()) {
            return 0.0;
        }
        int totalLabourForce = 0;
        int unemployedCount = 0;
        
        for (LabourMarketModel lm : labourData) {
            Integer status = lm.getLabourForceStatus();
            if (status != null && (status == 1 || status == 2 || status == 3)) {
                totalLabourForce++;
                if (status == 3) {  // 3 indicates Unemployed
                    unemployedCount++;
                }
            }
        }
        return totalLabourForce > 0 ? (unemployedCount * 100.0) / totalLabourForce : 0.0;
    }

    @Override
    public Map<Integer, Long> getLabourDataGroupedByAge(String city, String after, String before) {
        // Map the provided city to its CMA code.
        Integer cmaCode = getCmaCode(city); // Assuming you already have a method for this.

        // Convert the 'after' and 'before' dates from "YYYY-MM" to composite integers.
        int afterYM = Integer.parseInt(after.replace("-", ""));
        int beforeYM = Integer.parseInt(before.replace("-", ""));

        // Call the new DAO method to get aggregated data.
        List<Object[]> results = labourMarketDao.getAggregatedLabourDataByAgeGroup(cmaCode, afterYM, beforeYM);

        // Transform the result list into a more convenient Map structure.
        Map<Integer, Long> aggregatedData = new HashMap<>();
        for (Object[] row : results) {
            Integer ageGroup = (Integer) row[0];
            Long count = (Long) row[1];
            aggregatedData.put(ageGroup, count);
        }

        return aggregatedData;
    }

    // @Override
    // public List<LabourMarketModel> getEmploymentData(Integer cma, Integer after, Integer before) {
    //     // Assuming a DAO method exists to fetch employment data.
    //     return labourMarketDao.getUnemploymentDataInRange(cma, after, before);

    //     // getAverageHourlyEarningsInRange
    // }

}
