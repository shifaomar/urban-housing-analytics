package com.example.cis4900.spring.template.tests;

import com.example.cis4900.spring.template.controllers.DemoController;
import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.controllers.HousingProjectController;
import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.Collections;
import org.springframework.http.HttpStatus;


@ExtendWith(MockitoExtension.class)
public class BackendUnitTests {

    @InjectMocks
    private DemoController demoController;

    @InjectMocks
    private HousingProjectController housingProjectController;

    @Mock
    private HousingProjectService housingProjectService;

    private HousingProjectModel mockHousingProject;

    @BeforeEach
    void setUp() {
        mockHousingProject = new HousingProjectModel("New York", "Residential", LocalDate.now(), LocalDate.now().plusMonths(6), 100);
    }

    @Test
    void shouldReturnPingFromDemoController() {
        assertEquals("ping!", demoController.getDemo());
    }

    @Test
    void shouldAddHousingData() {
        when(housingProjectService.addHousingData(any())).thenReturn("Housing Data Saved");
        ResponseEntity<String> response = housingProjectController.addHousingData(mockHousingProject);
        assertAll(
            () -> assertEquals(HttpStatus.CREATED, response.getStatusCode()),
            () -> assertEquals("Housing Data Saved", response.getBody())
        );
    }

    @Test
    void shouldUpdateHousingData() {
        when(housingProjectService.updateHousingData(any())).thenReturn("Housing Data Updated");
        ResponseEntity<String> response = housingProjectController.updateHousingData(mockHousingProject);
        assertAll(
            () -> assertEquals(HttpStatus.CREATED, response.getStatusCode()),
            () -> assertEquals("Housing Data Updated", response.getBody())
        );
    }

    @Test
    void shouldDeleteAllHousingData() {
        when(housingProjectService.deleteAllHousingData()).thenReturn("All entries deleted");
        ResponseEntity<String> response = housingProjectController.deleteAllHousingData();
        assertAll(
            () -> assertEquals(HttpStatus.ACCEPTED, response.getStatusCode()),
            () -> assertEquals("All entries deleted", response.getBody())
        );
    }

    @Test
    void shouldDeleteHousingDataById() {
        when(housingProjectService.deleteHousingData(anyInt())).thenReturn("1 Deleted");
        ResponseEntity<String> response = housingProjectController.deleteHousingData(1);
        assertAll(
            () -> assertEquals(HttpStatus.ACCEPTED, response.getStatusCode()),
            () -> assertEquals("1 Deleted", response.getBody())
        );
    }

    @Test
    void shouldGetTotalHousingProjects() {
        when(housingProjectService.getTotalHousingProjects()).thenReturn(10L);
        ResponseEntity<Long> response = housingProjectController.getTotalHousingProjects();
        assertAll(
            () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
            () -> assertEquals(10L, response.getBody())
        );
    }

    @Test
    void shouldGetTotalStartsWhenValidUnitsCompletedProvided() {
        when(housingProjectService.findCompletedUnits(anyInt())).thenReturn(Collections.emptyList());
        ResponseEntity<Iterable<HousingProjectModel>> response = housingProjectController.getTotalStarts(10);
        assertAll(
            () -> assertEquals(HttpStatus.OK, response.getStatusCode()),
            () -> assertNotNull(response.getBody())
        );
    }
}

