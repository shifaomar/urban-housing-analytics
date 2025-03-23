package com.example.cis4900.spring.template.trends;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import com.example.cis4900.spring.template.trends.dao.HousingStartsAndCompletionsDao;
import com.example.cis4900.spring.template.trends.dao.LabourMarketDao;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

@SpringBootTest
public class AgeGroupAnalysisServiceImplTest {

    @Autowired
    private LabourMarketService labourMarketService;

    @Autowired
    private HousingProjectService housingProjectService;

    @MockBean
    private LabourMarketDao labourMarketDao;

    @MockBean
    private HousingStartsAndCompletionsDao startsCompletionsDao;

    @Test
    public void testGetLabourDataGroupedByAge() {
        // Arrange
        String city = "Toronto";
        String after = "2020-01";
        String before = "2020-12";

        // Spy on the labourMarketService to override getCmaCode
        LabourMarketService spyService = org.mockito.Mockito.spy(labourMarketService);
        // Assume getCmaCode returns 123 for "Toronto"
        doReturn(123).when(spyService).getCmaCode(city);

        // Convert date strings to composite integers.
        int afterYM = Integer.parseInt(after.replace("-", ""));   // 202001
        int beforeYM = Integer.parseInt(before.replace("-", ""));   // 202012

        // Prepare fake DAO results: each Object[] contains [ageGroup, count]
        List<Object[]> fakeResults = new ArrayList<>();
        fakeResults.add(new Object[]{25, 100L});
        fakeResults.add(new Object[]{35, 150L});

        when(labourMarketDao.getAggregatedLabourDataByAgeGroup(123, afterYM, beforeYM))
            .thenReturn(fakeResults);

        // Act
        Map<Integer, Long> result = spyService.getLabourDataGroupedByAge(city, after, before);

        // Assert
        assertNotNull(result, "Result should not be null");
        assertEquals(2, result.size(), "Map should contain 2 entries");
        assertEquals(100L, result.get(25), "Age group 25 should have a count of 100");
        assertEquals(150L, result.get(35), "Age group 35 should have a count of 150");
    }

    @Test
    public void testGetHousingCompletionsWithFilter() {
        // Arrange
        String cma = "Toronto";
        String after = "2020-01";
        String before = "2020-12";
        int afterInt = Integer.parseInt(after.replace("-", ""));   // 202001
        int beforeInt = Integer.parseInt(before.replace("-", ""));   // 202012

        // Prepare a fake list of housing records.
        HousingStartsAndCompletionsModel rec1 = new HousingStartsAndCompletionsModel(
                2020, 5, cma, 10, 10, 10, 10, 40, 10, 10, 10, 10, 40);
        // This record is out of range: composite date 202101 (2021-01)
        HousingStartsAndCompletionsModel rec2 = new HousingStartsAndCompletionsModel(
                2021, 1, cma, 10, 10, 10, 10, 40, 10, 10, 10, 10, 40);
        HousingStartsAndCompletionsModel rec3 = new HousingStartsAndCompletionsModel(
                2020, 10, cma, 10, 10, 10, 10, 40, 10, 10, 10, 10, 40);
        List<HousingStartsAndCompletionsModel> fakeList = Arrays.asList(rec1, rec2, rec3);

        when(startsCompletionsDao.getHousingCompletionsByCma(cma)).thenReturn(fakeList);

        // Act
        List<HousingStartsAndCompletionsModel> result = housingProjectService.getHousingCompletions(cma, after, before);

        // Assert: Only records with composite date between 202001 and 202012 should remain.
        // rec1: composite date 202005 (in range), rec3: composite date 202010 (in range)
        assertEquals(2, result.size(), "Should return 2 records within the date range");
        for (HousingStartsAndCompletionsModel record : result) {
            int recordYM = record.getYear() * 100 + record.getMonth();
            assertTrue(recordYM >= afterInt && recordYM <= beforeInt,
                "Record composite date " + recordYM + " should be within the range");
        }
    }

    @Test
    public void testGetHousingCompletionsNoFilter() {
        // Arrange
        String cma = "Toronto";
        HousingStartsAndCompletionsModel rec1 = new HousingStartsAndCompletionsModel(
                2020, 5, cma, 10, 10, 10, 10, 40, 10, 10, 10, 10, 40);
        HousingStartsAndCompletionsModel rec2 = new HousingStartsAndCompletionsModel(
                2021, 1, cma, 10, 10, 10, 10, 40, 10, 10, 10, 10, 40);
        List<HousingStartsAndCompletionsModel> fakeList = Arrays.asList(rec1, rec2);

        when(startsCompletionsDao.getHousingCompletionsByCma(cma)).thenReturn(fakeList);

        // Act
        List<HousingStartsAndCompletionsModel> result = housingProjectService.getHousingCompletions(cma, null, null);

        // Assert: Since no filtering is applied, the returned list should equal the fake list.
        assertEquals(fakeList.size(), result.size(), "Should return all records when no filter is provided");
    }

    @Test
    public void testGetHousingCompletionsEmptyDao() {
        // Arrange: DAO returns an empty list.
        String cma = "Toronto";
        String after = "2020-01";
        String before = "2020-12";
        when(startsCompletionsDao.getHousingCompletionsByCma(cma)).thenReturn(Collections.emptyList());

        // Act: Call service method.
        List<HousingStartsAndCompletionsModel> result = housingProjectService.getHousingCompletions(cma, after, before);

        // Assert: The result should be an empty list.
        assertNotNull(result, "Result should not be null");
        assertTrue(result.isEmpty(), "Result should be empty when DAO returns no data");
    }
}
