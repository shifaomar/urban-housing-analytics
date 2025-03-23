package com.example.cis4900.spring.template.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.trends.LabourMarketService;
import com.example.cis4900.spring.template.trends.dto.AgeGroupAnalysisDto;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class AgeGroupAnalysisControllerTest {

     @Mock 
    private LabourMarketService labourService;

    @Mock
    private HousingProjectService housingService;

    @InjectMocks
    private LabourMarketController controller;


    @Test
    public void testGetAgeGroupAnalysis_validResponse() {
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
        // Depending on the order in the list, verify the first record.
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord1 = dto.getHousingData().get(0);
        AgeGroupAnalysisDto.MonthlyHousingData housingRecord2 = dto.getHousingData().get(1);
        
        // Here we assume the first record corresponds to October and the second to November.
        assertEquals(2024, housingRecord1.getYear());
        assertEquals(10, housingRecord1.getMonth());
        assertEquals(200, housingRecord1.getCompletions());
        assertEquals(2024, housingRecord2.getYear());
        assertEquals(11, housingRecord2.getMonth());
        assertEquals(250, housingRecord2.getCompletions());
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
