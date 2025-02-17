package com.example.cis4900.spring.template.trends;
import com.example.cis4900.spring.template.trends.models.HousingProjectModel;


public interface HousingProjectService {
    public String addHousingData(HousingProjectModel newData);
    public String updateHousingData(HousingProjectModel updated);
    public String deleteAllHousingData();
    public String deleteHousingData(Integer id);
    public Iterable<HousingProjectModel> findCompletedUnits(Integer unitsCompleted);
    // public Long getTotalStarts();

    public Long getTotalHousingProjects();
}
