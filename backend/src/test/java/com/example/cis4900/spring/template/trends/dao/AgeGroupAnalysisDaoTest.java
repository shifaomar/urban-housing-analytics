package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.test.annotation.Rollback;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EntityScan("com.example.cis4900.spring.template.trends.models")
public class AgeGroupAnalysisDaoTest {

    @Autowired
    private LabourMarketDao labourMarketDao;

    @Autowired
    private HousingStartsAndCompletionsDao housingStartsAndCompletionsDao;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @Rollback
    public void testGetAggregatedLabourDataByAgeGroup() {
        // Arrange: Insert labour records.
        LabourMarketModel record1 = new LabourMarketModel();
        record1.setRecNum(1);
        record1.setSurveyYear(2024);
        record1.setSurveyMonth(1);
        record1.setCma(123); // CMA code for testing.
        record1.setAge12(25); // Using age12 as the grouping field.
        entityManager.persist(record1);

        LabourMarketModel record2 = new LabourMarketModel();
        record2.setRecNum(2);
        record2.setSurveyYear(2024);
        record2.setSurveyMonth(1);
        record2.setCma(123);
        record2.setAge12(25);
        entityManager.persist(record2);

        LabourMarketModel record3 = new LabourMarketModel();
        record3.setRecNum(3);
        record3.setSurveyYear(2024);
        record3.setSurveyMonth(1);
        record3.setCma(123);
        record3.setAge12(35);
        entityManager.persist(record3);

        entityManager.flush();

        // Filtering criteria in composite YYYYMM format.
        // Since surveyYear = 2024 and surveyMonth = 1 for all records,
        // the composite date is 202401.
        int afterYM = 202401;
        int beforeYM = 202401;

        // Act: Execute the aggregation query.
        List<Object[]> results = labourMarketDao.getAggregatedLabourDataByAgeGroup(123, afterYM, beforeYM);

        // Assert: Expect two groups – one for age12 value 25 with count 2, and one for age12 value 35 with count 1.
        assertThat(results).isNotEmpty();
        assertEquals(2, results.size(), "There should be two age groups in the result.");

        for (Object[] row : results) {
            Integer ageGroup = (Integer) row[0];
            Long count = (Long) row[1];
            if (ageGroup.equals(25)) {
                assertEquals(2L, count, "Age group 25 should have a count of 2.");
            } else if (ageGroup.equals(35)) {
                assertEquals(1L, count, "Age group 35 should have a count of 1.");
            }
        }
    }

    @Test
    @Rollback
    public void testGetHousingCompletionsByCma() {
        // Arrange: Insert several housing records with different CMA values.
        String cmaToronto = "Toronto";
        String cmaMontreal = "Montreal";

        HousingStartsAndCompletionsModel record1 = new HousingStartsAndCompletionsModel(
                2024, 5, cmaToronto, 10, 10, 10, 10, 40, 5, 5, 5, 5, 20);
        HousingStartsAndCompletionsModel record2 = new HousingStartsAndCompletionsModel(
                2024, 6, cmaToronto, 11, 11, 11, 11, 44, 6, 6, 6, 6, 24);
        HousingStartsAndCompletionsModel record3 = new HousingStartsAndCompletionsModel(
                2024, 7, cmaMontreal, 12, 12, 12, 12, 48, 7, 7, 7, 7, 28);

        entityManager.persist(record1);
        entityManager.persist(record2);
        entityManager.persist(record3);
        entityManager.flush();

        // Act: Retrieve housing completions for "Toronto"
        List<HousingStartsAndCompletionsModel> results = housingStartsAndCompletionsDao.getHousingCompletionsByCma(cmaToronto);

        // Assert:
        // Expecting two records (record1 and record2) for Toronto.
        assertThat(results).isNotNull();
        assertEquals(2, results.size(), "Should return 2 records for Toronto");
        for (HousingStartsAndCompletionsModel record : results) {
            assertEquals(cmaToronto, record.getCma(), "Record's CMA should be Toronto");
        }
    }
}
