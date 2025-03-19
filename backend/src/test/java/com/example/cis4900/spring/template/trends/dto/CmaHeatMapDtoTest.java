package com.example.cis4900.spring.template.trends.dto;

import org.junit.jupiter.api.Test;

import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class CmaHeatMapDtoTest {

    @Test
    public void testMonthlyHousingDataDto() {
        int year = 2024;
        int month = 1;
        Long totalCompletions = 1500L;
        
        // Assuming constructor: MonthlyHousingDataDto(int year, int month, Long totalCompletions)
        MonthlyHousingDataDto housingDto = new MonthlyHousingDataDto(year, month, totalCompletions);
        
        assertEquals(year, housingDto.getYear());
        assertEquals(month, housingDto.getMonth());
        assertEquals(totalCompletions, housingDto.getTotalCompletions());
    }
    
    @Test
    public void testMonthlyEmploymentDataDto() {
        int year = 2024;
        int month = 1;
        Double avgEarnings = 30.0;
        // Assuming constructor: MonthlyEmploymentDataDto(int year, int month, Double avgHourlyEarnings)
        MonthlyEmploymentDataDto employmentDto = new MonthlyEmploymentDataDto(year, month, avgEarnings);
        
        assertEquals(year, employmentDto.getYear());
        assertEquals(month, employmentDto.getMonth());
        // Use stripTrailingZeros() to compare BigDecimal values irrespective of scale
        BigDecimal expected = BigDecimal.valueOf(30.0).stripTrailingZeros();
        BigDecimal actual = employmentDto.getAvgHourlyEarnings().stripTrailingZeros();
        assertEquals(0, expected.compareTo(actual));
    }
    
    @Test
    public void testCmaHeatmapDto() {
        // Create sample housing data
        MonthlyHousingDataDto housingDto1 = new MonthlyHousingDataDto(2024, 1, 1500L);
        MonthlyHousingDataDto housingDto2 = new MonthlyHousingDataDto(2024, 2, 1600L);
        List<MonthlyHousingDataDto> housingData = Arrays.asList(housingDto1, housingDto2);
        
        // Create sample employment data
        MonthlyEmploymentDataDto employmentDto1 = new MonthlyEmploymentDataDto(2024, 1, 30.0);
        MonthlyEmploymentDataDto employmentDto2 = new MonthlyEmploymentDataDto(2024, 2, 32.0);
        List<MonthlyEmploymentDataDto> employmentData = Arrays.asList(employmentDto1, employmentDto2);
        
        // Assuming constructor: CmaHeatmapDto(List<MonthlyEmploymentDataDto> employmentData, List<MonthlyHousingDataDto> housingData)
        CmaHeatMapDto heatmapDto = new CmaHeatMapDto(employmentData, housingData);
        
        // Verify that the lists are correctly set.
        assertNotNull(heatmapDto.getEmploymentData());
        assertNotNull(heatmapDto.getHousingData());
        assertEquals(2, heatmapDto.getEmploymentData().size());
        assertEquals(2, heatmapDto.getHousingData().size());
        // Optionally, verify that the same list objects are returned.
        assertEquals(employmentData, heatmapDto.getEmploymentData());
        assertEquals(housingData, heatmapDto.getHousingData());
    }
}