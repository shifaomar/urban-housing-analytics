package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HousingStartsAndCompletionsDao extends JpaRepository<HousingStartsAndCompletionsModel, Integer> {


    /* User Story 3 DAO's */
    List<HousingStartsAndCompletionsModel> getHousingStartsByCma(String cma);
    List<HousingStartsAndCompletionsModel> getHousingCompletionsByCma(String cma);
    List<HousingStartsAndCompletionsModel> getHousingStartsByCmaAndDwellingType(String cma, String dwellingType);
    List<HousingStartsAndCompletionsModel> getHousingCompletionsByCmaAndDwellingType(String cma, String dwellingType);


    

}

