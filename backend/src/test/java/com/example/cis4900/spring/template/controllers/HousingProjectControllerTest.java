package com.example.cis4900.spring.template.controllers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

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
    public void testGetHousingStartsByCma() {

        String cma = "Toronto";
        String after = "2024-01";
        String before = "2024-12";

        List<HousingStartsAndCompletionsModel> expectedList = new ArrayList<>();

        HousingStartsAndCompletionsModel testModel = new HousingStartsAndCompletionsModel();
        testModel.setYear(2024);
        testModel.setMonth(10);
        testModel.setCma("Toronto");
        testModel.setSinglesStarts(533);
        testModel.setSemisStarts(42);
        testModel.setRowStarts(305);
        testModel.setAptOtherStarts(0);
        testModel.setTotalStarts(2489);

        expectedList.add(testModel);
        
        when(service.getHousingStarts(cma, after, before)).thenReturn(expectedList);
        
        List<HousingStartsAndCompletionsModel> result = controller.getHousingStartsByCma(cma, after, before);
        
        assertEquals(expectedList, result);
        verify(service).getHousingStarts(cma, after, before);
    }

    @Test 
    public void testGetHousingCompletionsByCma() {
        String cma = "Toronto";
        String after = "2024-01";
        String before = "2024-12";

        List<HousingStartsAndCompletionsModel> expectedList = new ArrayList<>();

        HousingStartsAndCompletionsModel testModel = new HousingStartsAndCompletionsModel();
        testModel.setYear(2024);
        testModel.setMonth(11);
        testModel.setCma("Toronto");
        testModel.setSinglesComplete(359);
        testModel.setSemisComplete(40);
        testModel.setRowComplete(488);
        testModel.setAptOtherComplete(1477);
        testModel.setTotalComplete(2364);

        expectedList.add(testModel);
        
        when(service.getHousingCompletions(cma, after, before)).thenReturn(expectedList);
        
        List<HousingStartsAndCompletionsModel> result = controller.getHousingCompletionsByCma(cma, after, before);
        
        assertEquals(expectedList, result);
        verify(service).getHousingCompletions(cma, after, before);
    }

    @Test
    public void testGetHousingStartsByCmaAndDwellingType() {
        String cma = "Toronto";
        String dwellingType = "singles";

        List<HousingStartsAndCompletionsModel> expectedList = new ArrayList<>();

        HousingStartsAndCompletionsModel testModel = new HousingStartsAndCompletionsModel();
        testModel.setYear(2024);
        testModel.setMonth(9);
        testModel.setCma(cma);
        testModel.setSinglesStarts(100);

        expectedList.add(testModel);

        when(service.getHousingStartsDwellingType(cma, dwellingType))
                .thenReturn(expectedList);

        List<HousingStartsAndCompletionsModel> result = controller.getHousingStartsByCmaAndDwellingType(cma, dwellingType);

        assertEquals(expectedList, result);
        verify(service).getHousingStartsDwellingType(cma, dwellingType);
    }

    @Test
    public void testGetHousingCompletionsByCmaAndDwellingType() {
        String cma = "Toronto";
        String dwellingType = "singles";

        List<HousingStartsAndCompletionsModel> expectedList = new ArrayList<>();

        HousingStartsAndCompletionsModel testModel = new HousingStartsAndCompletionsModel();
        testModel.setYear(2024);
        testModel.setMonth(9);
        testModel.setCma(cma);
        testModel.setSinglesComplete(80);

        expectedList.add(testModel);

        when(service.getHousingCompletionsDwellingType(cma, dwellingType))
                .thenReturn(expectedList);

        List<HousingStartsAndCompletionsModel> result = controller.getHousingCompletionsByCmaAndDwellingType(cma, dwellingType);

        assertEquals(expectedList, result);
        verify(service).getHousingCompletionsDwellingType(cma, dwellingType);
    }
    
}
