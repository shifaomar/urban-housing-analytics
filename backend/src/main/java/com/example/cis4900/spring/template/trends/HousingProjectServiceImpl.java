package com.example.cis4900.spring.template.trends;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.dao.HousingProjectDao;
import com.example.cis4900.spring.template.trends.dao.HousingStartsAndCompletionsDao;
import com.example.cis4900.spring.template.trends.models.EmploymentDataModel;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public List<HousingStartsAndCompletionsModel> getHousingStarts(String cma, String after, String before)
    {
        List<HousingStartsAndCompletionsModel> list = startsCompletionsDao.getHousingStartsByCma(cma);

        if( after != null && before != null)
        {
            int afterInt = Integer.parseInt(after.replace("-", ""));
            int beforeInt = Integer.parseInt(before.replace("-", ""));
            list = list.stream().filter(record -> {
                int recordYM = record.getYear() * 100 + record.getMonth();
                return recordYM >= afterInt && recordYM <= beforeInt;
            }).collect(Collectors.toList());
        }
        return list;
    }

    @Override 
    public List<HousingStartsAndCompletionsModel> getHousingCompletions(String cma, String after, String before)
    {
        List<HousingStartsAndCompletionsModel> list = startsCompletionsDao.getHousingCompletionsByCma(cma);

        if( after != null && before != null)
        {
            int afterInt = Integer.parseInt(after.replace("-", ""));
            int beforeInt = Integer.parseInt(before.replace("-", ""));
            list = list.stream().filter(record -> {
                int recordYM = record.getYear() * 100 + record.getMonth();
                return recordYM >= afterInt && recordYM <= beforeInt;
            }).collect(Collectors.toList());
        }
        return list;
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

    /* User Story 2 Implementations */

    // example: curl "http://localhost:3000/api/housings/comparison?cities=Toronto&after=2024-10&before=2024-11" -->
    // {Toronto: { completions: [{ year: 2024, month: 10, .... } { year: 2024, month: 11 }], starts: {year: 2024, month: 10}, {year: 2024, month 11}] } }
    @Override
    public Map<String, Map<String, List<Map<String, Object>>>> getHousingComparison(List<String> cities, String after, String before) {
        Map<String, Map<String, List<Map<String, Object>>>> comparison = new HashMap<>();
        for (String city : cities) {
            List<HousingStartsAndCompletionsModel> fullStarts = getHousingStarts(city, after, before);
            List<HousingStartsAndCompletionsModel> fullCompletions = getHousingCompletions(city, after, before);

            List<Map<String, Object>> starts = fullStarts.stream().map(record -> {
                Map<String, Object> map = new HashMap<>();
                map.put("year", record.getYear());
                map.put("month", record.getMonth());
                map.put("singlesStarts", record.getSinglesStarts());
                map.put("semisStarts", record.getSemisStarts());
                map.put("rowStarts", record.getRowStarts());
                map.put("aptOtherStarts", record.getAptOtherStarts());
                map.put("totalStarts", record.getTotalStarts());
                return map;
            }).collect(Collectors.toList());

            List<Map<String, Object>> completions = fullCompletions.stream().map(record -> {
                Map<String, Object> map = new HashMap<>();
                map.put("year", record.getYear());
                map.put("month", record.getMonth());
                map.put("singlesComplete", record.getSinglesComplete());
                map.put("semisComplete", record.getSemisComplete());
                map.put("rowComplete", record.getRowComplete());
                map.put("aptOtherComplete", record.getAptOtherComplete());
                map.put("totalComplete", record.getTotalComplete());
                return map;
            }).collect(Collectors.toList());

            Map<String, List<Map<String, Object>>> cityData = new HashMap<>();
            cityData.put("starts", starts);
            cityData.put("completions", completions);
            comparison.put(city, cityData);
        }
        return comparison;
    }

    //User story 6
    @Override
    public Map<String, Object> getEmploymentAndHousingData(List<String> cities, String after, String before) {
        // Step 1: Get employment data aggregated by age group
        List<Object[]> employmentResults = startsCompletionsDao.getAggregatedEmploymentByAgeGroup(cities, after, before);

        List<Map<String, Object>> employmentData = employmentResults.stream().map(obj -> {
            Map<String, Object> map = new HashMap<>();
            map.put("year", obj[0]);
            map.put("month", obj[1]);
            map.put("ageGroup", obj[2]);
            map.put("labourForce", obj[3]);
            return map;
        }).collect(Collectors.toList());

        // Step 2: Get housing completions
        Map<String, Map<String, List<Map<String, Object>>>> housingCompletionData = getHousingComparison(cities, after, before);

        // Step 3: Combine both datasets
        Map<String, Object> combinedData = new HashMap<>();
        combinedData.put("employmentData", employmentData);
        combinedData.put("housingCompletions", housingCompletionData);

        return combinedData;
    }

}