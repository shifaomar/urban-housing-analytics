package com.example.cis4900.spring.template.controllers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cis4900.spring.template.trends.HousingProjectService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import java.util.*;



@ExtendWith(MockitoExtension.class)
public class HousingProjectControllerTest {

    @Mock 
    private HousingProjectService service; 

    @InjectMocks
    private HousingProjectController controller;

    @Test 
    public void testGetHousingComparison() {
        String cities = "Toronto,Hamilton";
        String after = "2024-01";
        String before = "2024-02";

        List<String> cityList = Arrays.asList("Toronto", "Hamilton");

        Map<String, Map<String, List<Map<String, Object>>>> expectedOutput = new HashMap<>();
        
        Map<String, List<Map<String, Object>>> toronto = new HashMap<>();
        toronto.put("starts", new ArrayList<>());
        toronto.put("completions", new ArrayList<>());
        expectedOutput.put("Toronto", toronto);
        
        
        Map<String, List<Map<String, Object>>> hamilton = new HashMap<>();
        hamilton.put("starts", new ArrayList<>());
        hamilton.put("completions", new ArrayList<>());
        expectedOutput.put("Hamilton", hamilton);

        when(service.getHousingComparison(cityList, after, before)).thenReturn(expectedOutput);

        Object result = controller.getHousingComparison(cities, after, before);

        assertEquals(expectedOutput, result);

        verify(service).getHousingComparison(cityList, after, before);
    }

    @Test
    public void getHousingStartsByCma() {
        
    }
    
}
