package com.example.cis4900.spring.template.trends.dao;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface HousingProjectDao extends JpaRepository<HousingProjectModel, Integer> {

    List<HousingProjectModel> findByUnitsCompleted(Integer unitsCompleted);
    

}

