package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.EmploymentDataModel;

import org.springframework.data.jpa.repository.JpaRepository;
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


    @Query("SELECT e.year AS year, " +
           "e.month AS month, " +
           "e.age12 AS ageGroup, " +
           "SUM(e.labourForce) AS totalLabourForce " +
           "FROM EmploymentDataModel e " +
           "WHERE e.cma IN :cmas " +
           "AND CONCAT(e.year, '-', LPAD(e.month, 2, '0')) >= :after " +
           "AND CONCAT(e.year, '-', LPAD(e.month, 2, '0')) <= :before " +
           "AND e.labourForce IS NOT NULL " +  // Optional: filter out nulls if needed
           "GROUP BY e.year, e.month, e.age12 " +
           "ORDER BY e.year ASC, e.month ASC")
       List<Object[]> getAggregatedEmploymentByAgeGroup(@Param("cmas") List<String> cmas,
                                                        @Param("after") String after,
                                                        @Param("before") String before);



    
}

