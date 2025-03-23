package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto;
import com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * DAO for aggregating data for the CMA Heatmap.
 * Provides two queries:
 * 1. Aggregated housing data: sums total housing completions grouped by year and month.
 * 2. Aggregated employment data: averages hourly earnings grouped by survey year and month.
 */
@Repository
public interface CmaHeatMapDao extends JpaRepository<HousingStartsAndCompletionsModel, Long> {

    /**
     * Aggregates housing completions from the HousingStartsAndCompletionsModel.
     *
     * @param cma the Census Metropolitan Area filter (as a string)
     * @param afterYM lower bound of the date range (inclusive), in YYYYMM integer format
     * @param beforeYM upper bound of the date range (inclusive), in YYYYMM integer format
     * @return a list of MonthlyHousingDataDto objects
     */
       @Query("SELECT new com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyHousingDataDto(h.year, h.month, SUM(h.totalComplete)) " +
           "FROM HousingStartsAndCompletionsModel h " +
           "WHERE h.cma = :cma " +
           "AND (h.year * 100 + h.month) BETWEEN :afterYM AND :beforeYM " +
           "GROUP BY h.year, h.month " +
           "ORDER BY h.year, h.month")
       List<MonthlyHousingDataDto> getAggregatedHousingData(
            @Param("cma") String cma,
            @Param("afterYM") Integer afterYM,
            @Param("beforeYM") Integer beforeYM);

    /**
     * Aggregates employment data (average hourly earnings) from the LabourMarketModel.
     *
     * @param cmaInt the Census Metropolitan Area code (as an integer)
     * @param afterYM lower bound of the date range (inclusive), in YYYYMM integer format
     * @param beforeYM upper bound of the date range (inclusive), in YYYYMM integer format
     * @return a list of MonthlyEmploymentDataDto objects
     */
       @Query("SELECT new com.example.cis4900.spring.template.trends.dto.heatmap.MonthlyEmploymentDataDto(" +
              "l.surveyYear, l.surveyMonth, AVG(l.hourlyEarnings) / 100) " +
              "FROM LabourMarketModel l " +
              "WHERE l.cma = :cmaInt " +
              "AND (l.surveyYear * 100 + l.surveyMonth) BETWEEN :afterYM AND :beforeYM " +
              "GROUP BY l.surveyYear, l.surveyMonth " +
              "ORDER BY l.surveyYear, l.surveyMonth")
       List<MonthlyEmploymentDataDto> getAggregatedEmploymentData(
        @Param("cmaInt") Integer cmaInt,
        @Param("afterYM") Integer afterYM,
        @Param("beforeYM") Integer beforeYM);

}
