package com.example.cis4900.spring.template.trends;
import com.example.cis4900.spring.template.trends.dao.CmaHeatMapDao;
import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CmaHeatMapServiceImpl implements CmaHeatMapService {

    private final CmaHeatMapDao cmaHeatMapDao;

    @Autowired
    public CmaHeatMapServiceImpl(CmaHeatMapDao cmaHeatMapDao) {
        this.cmaHeatMapDao = cmaHeatMapDao;
    }

    @Override
    public CmaHeatMapDto getCmaHeatmapData(String after, String before, String cma) {
        // Validate and convert date strings into an integer (YYYYMM).
        int afterYM = convertToYYYYMM(after);
        int beforeYM = convertToYYYYMM(before);

        // Query housing data using the provided CMA string.
        List<MonthlyHousingDataDto> housingData = cmaHeatMapDao.getAggregatedHousingData(cma, afterYM, beforeYM);

        // Convert the CMA string into the corresponding integer for employment data.
        int cmaInt = convertCmaToInt(cma);
        List<MonthlyEmploymentDataDto> employmentData = cmaHeatMapDao.getAggregatedEmploymentData(cmaInt, afterYM, beforeYM);

        // Return the composite DTO.
        return new CmaHeatMapDto(employmentData, housingData);
    }

    /**
     * Converts a date in "YYYY-MM" format into an integer in the form YYYYMM.
     * @param dateStr the date string.
     * @return the integer representation.
     */
    private int convertToYYYYMM(String dateStr) {
        if (dateStr == null || !dateStr.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("Date must be in YYYY-MM format");
        }
        String[] parts = dateStr.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        return year * 100 + month;
    }

    /**
     * Converts a CMA string to the corresponding integer code.
     * For example, "Toronto" -> 4 and "Hamilton" -> 5.
     *
     * @param cma the CMA string.
     * @return the corresponding integer code.
     */
    private int convertCmaToInt(String cma) {
        // First, try parsing the CMA string as an integer.
        try {
            return Integer.parseInt(cma);
        } catch (NumberFormatException e) {
            // Map known CMA names to their codes.
            if (cma.equalsIgnoreCase("Toronto")) {
                return 4;
            } else if (cma.equalsIgnoreCase("Hamilton")) {
                return 5;
            }
            // Extend mapping as needed, or throw an error if the CMA is unknown.
            throw new IllegalArgumentException("Unknown CMA: " + cma);
        }
    }
}
