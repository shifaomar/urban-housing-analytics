package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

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

    //User Story 6
    @Query("SELECT e.age_12 AS ageGroup, SUM(e.FINALWT) AS totalLaborForce " +
       "FROM EmploymentData e " +
       "WHERE e.prov = :province AND e.cma = :cma " +
       "AND e.survyear BETWEEN :startYear AND :endYear " +
       "GROUP BY e.age_12")
     List<Object[]> getAggregatedLaborForceByAgeGroup(@Param("province") String province, 
                                                 @Param("cma") String cma, 
                                                 @Param("startYear") int startYear, 
                                                 @Param("endYear") int endYear);
    

}

