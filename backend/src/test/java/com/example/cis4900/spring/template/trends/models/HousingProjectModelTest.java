package com.example.cis4900.spring.template.trends.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

public class HousingProjectModelTest {

    @Test
    public void testConstructorAndGetters() {
        LocalDate startDate = LocalDate.of(2024, 1, 1);
        LocalDate completionDate = LocalDate.of(2024, 12, 31);
        
        HousingProjectModel model = new HousingProjectModel("Toronto", "Residential", startDate, completionDate, 100);
        
        // Verify that the constructor properly initializes the fields.
        assertEquals("Toronto", model.getCity());
        assertEquals("Residential", model.getProjectType());
        assertEquals(startDate, model.getStartDate());
        assertEquals(completionDate, model.getCompletionDate());
        assertEquals(100, model.getUnitsCompleted());
    }

    @Test
    public void testSettersAndGetters() {
        HousingProjectModel model = new HousingProjectModel();
        
        // Set values using setters.
        model.setId(1);
        model.setCity("Hamilton");
        model.setProjectType("Commercial");
        LocalDate startDate = LocalDate.of(2023, 5, 1);
        LocalDate completionDate = LocalDate.of(2023, 11, 30);
        model.setStartDate(startDate);
        model.setCompletionDate(completionDate);
        model.setUnitsCompleted(50);
        
        // Verify that getters return the expected values.
        assertEquals(1, model.getId());
        assertEquals("Hamilton", model.getCity());
        assertEquals("Commercial", model.getProjectType());
        assertEquals(startDate, model.getStartDate());
        assertEquals(completionDate, model.getCompletionDate());
        assertEquals(50, model.getUnitsCompleted());
    }
}
