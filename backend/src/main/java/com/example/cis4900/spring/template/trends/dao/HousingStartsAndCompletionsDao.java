package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HousingStartsAndCompletionsDao extends JpaRepository<HousingStartsAndCompletionsModel, Object> {


    /* User Story 2 DAO's */
    List<HousingStartsAndCompletionsModel> getHousingStartsByCma(String cma);
    List<HousingStartsAndCompletionsModel> getHousingCompletionsByCma(String cma);

    @Query("SELECT h FROM HousingStartsAndCompletionsModel h WHERE h.cma = :cma AND " +
           "((:dwellingType = 'singles' AND h.singlesStarts IS NOT NULL) OR " +
           "(:dwellingType = 'semis' AND h.semisStarts IS NOT NULL) OR " +
           "(:dwellingType = 'row' AND h.rowStarts IS NOT NULL) OR " +
           "(:dwellingType = 'apartments' AND h.aptOtherStarts IS NOT NULL))")
    List<HousingStartsAndCompletionsModel> getHousingStartsByCmaAndDwellingType(@Param("cma") String cma, @Param("dwellingType") String dwellingType);

    @Query("SELECT h FROM HousingStartsAndCompletionsModel h WHERE h.cma = :cma AND " +
           "((:dwellingType = 'singles' AND h.singlesComplete IS NOT NULL) OR " +
           "(:dwellingType = 'semis' AND h.semisComplete IS NOT NULL) OR " +
           "(:dwellingType = 'row' AND h.rowComplete IS NOT NULL) OR " +
           "(:dwellingType = 'apartments' AND h.aptOtherComplete IS NOT NULL))")
    List<HousingStartsAndCompletionsModel> getHousingCompletionsByCmaAndDwellingType(@Param("cma") String cma, @Param("dwellingType") String dwellingType);


    @Query("SELECT h FROM HousingStartsAndCompletionsModel h " +
           "WHERE h.cma = :cma " +
           "AND (h.year * 100 + h.month) BETWEEN :afterYM AND :beforeYM")
    List<HousingStartsAndCompletionsModel> getHousingCompletionsInRange(
            @Param("cma") String cma,
            @Param("afterYM") Integer afterYM,
            @Param("beforeYM") Integer beforeYM);

    /* ✅ Fetch Average Hourly Earnings within a Date Range */
    @Query("SELECT l.surveyYear AS year, l.surveyMonth AS month, AVG(l.hourlyEarnings) AS avgHourlyEarnings " +
           "FROM LabourMarketModel l " +
           "WHERE l.cma = :cma " +
           "AND (l.surveyYear * 100 + l.surveyMonth) BETWEEN :afterYM AND :beforeYM " +
           "GROUP BY l.surveyYear, l.surveyMonth " +
           "ORDER BY l.surveyYear DESC, l.surveyMonth DESC")
    List<Object[]> getAverageHourlyEarningsInRange(
            @Param("cma") String cma,
            @Param("afterYM") Integer afterYM,
            @Param("beforeYM") Integer beforeYM);
    

}

