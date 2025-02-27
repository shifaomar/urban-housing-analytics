package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.HousingProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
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


    /* User Story 3 endpoints */
    @GetMapping("/starts/{cma}")
    public List<HousingStartsAndCompletionsModel> getHousingStartsByCma(@PathVariable String cma) 
    {
        List<HousingStartsAndCompletionsModel> results =  service.getHousingStarts(cma);
        return results;
    }

    @GetMapping("/completions/{cma}")
    public List<HousingStartsAndCompletionsModel> getHousingCompletionsByCma(@PathVariable String cma)
    {
        List<HousingStartsAndCompletionsModel> results =  service.getHousingCompletions(cma);
        return results;
    }

    @GetMapping("/starts/{cma}/{dwellingType}") // need to modify due to dwelling type
    public List<HousingStartsAndCompletionsModel> getHousingStartsByCmaAndDwellingType(@PathVariable String cma, @PathVariable String dwellingType)
    {
        List<HousingStartsAndCompletionsModel> results = service.getHousingStartsDwellingType(cma, dwellingType);
        return results;
    }

    @GetMapping("/completions/{cma}/{dwellingType}") // need to modify due to dwelling type
    public List<HousingStartsAndCompletionsModel> getHousingCompletionsByCmaAndDwellingType(@PathVariable String cma, @PathVariable String dwellingType)
    {
        List<HousingStartsAndCompletionsModel> results = service.getHousingCompletionsDwellingType(cma, dwellingType);
        return results;
    }

    // @GetMapping("/starts/{cma}")
    // public String testEndpoint(@PathVariable String cma) {
    //     return "Hello from " + cma;
    // }





}
