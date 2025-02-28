package com.example.cis4900.spring.template.trends.doa;

import com.example.cis4900.spring.template.trends.dao.HousingStartsAndCompletionsDao;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import java.util.List;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.autoconfigure.domain.EntityScan;



@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@EntityScan("com.example.cis4900.spring.template.trends.models")
public class HousingStartsAndCompletionsDaoTest {

    @Autowired
    private HousingStartsAndCompletionsDao dao;

    @Test
    public void testGetHousingStartsByCma() {
        HousingStartsAndCompletionsModel record = new HousingStartsAndCompletionsModel();
        record.setYear(2024);
        record.setMonth(1);
        record.setCma("Toronto");
        record.setSinglesStarts(500);

        dao.save(record);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingStartsByCma("Toronto");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getCma()).isEqualTo("Toronto");
    }

    @Test
    public void testGetHousingCompletionsByCma() {
        HousingStartsAndCompletionsModel record = new HousingStartsAndCompletionsModel();
        record.setYear(2024);
        record.setMonth(1);
        record.setCma("Toronto");
        record.setSinglesStarts(500);

        dao.save(record);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingCompletionsByCma("Toronto");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getCma()).isEqualTo("Toronto");
    }
}
