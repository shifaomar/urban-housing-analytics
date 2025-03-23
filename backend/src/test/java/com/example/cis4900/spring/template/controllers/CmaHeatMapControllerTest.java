package com.example.cis4900.spring.template.controllers;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.cis4900.spring.template.trends.CmaHeatMapService;
import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class CmaHeatMapControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CmaHeatMapService cmaHeatmapService;

    @Test
    public void testGetCmaHeatmapData_success() throws Exception {
        // Arrange: Create dummy DTO objects.
        MonthlyHousingDataDto housingRecord = new MonthlyHousingDataDto(2024, 2, 10L);
        // Assume MonthlyEmploymentDataDto has a similar constructor (adjust as needed).
        MonthlyEmploymentDataDto employmentRecord = new MonthlyEmploymentDataDto(2024, 2, 15.0);
        List<MonthlyHousingDataDto> housingData = Arrays.asList(housingRecord);
        List<MonthlyEmploymentDataDto> employmentData = Arrays.asList(employmentRecord);
        CmaHeatMapDto dto = new CmaHeatMapDto(employmentData, housingData);

        // When the service is called with the given parameters, return the dummy DTO.
        when(cmaHeatmapService.getCmaHeatmapData("2024-01", "2024-12", "Hamilton"))
                .thenReturn(dto);

        // Act & Assert: Perform a GET request and expect a 200 OK status.
        mockMvc.perform(get("/api/cma-line-chart")
                .param("after", "2024-01")
                .param("before", "2024-12")
                .param("cma", "Hamilton")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetCmaHeatmapData_badRequest() throws Exception {
        // Test that an invalid request (e.g., invalid date format) returns a 400 Bad Request.
        when(cmaHeatmapService.getCmaHeatmapData("2024/01", "2024-12", "Hamilton"))
                .thenThrow(new IllegalArgumentException("Date must be in YYYY-MM format"));

        mockMvc.perform(get("/api/cma-line-chart")
                .param("after", "2024/01")
                .param("before", "2024-12")
                .param("cma", "Hamilton")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }
}
