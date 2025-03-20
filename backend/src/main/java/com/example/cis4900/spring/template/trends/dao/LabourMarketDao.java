package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.LabourMarketModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LabourMarketDao extends JpaRepository<LabourMarketModel, Integer> {

       @Query("SELECT l FROM LabourMarketModel l " +
           "WHERE l.cma = :cma " +
           "AND (l.surveyYear * 100 + l.surveyMonth) BETWEEN :afterYM AND :beforeYM")
       List<LabourMarketModel> getUnemploymentDataInRange(@Param("cma") Integer cma,
                                                         @Param("afterYM") Integer afterYM,
                                                         @Param("beforeYM") Integer beforeYM);

       @Query("SELECT l.age12 AS ageGroup, COUNT(l) AS count " +
              "FROM LabourMarketModel l " +
              "WHERE l.cma = :cma " +
              "AND (l.surveyYear * 100 + l.surveyMonth) BETWEEN :afterYM AND :beforeYM " +
              "GROUP BY l.age12")
       List<Object[]> getAggregatedLabourDataByAgeGroup(@Param("cma") Integer cma,
                                                 @Param("afterYM") Integer afterYM,
                                                 @Param("beforeYM") Integer beforeYM);

}
