package com.example.cis4900.spring.template.trends;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.dao.HousingProjectDao;
import com.example.cis4900.spring.template.trends.dao.HousingStartsAndCompletionsDao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class HousingProjectServiceImpl implements HousingProjectService {

   @Autowired
   private HousingProjectDao housingDao;

   @Autowired
   private HousingStartsAndCompletionsDao startsCompletionsDao;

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

   /* User Story 3 Implementations*/

   @Override 
   public List<HousingStartsAndCompletionsModel> getHousingStarts(String cma)
   {
        return startsCompletionsDao.getHousingStartsByCma(cma);
   }

   @Override 
   public List<HousingStartsAndCompletionsModel> getHousingCompletions(String cma)
   {
        return startsCompletionsDao.getHousingCompletionsByCma(cma);
   }

   @Override
   public List<HousingStartsAndCompletionsModel> getHousingStartsDwellingType(String cma, String dwellingType)
    {
       return startsCompletionsDao.getHousingStartsByCmaAndDwellingType(cma, dwellingType);
    }
    
    @Override
    public List<HousingStartsAndCompletionsModel> getHousingCompletionsDwellingType(String cma, String dwellingType)
    {
        return startsCompletionsDao.getHousingCompletionsByCmaAndDwellingType(cma, dwellingType);
    }

}