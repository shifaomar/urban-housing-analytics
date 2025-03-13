package com.example.cis4900.spring.template.trends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.example.cis4900.spring.template.trends.dao.LabourMarketDao;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class LabourMarketServiceImplTest {

    @Autowired
    private LabourMarketService labourService;

    @MockBean
    private LabourMarketDao labourMarketDao;

    // Test for getLabourDataGroupedByAge with valid DAO results.
    @Test
    public void testGetLabourDataGroupedByAge_validData() {
        // Assume "Toronto" maps to CMA code 4.
        // Simulate DAO returning aggregated data: age group 1 = 100 records, age group 2 = 150 records.
        List<Object[]> daoResults = Arrays.asList(
            new Object[]{1, 100L},
            new Object[]{2, 150L}
        );
        when(labourMarketDao.getAggregatedLabourDataByAgeGroup(4, 202410, 202411))
            .thenReturn(daoResults);

        Map<Integer, Long> result = labourService.getLabourDataGroupedByAge("Toronto", "2024-10", "2024-11");

        assertEquals(100L, result.get(1));
        assertEquals(150L, result.get(2));
    }

    // Test for getLabourDataGroupedByAge when DAO returns an empty list.
    @Test
    public void testGetLabourDataGroupedByAge_emptyData() {
        // Assume "Hamilton" maps to CMA code 5.
        when(labourMarketDao.getAggregatedLabourDataByAgeGroup(5, 202410, 202411))
            .thenReturn(Collections.emptyList());

        Map<Integer, Long> result = labourService.getLabourDataGroupedByAge("Hamilton", "2024-10", "2024-11");

        assertEquals(0, result.size());
    }

    // Test for getLabourDataGroupedByAge with an invalid city name.
    @Test
    public void testGetLabourDataGroupedByAge_invalidCity() {
        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            labourService.getLabourDataGroupedByAge("UnknownCity", "2024-10", "2024-11");
        });
        String expectedMessage = "Unknown city";
        String actualMessage = exception.getMessage();
        assertEquals(true, actualMessage.contains(expectedMessage));
    }

    // Test for calculateUnemploymentRate with a mix of employed and unemployed records.
    @Test
    public void testCalculateUnemploymentRate_normal() {
        LabourMarketModel model1 = new LabourMarketModel();
        model1.setLabourForceStatus(1);  // Employed
        LabourMarketModel model2 = new LabourMarketModel();
        model2.setLabourForceStatus(3);  // Unemployed
        LabourMarketModel model3 = new LabourMarketModel();
        model3.setLabourForceStatus(3);  // Unemployed

        List<LabourMarketModel> labourData = Arrays.asList(model1, model2, model3);
        Double rate = labourService.calculateUnemploymentRate(labourData);

        // With 2 out of 3 being unemployed, the expected rate is roughly 66.67%
        assertEquals(66.67, rate, 0.1);
    }

    // Test for calculateUnemploymentRate when provided with an empty list.
    @Test
    public void testCalculateUnemploymentRate_emptyList() {
        Double rate = labourService.calculateUnemploymentRate(Collections.emptyList());
        assertEquals(0.0, rate);
    }
}
