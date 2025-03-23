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

    // --- Unemployment Endpoint Tests ---
    @Test 
    public void testGetUnemploymentData_returnsOk() {
        String city = "10";
        String after = "2024-01";
        String before = "2024-01";

        LabourMarketModel lm = new LabourMarketModel();
        lm.setRecNum(1);
        lm.setSurveyYear(2024);
        lm.setSurveyMonth(1);
        // (Other fields can be set as needed)

        List<LabourMarketModel> expectedList = Arrays.asList(lm);
        when(labourService.getUnemploymentData(city, after, before))
                .thenReturn(expectedList);

        ResponseEntity<List<LabourMarketModel>> response = controller.getUnemploymentData(city, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedList, response.getBody());
        verify(labourService).getUnemploymentData(city, after, before);
    }

    @Test
    public void testGetUnemploymentData_returnsNotFound() {
        String city = "10";
        String after = "2024-01";
        String before = "2024-01";

        when(labourService.getUnemploymentData(city, after, before))
                .thenReturn(Collections.emptyList());

        ResponseEntity<List<LabourMarketModel>> response = controller.getUnemploymentData(city, after, before);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(labourService).getUnemploymentData(city, after, before);
    }

    // --- Scatter Plot Endpoint Tests ---
    @Test
    public void testGetScatterPlotData() {
        String cities = "Toronto,Hamilton";
        String after = "2024-10";
        String before = "2024-11";

        // For Toronto:
        List<HousingStartsAndCompletionsModel> torontoStarts = Arrays.asList(new HousingStartsAndCompletionsModel());
        torontoStarts.get(0).setTotalStarts(5000);
        when(housingService.getHousingStarts("Toronto", after, before)).thenReturn(torontoStarts);
        when(labourService.aggregateStarts(torontoStarts)).thenReturn(5000);

        List<LabourMarketModel> torontoLabour = Arrays.asList(new LabourMarketModel());
        when(labourService.getUnemploymentData("Toronto", after, before)).thenReturn(torontoLabour);
        when(labourService.calculateUnemploymentRate(torontoLabour)).thenReturn(7.5);

        // For Hamilton:
        List<HousingStartsAndCompletionsModel> hamiltonStarts = Arrays.asList(new HousingStartsAndCompletionsModel());
        hamiltonStarts.get(0).setTotalStarts(300);
        when(housingService.getHousingStarts("Hamilton", after, before)).thenReturn(hamiltonStarts);
        when(labourService.aggregateStarts(hamiltonStarts)).thenReturn(300);

        List<LabourMarketModel> hamiltonLabour = Arrays.asList(new LabourMarketModel());
        when(labourService.getUnemploymentData("Hamilton", after, before)).thenReturn(hamiltonLabour);
        when(labourService.calculateUnemploymentRate(hamiltonLabour)).thenReturn(6.0);

        ResponseEntity<List<ScatterDataModel>> response = controller.getScatterPlotData(cities, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());

        List<ScatterDataModel> scatterList = response.getBody();
        assertEquals(2, scatterList.size());

        ScatterDataModel torontoScatter = scatterList.stream()
                .filter(d -> d.getCity().equals("Toronto"))
                .findFirst().orElse(null);
        ScatterDataModel hamiltonScatter = scatterList.stream()
                .filter(d -> d.getCity().equals("Hamilton"))
                .findFirst().orElse(null);

        assertEquals(5000, torontoScatter.getApartmentStarts());
        assertEquals(7.5, torontoScatter.getUnemploymentRate(), 0.001);
        assertEquals(300, hamiltonScatter.getApartmentStarts());
        assertEquals(6.0, hamiltonScatter.getUnemploymentRate(), 0.001);

        verify(housingService).getHousingStarts("Toronto", after, before);
        verify(labourService).aggregateStarts(torontoStarts);
        verify(labourService).getUnemploymentData("Toronto", after, before);
        verify(labourService).calculateUnemploymentRate(torontoLabour);

        verify(housingService).getHousingStarts("Hamilton", after, before);
        verify(labourService).aggregateStarts(hamiltonStarts);
        verify(labourService).getUnemploymentData("Hamilton", after, before);
        verify(labourService).calculateUnemploymentRate(hamiltonLabour);
    }

    // --- Age Group Analysis Endpoint Tests ---
    @Test 
    public void testGetAgeGroupAnalysis_validResponse_Toronto() {
        String city = "Toronto";
        String after = "2024-10";
        String before = "2024-11";
 
        Map<Integer, Long> labourData = new HashMap<>();
        labourData.put(1, 100L);
        labourData.put(2, 150L);
 
        HousingStartsAndCompletionsModel record1 = new HousingStartsAndCompletionsModel();
        record1.setYear(2024);
        record1.setMonth(10);
        record1.setCma(city);
        record1.setTotalComplete(200);
         
        HousingStartsAndCompletionsModel record2 = new HousingStartsAndCompletionsModel();
        record2.setYear(2024);
        record2.setMonth(11);
        record2.setCma(city);
        record2.setTotalComplete(250);
 
        when(labourService.getLabourDataGroupedByAge(city, after, before)).thenReturn(labourData);
        when(housingService.getHousingCompletions(city, after, before))
                .thenReturn(Arrays.asList(record1, record2));
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());
 
        AgeGroupAnalysisDto dto = response.getBody();
        assertEquals(100L, dto.getLabourData().get(1));
        assertEquals(150L, dto.getLabourData().get(2));
        assertEquals(2, dto.getHousingData().size());
 
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord1 = dto.getHousingData().get(0);
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord2 = dto.getHousingData().get(1);
        assertEquals(2024, housingRecord1.getYear());
        assertEquals(10, housingRecord1.getMonth());
        assertEquals(200, housingRecord1.getCompletions());
        assertEquals(2024, housingRecord2.getYear());
        assertEquals(11, housingRecord2.getMonth());
        assertEquals(250, housingRecord2.getCompletions());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_validResponse_Hamilton() {
        String city = "Hamilton";
        String after = "2024-10";
        String before = "2024-11";
 
        Map<Integer, Long> labourData = new HashMap<>();
        labourData.put(1, 120L);
        labourData.put(2, 180L);
 
        HousingStartsAndCompletionsModel record1 = new HousingStartsAndCompletionsModel();
        record1.setYear(2024);
        record1.setMonth(10);
        record1.setCma(city);
        record1.setTotalComplete(300);
         
        HousingStartsAndCompletionsModel record2 = new HousingStartsAndCompletionsModel();
        record2.setYear(2024);
        record2.setMonth(11);
        record2.setCma(city);
        record2.setTotalComplete(350);
 
        when(labourService.getLabourDataGroupedByAge(city, after, before)).thenReturn(labourData);
        when(housingService.getHousingCompletions(city, after, before))
                .thenReturn(Arrays.asList(record1, record2));
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());
 
        AgeGroupAnalysisDto dto = response.getBody();
        assertEquals(120L, dto.getLabourData().get(1));
        assertEquals(180L, dto.getLabourData().get(2));
        assertEquals(2, dto.getHousingData().size());
 
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord1 = dto.getHousingData().get(0);
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord2 = dto.getHousingData().get(1);
        assertEquals(2024, housingRecord1.getYear());
        assertEquals(10, housingRecord1.getMonth());
        assertEquals(300, housingRecord1.getCompletions());
        assertEquals(2024, housingRecord2.getYear());
        assertEquals(11, housingRecord2.getMonth());
        assertEquals(350, housingRecord2.getCompletions());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_emptyData() {
        String city = "Toronto";
        String after = "2024-10";
        String before = "2024-11";
 
        Map<Integer, Long> emptyLabourData = new HashMap<>();
        when(labourService.getLabourDataGroupedByAge(city, after, before)).thenReturn(emptyLabourData);
        when(housingService.getHousingCompletions(city, after, before))
                .thenReturn(Collections.emptyList());
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        AgeGroupAnalysisDto dto = response.getBody();
        assertEquals(0, dto.getLabourData().size());
        assertEquals(0, dto.getHousingData().size());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_partialData() {
        String city = "Toronto";
        String after = "2024-10";
        String before = "2024-11";
 
        Map<Integer, Long> labourData = new HashMap<>();
        labourData.put(1, 100L);
        labourData.put(2, 150L);
        when(labourService.getLabourDataGroupedByAge(city, after, before)).thenReturn(labourData);
        when(housingService.getHousingCompletions(city, after, before))
                .thenReturn(Collections.emptyList());
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        AgeGroupAnalysisDto dto = response.getBody();
        assertEquals(2, dto.getLabourData().size());
        assertEquals(0, dto.getHousingData().size());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_invalidDateFormat() {
        String city = "Toronto";
        String after = "2024/10";  // Invalid format
        String before = "2024-11";
 
        when(labourService.getLabourDataGroupedByAge(city, after, before))
                .thenThrow(new IllegalArgumentException("Invalid date format"));
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_invalidDateRange() {
        String city = "Toronto";
        String after = "2024-12";
        String before = "2024-10"; // After date is later than before date
 
        when(labourService.getLabourDataGroupedByAge(city, after, before))
                .thenThrow(new IllegalArgumentException("Invalid date range"));
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
 
    @Test
    public void testGetAgeGroupAnalysis_invalidCity() {
        String city = "InvalidCity";
        String after = "2024-10";
        String before = "2024-11";
 
        when(labourService.getLabourDataGroupedByAge(city, after, before))
                .thenThrow(new IllegalArgumentException("Unknown city: " + city));
 
        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
