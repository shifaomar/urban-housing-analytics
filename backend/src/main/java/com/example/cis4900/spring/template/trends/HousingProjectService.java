package com.example.cis4900.spring.template.trends;
import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.EmploymentDataModel;


import java.util.List;
import java.util.Map;




public interface HousingProjectService {
    public String addHousingData(HousingProjectModel newData);
    public String updateHousingData(HousingProjectModel updated);
    public String deleteAllHousingData();
    public String deleteHousingData(Integer id);
    public Iterable<HousingProjectModel> findCompletedUnits(Integer unitsCompleted);
    // public Long getTotalStarts();

    public Long getTotalHousingProjects();

    /* User Story 2 services */
    Map<String, Map<String, List<Map<String, Object>>>> getHousingComparison(List<String> cities, String after, String before);

    /* User Story 3 Services */
    List<HousingStartsAndCompletionsModel> getHousingStarts(String cma, String after, String before);
    List<HousingStartsAndCompletionsModel> getHousingCompletions(String cma, String after, String before);
    List<HousingStartsAndCompletionsModel> getHousingStartsDwellingType(String cma, String dwellingType);
    List<HousingStartsAndCompletionsModel> getHousingCompletionsDwellingType(String cma, String dwellingType);
    
    //User Story 6
    Map<String, Object> getEmploymentAndHousingData(List<String> cities, String after, String before);




}
