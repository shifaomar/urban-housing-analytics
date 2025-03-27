package com.example.cis4900.spring.template.trends;
import com.example.cis4900.spring.template.trends.dao.CmaHeatMapDao;
import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

// Strategy interface for date conversion
interface DateConversionStrategy {
    int convert(String dateStr);
}

// Concrete strategy for YYYY-MM format
class YYYYMMDateConversionStrategy implements DateConversionStrategy {
    @Override
    public int convert(String dateStr) {
        if (dateStr == null || !dateStr.matches("\\d{4}-\\d{2}")) {
            throw new IllegalArgumentException("Date must be in YYYY-MM format");
        }
        String[] parts = dateStr.split("-");
        return Integer.parseInt(parts[0]) * 100 + Integer.parseInt(parts[1]);
    }
}

// Strategy interface for CMA conversion
interface CmaConversionStrategy {
    int convert(String cma);
}

// Concrete strategy for converting CMA names to integers
class DefaultCmaConversionStrategy implements CmaConversionStrategy {
    @Override
    public int convert(String cma) {
        try {
            return Integer.parseInt(cma);
        } catch (NumberFormatException e) {
            if (cma.equalsIgnoreCase("Toronto")) {
                return 4;
            } else if (cma.equalsIgnoreCase("Hamilton")) {
                return 5;
            }
            throw new IllegalArgumentException("Unknown CMA: " + cma);
        }
    }
}

@Service
public class CmaHeatMapServiceImpl implements CmaHeatMapService {

    private final CmaHeatMapDao cmaHeatMapDao;
    private final DateConversionStrategy dateConversionStrategy;
    private final CmaConversionStrategy cmaConversionStrategy;

    @Autowired
    public CmaHeatMapServiceImpl(CmaHeatMapDao cmaHeatMapDao) {
        this.cmaHeatMapDao = cmaHeatMapDao;
        this.dateConversionStrategy = new YYYYMMDateConversionStrategy(); // Default strategy
        this.cmaConversionStrategy = new DefaultCmaConversionStrategy(); // Default strategy
    }

    @Override
    public CmaHeatMapDto getCmaHeatmapData(String after, String before, String cma) {
        int afterYM = dateConversionStrategy.convert(after);
        int beforeYM = dateConversionStrategy.convert(before);

        List<MonthlyHousingDataDto> housingData = cmaHeatMapDao.getAggregatedHousingData(cma, afterYM, beforeYM);
        int cmaInt = cmaConversionStrategy.convert(cma);
        List<MonthlyEmploymentDataDto> employmentData = cmaHeatMapDao.getAggregatedEmploymentData(cmaInt, afterYM, beforeYM);

        return new CmaHeatMapDto(employmentData, housingData);
    }
}
