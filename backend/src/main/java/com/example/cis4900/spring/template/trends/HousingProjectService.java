package com.example.cis4900.spring.template.trends;
import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;

import java.util.List;



public interface HousingProjectService {
    public String addHousingData(HousingProjectModel newData);
    public String updateHousingData(HousingProjectModel updated);
    public String deleteAllHousingData();
    public String deleteHousingData(Integer id);
    public Iterable<HousingProjectModel> findCompletedUnits(Integer unitsCompleted);
    // public Long getTotalStarts();

    public Long getTotalHousingProjects();

    /* User Story 3 Services */
    List<HousingStartsAndCompletionsModel> getHousingStarts(String cma);
    List<HousingStartsAndCompletionsModel> getHousingCompletions(String cma);
    List<HousingStartsAndCompletionsModel> getHousingStartsDwellingType(String cma, String dwellingType);
    List<HousingStartsAndCompletionsModel> getHousingCompletionsDwellingType(String cma, String dwellingType);

}
