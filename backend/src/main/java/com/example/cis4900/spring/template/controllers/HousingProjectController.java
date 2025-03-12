package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.HousingProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;




@RestController
@RequestMapping("/api/housings")
public class HousingProjectController {

    @Autowired
    private HousingProjectService service;


    @Autowired
    HousingProjectController(HousingProjectService service)
    {
        this.service = service;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addHousingData(@RequestBody HousingProjectModel newData)
    {
        String result = service.addHousingData(newData);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PutMapping("/update")
    public ResponseEntity<String> updateHousingData(@RequestBody HousingProjectModel updated)
    {
        String result = service.updateHousingData(updated);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    } 

        // public String deleteHousingData(HousingProjectModel delete)

    @DeleteMapping("delete/All")
    public ResponseEntity<String> deleteAllHousingData() 
    {
        String result = service.deleteAllHousingData();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);
    }

    @DeleteMapping("delete/{id}")
    public ResponseEntity<String> deleteHousingData(@PathVariable Integer id)
    {
        String result = service.deleteHousingData(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(result);

    }

    @GetMapping("get/starts")
    public ResponseEntity<Iterable<HousingProjectModel>> getTotalStarts(@RequestParam(required = false) Integer unitsCompleted)
    {

        if(unitsCompleted != null) 
        {
            Iterable<HousingProjectModel> data = service.findCompletedUnits(unitsCompleted);
            return ResponseEntity.ok(data);
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/get/total")
    public ResponseEntity<Long> getTotalHousingProjects() 
    {
        Long total = service.getTotalHousingProjects();
        return ResponseEntity.ok(total);
    }

    /* User Story 2 endpoints */

    // curl -v "http://localhost:3000/api/housings/comparison?cities=Toronto,Hamilton&after=2024-01&before=2024-12"
    @GetMapping("/comparison")
    public Object getHousingComparison(@RequestParam(name = "cities") String cities, @RequestParam(name = "after", required = false) String after, @RequestParam(name = "before", required = false) String before )
    {
        List<String> cityList = Arrays.asList(cities.split(","));
        return service.getHousingComparison(cityList, after, before);
    }

    // curl -v "http://localhost:3000/api/housings/starts/Toronto?after=2024-01&before=2024-12"
    // or curl -v "http://localhost:3000/api/housings/starts/Toronto"
    @GetMapping("/starts/{cma}")
    public List<HousingStartsAndCompletionsModel> getHousingStartsByCma(@PathVariable String cma,@RequestParam(name = "after", required = false) String after, @RequestParam(name = "before", required = false) String before) 
    {
        List<HousingStartsAndCompletionsModel> results =  service.getHousingStarts(cma, after, before);
        return results;
    }

    // curl -v "http://localhost:3000/api/housings/completions/Toronto?after=2024-01&before=2024-12"
    // or curl -v "http://localhost:3000/api/housings/completions/Toronto"
    @GetMapping("/completions/{cma}")
    public List<HousingStartsAndCompletionsModel> getHousingCompletionsByCma(@PathVariable String cma, @RequestParam(name = "after", required = false) String after, @RequestParam(name = "before", required = false) String before)
    {
        List<HousingStartsAndCompletionsModel> results =  service.getHousingCompletions(cma, after, before);
        return results;
    }


    /* User Story 3 endpoints */

    // curl -v "http://localhost:3000/api/housings/starts/Toronto/singles"
    @GetMapping("/starts/{cma}/{dwellingType}") 
    public List<HousingStartsAndCompletionsModel> getHousingStartsByCmaAndDwellingType(@PathVariable String cma, @PathVariable String dwellingType)
    {
        List<HousingStartsAndCompletionsModel> results = service.getHousingStartsDwellingType(cma, dwellingType);
        return results;
    }

    // curl -v "http://localhost:3000/api/housings/completions/Toronto/singles"
    @GetMapping("/completions/{cma}/{dwellingType}") 
    public List<HousingStartsAndCompletionsModel> getHousingCompletionsByCmaAndDwellingType(@PathVariable String cma, @PathVariable String dwellingType)
    {
        List<HousingStartsAndCompletionsModel> results = service.getHousingCompletionsDwellingType(cma, dwellingType);
        return results;
    }

    // user story 4 endpoints 

    //user story 6 endpoints
   // Endpoint to get aggregated employment data and housing completions
    // curl -v "http://localhost:3000/api/housings/combined-data/Toronto?after=2024-01&before=2024-12"
    @GetMapping("/combined-data/{city}")
    public ResponseEntity<Object> getCombinedData(@PathVariable String city, 
                                                @RequestParam(name = "after", required = false) String after, 
                                                @RequestParam(name = "before", required = false) String before) {
        // Validate date range format (ensure "after" and "before" are provided)
        if (after == null || before == null) {
            return ResponseEntity.badRequest().body("Both 'after' and 'before' dates must be provided.");
        }

        // Parse the year from the 'after' and 'before' dates
        int startYear = Integer.parseInt(after.split("-")[0]);
        int endYear = Integer.parseInt(before.split("-")[0]);

        // Call the service layer to get the combined data from DAO
        List<Object[]> combinedData = service.getCombinedDataByCityAndDateRange(city, startYear, endYear);

        // If data is found, return it, else return a bad request
        if (combinedData != null && !combinedData.isEmpty()) {
            return ResponseEntity.ok(combinedData);
        } else {
            return ResponseEntity.badRequest().body("No data found for the specified city or date range.");
        }
    }
}
