package com.example.cis4900.spring.template.trends.dao;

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
        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel();
        model.setYear(2024);
        model.setMonth(1);
        model.setCma("Toronto");
        model.setSinglesStarts(500);

        dao.save(model);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingStartsByCma("Toronto");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getCma()).isEqualTo("Toronto");
    }

    @Test
    public void testGetHousingCompletionsByCma() {
        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel();
        model.setYear(2024);
        model.setMonth(1);
        model.setCma("Toronto");
        model.setSinglesStarts(500);

        dao.save(model);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingCompletionsByCma("Toronto");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getCma()).isEqualTo("Toronto");
    }


    @Test
    public void testGetHousingStartsByCmaAndDwellingType() {
        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel();
        model.setYear(2024);
        model.setMonth(2);
        model.setCma("Toronto");
        model.setSinglesStarts(100); 
        dao.save(model);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingStartsByCmaAndDwellingType("Toronto", "singles");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getSinglesStarts()).isEqualTo(100);
    }

    @Test
    public void testGetHousingCompletionsByCmaAndDwellingType() {

        HousingStartsAndCompletionsModel model = new HousingStartsAndCompletionsModel();
        model.setYear(2024);
        model.setMonth(3);
        model.setCma("Toronto");
        model.setSinglesComplete(80);  

        dao.save(model);

        List<HousingStartsAndCompletionsModel> results = dao.getHousingCompletionsByCmaAndDwellingType("Toronto", "singles");

        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getSinglesComplete()).isEqualTo(80);
    }


}
