package com.example.cis4900.spring.template.trends;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.example.cis4900.spring.template.trends.dao.HousingProjectDao;
import com.example.cis4900.spring.template.trends.dao.HousingStartsAndCompletionsDao;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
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
public class HousingProjectServiceImplTest {

    @Autowired
    private HousingProjectService housingService;

    @MockBean
    private HousingProjectDao housingDao;

    @MockBean
    private HousingStartsAndCompletionsDao startsCompletionsDao;

    @Test
    public void testGetTotalHousingProjects() {
        when(housingDao.count()).thenReturn(10L);
        Long total = housingService.getTotalHousingProjects();
        assertEquals(10L, total);
    }

    @Test
    public void testGetHousingStarts_FilterByDateRange() {
        String cma = "Toronto";
        String after = "2024-01";
        String before = "2024-12";

        // Note: The constructor now expects (year, Month_value, cma, …)
        HousingStartsAndCompletionsModel record1 = new HousingStartsAndCompletionsModel(2024, 2, cma,
                10, null, null, null, null, null, null, null, null, null);
        HousingStartsAndCompletionsModel record2 = new HousingStartsAndCompletionsModel(2023, 12, cma,
                15, null, null, null, null, null, null, null, null, null);

        when(startsCompletionsDao.getHousingStartsByCma(cma))
                .thenReturn(Arrays.asList(record1, record2));

        List<HousingStartsAndCompletionsModel> results = housingService.getHousingStarts(cma, after, before);

        assertEquals(1, results.size());
        assertEquals(10, results.get(0).getSinglesStarts());
    }

    @Test
    public void testGetHousingCompletions_FilterByDateRange() {
        String cma = "Toronto";
        String after = "2024-01";
        String before = "2024-12";

        HousingStartsAndCompletionsModel record1 = new HousingStartsAndCompletionsModel(2024, 2, cma,
                10, null, null, null, null, null, null, null, null, null);
        HousingStartsAndCompletionsModel record2 = new HousingStartsAndCompletionsModel(2023, 12, cma,
                15, null, null, null, null, null, null, null, null, null);

        when(startsCompletionsDao.getHousingCompletionsByCma(cma))
                .thenReturn(Arrays.asList(record1, record2));

        List<HousingStartsAndCompletionsModel> results = housingService.getHousingCompletions(cma, after, before);

        assertEquals(1, results.size());
        assertEquals(10, results.get(0).getSinglesStarts());
    }

    @Test
    public void testGetHousingComparison() {
        String city = "Toronto";
        String after = "2024-01";
        String before = "2024-12";

        HousingStartsAndCompletionsModel startsRecord = new HousingStartsAndCompletionsModel(2024, 5, city,
                12, 5, null, null, null, null, null, null, null, null);
        HousingStartsAndCompletionsModel completionsRecord = new HousingStartsAndCompletionsModel(2024, 5, city,
                null, null, null, null, null, 10, 4, null, null, null);

        when(startsCompletionsDao.getHousingStartsByCma(city))
                .thenReturn(Collections.singletonList(startsRecord));
        when(startsCompletionsDao.getHousingCompletionsByCma(city))
                .thenReturn(Collections.singletonList(completionsRecord));

        Map<String, Map<String, List<Map<String, Object>>>> comparison = housingService
                .getHousingComparison(Collections.singletonList(city), after, before);

        Map<String, List<Map<String, Object>>> cityData = comparison.get(city);
        List<Map<String, Object>> starts = cityData.get("starts");
        List<Map<String, Object>> completions = cityData.get("completions");

        assertEquals(1, starts.size());
        assertEquals(1, completions.size());
        assertEquals(2024, starts.get(0).get("year"));
    }

    @Test
    public void testGetHousingStartsDwellingType() {
        String cma = "Toronto";
        String dwellingType = "singles";

        HousingStartsAndCompletionsModel record = new HousingStartsAndCompletionsModel();
        record.setYear(2024);
        record.setMonth(4);
        record.setCma(cma);
        record.setSinglesStarts(123);

        when(startsCompletionsDao.getHousingStartsByCmaAndDwellingType(cma, dwellingType))
              .thenReturn(Collections.singletonList(record));

        List<HousingStartsAndCompletionsModel> result = housingService.getHousingStartsDwellingType(cma, dwellingType);

        assertEquals(1, result.size());
        assertEquals(123, result.get(0).getSinglesStarts());
    }

    @Test
    public void testGetHousingCompletionsDwellingType() {
        String cma = "Toronto";
        String dwellingType = "singles";

        HousingStartsAndCompletionsModel record = new HousingStartsAndCompletionsModel();
        record.setYear(2024);
        record.setMonth(5);
        record.setCma(cma);
        record.setSinglesComplete(234);

        when(startsCompletionsDao.getHousingCompletionsByCmaAndDwellingType(cma, dwellingType))
              .thenReturn(Collections.singletonList(record));

        List<HousingStartsAndCompletionsModel> result = housingService.getHousingCompletionsDwellingType(cma, dwellingType);

        assertEquals(1, result.size());
        assertEquals(234, result.get(0).getSinglesComplete());
    }

    
}
