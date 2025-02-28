package com.example.cis4900.spring.template.trends.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

public class HousingStartsAndCompletionsModelTest {

    @Test
    public void testNoArgsConstructorAndSetters() {
        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel();
        
        model.setYear(2021);
        model.setMonth(5);
        model.setCma("TestCity");
        model.setSinglesStarts(10);
        model.setSemisStarts(20);
        model.setRowStarts(30);
        model.setAptOtherStarts(40);
        model.setTotalStarts(50);
        model.setSinglesComplete(60);
        model.setSemisComplete(70);
        model.setRowComplete(80);
        model.setAptOtherComplete(90);
        model.setTotalComplete(100);
        
        assertEquals(2021, model.getYear());
        assertEquals(5, model.getMonth());
        assertEquals("TestCity", model.getCma());
        assertEquals(10, model.getSinglesStarts());
        assertEquals(20, model.getSemisStarts());
        assertEquals(30, model.getRowStarts());
        assertEquals(40, model.getAptOtherStarts());
        assertEquals(50, model.getTotalStarts());
        assertEquals(60, model.getSinglesComplete());
        assertEquals(70, model.getSemisComplete());
        assertEquals(80, model.getRowComplete());
        assertEquals(90, model.getAptOtherComplete());
        assertEquals(100, model.getTotalComplete());
    }
    
    @Test
    public void testParameterizedConstructor() {
        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel(
            2022, 6, "SampleCity", 11, 21, 31, 41, 51, 61, 71, 81, 91, 101
        );
        
        assertEquals(2022, model.getYear());
        assertEquals(6, model.getMonth());
        assertEquals("SampleCity", model.getCma());
        assertEquals(11, model.getSinglesStarts());
        assertEquals(21, model.getSemisStarts());
        assertEquals(31, model.getRowStarts());
        assertEquals(41, model.getAptOtherStarts());
        assertEquals(51, model.getTotalStarts());
        assertEquals(61, model.getSinglesComplete());
        assertEquals(71, model.getSemisComplete());
        assertEquals(81, model.getRowComplete());
        assertEquals(91, model.getAptOtherComplete());
        assertEquals(101, model.getTotalComplete());
    }
}
