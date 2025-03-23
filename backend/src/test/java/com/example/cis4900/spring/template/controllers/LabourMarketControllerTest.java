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

    /*
     * 
     * Age group analysis tests, used for the isolated backend tests 
     * 
     */

     @Test 
     public void testGetAgeGroupAnalysis_validResponse_Toronto() {
         String city = "Toronto";
         String after = "2024-10";
         String before = "2024-11";
 
         // Prepare a dummy aggregated labour data map.
         Map<Integer, Long> labourData = new HashMap<>();
         labourData.put(1, 100L);
         labourData.put(2, 150L);
 
         // Prepare dummy housing completions data.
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
 
         when(labourService.getLabourDataGroupedByAge(city, after, before))
                 .thenReturn(labourData);
         when(housingService.getHousingCompletions(city, after, before))
                 .thenReturn(Arrays.asList(record1, record2));
 
         ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
         assertEquals(HttpStatus.OK, response.getStatusCode());
 
         AgeGroupAnalysisDto dto = response.getBody();
         // Verify labour data in DTO.
         assertEquals(100L, dto.getLabourData().get(1));
         assertEquals(150L, dto.getLabourData().get(2));
         // Verify housing data list size and content.
         assertEquals(2, dto.getHousingData().size());
         AgeGroupAnalysisDto.MonthlyHousingData housingRecord1 = dto.getHousingData().get(0);
         AgeGroupAnalysisDto.MonthlyHousingData housingRecord2 = dto.getHousingData().get(1);
         // Assuming first record is October and second is November.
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
 
         // Prepare a dummy aggregated labour data map.
         Map<Integer, Long> labourData = new HashMap<>();
         labourData.put(1, 120L);
         labourData.put(2, 180L);
 
         // Prepare dummy housing completions data.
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
 
         when(labourService.getLabourDataGroupedByAge(city, after, before))
                 .thenReturn(labourData);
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
 
         // Return empty results for both services.
         Map<Integer, Long> emptyLabourData = new HashMap<>();
         when(labourService.getLabourDataGroupedByAge(city, after, before))
                 .thenReturn(emptyLabourData);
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
 
         // Labour service returns valid data; housing service returns an empty list.
         Map<Integer, Long> labourData = new HashMap<>();
         labourData.put(1, 100L);
         labourData.put(2, 150L);
         when(labourService.getLabourDataGroupedByAge(city, after, before))
                 .thenReturn(labourData);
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
 
         // Assume that an invalid date format will cause the service to throw an exception.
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
 
         // Assume that an invalid date range (after > before) is handled by throwing an exception.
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

        // Set up the labour service to throw an exception for an unknown city.
        when(labourService.getLabourDataGroupedByAge(city, after, before))
                .thenThrow(new IllegalArgumentException("Unknown city: " + city));

        ResponseEntity<AgeGroupAnalysisDto> response = controller.getAgeGroupAnalysis(city, after, before);
        // Now, the controller should catch the exception and return a BAD_REQUEST status.
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
    

}
