package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.models.HousingProjectModel;
import com.example.cis4900.spring.template.trends.HousingProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/housing")
public class HousingProjectController {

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


}
