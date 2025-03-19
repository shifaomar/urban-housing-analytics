package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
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

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EntityScan("com.example.cis4900.spring.template.trends.models")
public class CmaHeatMapDaoTest {

    @Autowired
    private CmaHeatMapDao dao;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @Rollback
    public void testGetAggregatedHousingData_SingleRow() {
        // Insert a single housing record.
        HousingStartsAndCompletionsModel housingRecord = new HousingStartsAndCompletionsModel();
        housingRecord.setYear(2024);
        housingRecord.setMonth(1);
        housingRecord.setCma("Toronto");
        housingRecord.setTotalComplete(1000);
        entityManager.persist(housingRecord);
        entityManager.flush();

        // Set up filtering criteria in YYYYMM format.
        int afterYM = 202401;
        int beforeYM = 202401;

        // Execute the aggregation query.
        List<MonthlyHousingDataDto> results = dao.getAggregatedHousingData("Toronto", afterYM, beforeYM);

        // Verify that one group is returned and that its total_complete equals the inserted value.
        assertThat(results).isNotEmpty();
        assertEquals(1, results.size());
        MonthlyHousingDataDto dto = results.get(0);
        assertEquals(2024, dto.getYear());
        assertEquals(1, dto.getMonth());
        assertEquals(1000, dto.getTotalCompletions());
    }

    @Test
    @Rollback
    public void testGetAggregatedEmploymentData_TwoRows() {
        // Insert two distinct employment records that fall in the same group.
        LabourMarketModel lmRecord1 = new LabourMarketModel();
        lmRecord1.setRecNum(1);  // Assign a unique primary key.
        lmRecord1.setSurveyYear(2024);
        lmRecord1.setSurveyMonth(1);
        lmRecord1.setCma(1); // Assuming 1 corresponds to Toronto.
        lmRecord1.setHourlyEarnings(new BigDecimal("20.00"));
        entityManager.persist(lmRecord1);

        LabourMarketModel lmRecord2 = new LabourMarketModel();
        lmRecord2.setRecNum(2);  // Unique primary key.
        lmRecord2.setSurveyYear(2024);
        lmRecord2.setSurveyMonth(1);
        lmRecord2.setCma(1);
        lmRecord2.setHourlyEarnings(new BigDecimal("40.00"));
        entityManager.persist(lmRecord2);

        entityManager.flush();

        // Set up filtering criteria in YYYYMM format.
        int afterYM = 202401;
        int beforeYM = 202401;

        // Execute the aggregation query.
        List<MonthlyEmploymentDataDto> results = dao.getAggregatedEmploymentData(1, afterYM, beforeYM);

        // Verify that one group is returned and that the average of 20.00 and 40.00 equals 30.00.
        assertThat(results).isNotEmpty();
        assertEquals(1, results.size());
        MonthlyEmploymentDataDto dto = results.get(0);
        assertEquals(2024, dto.getYear());
        assertEquals(1, dto.getMonth());
        // Ensure your MonthlyEmploymentDataDto constructor converts the AVG result properly.
        assertEquals(new BigDecimal("30.00"), dto.getAvgHourlyEarnings());
    }
}
