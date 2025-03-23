package com.example.cis4900.spring.template.trends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.cis4900.spring.template.trends.dao.CmaHeatMapDao;
import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class CmaHeatMapServiceImplTest {

    @Autowired
    private CmaHeatMapService cmaHeatMapService;

    @MockBean
    private CmaHeatMapDao cmaHeatMapDao;

    @Test
    public void testGetCmaHeatmapData_success() {
        // Arrange: Create dummy DTO data using the defined constructors.
        // For MonthlyHousingDataDto, using (year, month, totalCompletions)
        MonthlyHousingDataDto housingRecord = new MonthlyHousingDataDto(2024, 2, 10L);
        // For MonthlyEmploymentDataDto, adjust the constructor parameters as needed.
        MonthlyEmploymentDataDto employmentRecord = new MonthlyEmploymentDataDto(2024, 2, 15.0);
        List<MonthlyHousingDataDto> housingData = Arrays.asList(housingRecord);
        List<MonthlyEmploymentDataDto> employmentData = Arrays.asList(employmentRecord);

        // "2024-01" converts to 202401, "2024-12" converts to 202412.
        // For "Hamilton", convertCmaToInt should yield 5.
        when(cmaHeatMapDao.getAggregatedHousingData("Hamilton", 202401, 202412))
                .thenReturn(housingData);
        when(cmaHeatMapDao.getAggregatedEmploymentData(5, 202401, 202412))
                .thenReturn(employmentData);

        // Act
        CmaHeatMapDto result = cmaHeatMapService.getCmaHeatmapData("2024-01", "2024-12", "Hamilton");

        // Assert
        assertEquals(housingData, result.getHousingData());
        assertEquals(employmentData, result.getEmploymentData());
    }

    @Test
    public void testGetCmaHeatmapData_invalidDate() {
        // Act & Assert: Using an invalid date format should throw an exception.
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            cmaHeatMapService.getCmaHeatmapData("2024/01", "2024-12", "Hamilton");
        });
        assertEquals("Date must be in YYYY-MM format", exception.getMessage());
    }

    @Test
    public void testGetCmaHeatmapData_withNumericCma() {
        // Arrange: Using a numeric CMA string.
        List<MonthlyHousingDataDto> housingData = Collections.emptyList();
        List<MonthlyEmploymentDataDto> employmentData = Collections.emptyList();

        // When CMA is "7", it should be parsed to integer 7.
        when(cmaHeatMapDao.getAggregatedHousingData("7", 202401, 202412))
                .thenReturn(housingData);
        when(cmaHeatMapDao.getAggregatedEmploymentData(7, 202401, 202412))
                .thenReturn(employmentData);

        // Act
        CmaHeatMapDto result = cmaHeatMapService.getCmaHeatmapData("2024-01", "2024-12", "7");

        // Assert
        assertEquals(housingData, result.getHousingData());
        assertEquals(employmentData, result.getEmploymentData());
    }

    @Test
    public void testGetCmaHeatmapData_unknownCma() {
        // Act & Assert: An unknown CMA should throw an exception.
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            cmaHeatMapService.getCmaHeatmapData("2024-01", "2024-12", "UnknownCMA");
        });
        assertEquals("Unknown CMA: UnknownCMA", exception.getMessage());
    }
}
