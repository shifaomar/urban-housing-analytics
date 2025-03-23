package com.example.cis4900.spring.template.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.trends.LabourMarketService;
import com.example.cis4900.spring.template.trends.dto.AgeGroupAnalysisDto;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;
import com.example.cis4900.spring.template.trends.models.ScatterDataModel;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class LabourMarketControllerTest {

    @Mock 
    private LabourMarketService labourService;

    @Mock
    private HousingProjectService housingService;

    @InjectMocks
    private LabourMarketController controller;

    @Test 
    public void testGetUnemploymentData_returnsOk() {
        // Use a numeric string for city (as expected by the service)
        String city = "10";
        String after = "2024-01";
        String before = "2024-01";

        // Create a dummy LabourMarketModel record
        LabourMarketModel lm = new LabourMarketModel();
        lm.setRecNum(1);
        lm.setSurveyYear(2024);
        lm.setSurveyMonth(1);
        // Set additional fields as needed...
        
        List<LabourMarketModel> expectedList = Arrays.asList(lm);

        // When the service is called with these parameters, return the dummy list.
        when(labourService.getUnemploymentData(city, after, before))
                .thenReturn(expectedList);

        // Call the controller method.
        ResponseEntity<List<LabourMarketModel>> response = controller.getUnemploymentData(city, after, before);

        // Verify that the response is HTTP 200 and contains the expected list.
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
        verify(labourService).getUnemploymentData(city, after, before);
    }

    @Test
    public void testGetUnemploymentData_returnsNotFound() {
        String city = "10";
        String after = "2024-01";
        String before = "2024-01";

        // When the service returns an empty list, the controller should return 404.
        when(labourService.getUnemploymentData(city, after, before))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<LabourMarketModel>> response = controller.getUnemploymentData(city, after, before);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(labourService).getUnemploymentData(city, after, before);
    }

    @Test
    public void testGetScatterPlotData() {
        // Define parameters
        String cities = "Toronto,Hamilton";
        String after = "2024-10";
        String before = "2024-11";

        // For Toronto:
        List<HousingStartsAndCompletionsModel> torontoStarts = Arrays.asList(new HousingStartsAndCompletionsModel());
        when(housingService.getHousingStarts("Toronto", after, before))
                .thenReturn(torontoStarts);
        // Suppose our aggregation returns 5000 apartment starts.
        when(labourService.aggregateStarts(torontoStarts))
                .thenReturn(5000);

        List<LabourMarketModel> torontoLabour = Arrays.asList(new LabourMarketModel());
        when(labourService.getUnemploymentData("Toronto", after, before))
                .thenReturn(torontoLabour);
        // Suppose the calculated unemployment rate for Toronto is 7.5%.
        when(labourService.calculateUnemploymentRate(torontoLabour))
                .thenReturn(7.5);

        // For Hamilton:
        List<HousingStartsAndCompletionsModel> hamiltonStarts = Arrays.asList(new HousingStartsAndCompletionsModel());
        when(housingService.getHousingStarts("Hamilton", after, before))
                .thenReturn(hamiltonStarts);
        when(labourService.aggregateStarts(hamiltonStarts))
                .thenReturn(300);

        List<LabourMarketModel> hamiltonLabour = Arrays.asList(new LabourMarketModel());
        when(labourService.getUnemploymentData("Hamilton", after, before))
                .thenReturn(hamiltonLabour);
        // Suppose the calculated unemployment rate for Hamilton is 6.0%.
        when(labourService.calculateUnemploymentRate(hamiltonLabour))
                .thenReturn(6.0);

        // Call the controller's scatter endpoint
        ResponseEntity<List<ScatterDataModel>> response = controller.getScatterPlotData(cities, after, before);

        // Verify HTTP status is OK
        assertEquals(HttpStatus.OK, response.getStatusCode());

        // Verify the returned scatter data list has two entries
        List<ScatterDataModel> scatterList = response.getBody();
        assertEquals(2, scatterList.size());

        // Verify first entry for Toronto
        ScatterDataModel torontoScatter = scatterList.get(0);
        assertEquals("Toronto", torontoScatter.getCity());
        assertEquals(5000, torontoScatter.getApartmentStarts());
        assertEquals(7.5, torontoScatter.getUnemploymentRate());

        // Verify second entry for Hamilton
        ScatterDataModel hamiltonScatter = scatterList.get(1);
        assertEquals("Hamilton", hamiltonScatter.getCity());
        assertEquals(300, hamiltonScatter.getApartmentStarts());
        assertEquals(6.0, hamiltonScatter.getUnemploymentRate());

        // Optionally verify the mocks were called
        verify(housingService).getHousingStarts("Toronto", after, before);
        verify(labourService).aggregateStarts(torontoStarts);
        verify(labourService).getUnemploymentData("Toronto", after, before);
        verify(labourService).calculateUnemploymentRate(torontoLabour);

        verify(housingService).getHousingStarts("Hamilton", after, before);
        verify(labourService).aggregateStarts(hamiltonStarts);
        verify(labourService).getUnemploymentData("Hamilton", after, before);
        verify(labourService).calculateUnemploymentRate(hamiltonLabour);
    }
}
