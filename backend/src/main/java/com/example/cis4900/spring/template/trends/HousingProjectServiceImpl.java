package com.example.cis4900.spring.template.trends;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.dao.HousingProjectDao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HousingProjectServiceImpl implements HousingProjectService {

   @Autowired
   private HousingProjectDao housingDao;

   @Override
   public String addHousingData(HousingProjectModel newData)
   {
        try {
            housingDao.save(newData);
        } catch(Exception e) {
            return e.getMessage();            
        }

        return "Housing Data Saved";
   }

   @Override
   public String updateHousingData(HousingProjectModel updated)
   {
        try {
            housingDao.save(updated);
        } catch (Exception e) {
            return e.getMessage();
        }

        return "Housing Data Updated";
   }

   @Override
   public String deleteAllHousingData() 
   {
        try {
            housingDao.deleteAll();
            return "All entries deleted";
        } catch (Exception e) {
            return e.getMessage();
        }
   }

    @Override
    public String deleteHousingData(Integer id)
    {
        try {
            housingDao.deleteById(id);
            return (id + " Deleted");
        } catch (Exception e) {
            return e.getMessage();
        }

   }

   

   @Override
   public Iterable<HousingProjectModel> findCompletedUnits(Integer unitsCompleted)
   {
        return housingDao.findByUnitsCompleted(unitsCompleted);
   }

   @Override
   public Long getTotalHousingProjects() 
   {
        return housingDao.count();
   }

//    @Override
//    public Long getTotalStarts() {
//     // return startsData.
//    }

}
