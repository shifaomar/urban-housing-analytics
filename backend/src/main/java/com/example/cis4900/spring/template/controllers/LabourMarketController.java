package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.trends.LabourMarketService;
import com.example.cis4900.spring.template.trends.models.HousingStartsAndCompletionsModel;
import com.example.cis4900.spring.template.trends.models.LabourMarketModel;
import com.example.cis4900.spring.template.trends.models.ScatterDataModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/labour")
public class LabourMarketController {

    private final LabourMarketService labourService;
    private final HousingProjectService housingService;

    @Autowired 
    public LabourMarketController(LabourMarketService labourService, HousingProjectService housingService) {
        this.labourService = labourService;
        this.housingService = housingService;
    }

    // Endpoint: GET /api/labour/unemployment/{city}?after=YYYY-MM&before=YYYY-MM  <-------------------------- used to fetch the raw data for unemployment 
    // curl -v "http://localhost:8080/api/labour/unemployment/10?after=2024-10&before=2024-10"
    @GetMapping("/unemployment/{city}")
    public ResponseEntity<List<LabourMarketModel>> getUnemploymentData(
            @PathVariable String city,
            @RequestParam(name = "after", required = false) String after,
            @RequestParam(name = "before", required = false) String before) {

        List<LabourMarketModel> data = labourService.getUnemploymentData(city, after, before);
        
        if (data != null && !data.isEmpty()) {
            return new ResponseEntity<>(data, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // Do not use local host on the frontend when calling this endpoint, make sure to use the api string as shown. Look at the frontend components for examples 
    // Endpoint: GET /api/labour/scatter?cities=Toronto,Hamilton&after=YYYY-MM&before=YYYY-MM  <------------------------------ use this endpoint on the frontend to create the scatter plot || data already filtered and ready to be used 
    // curl -v "http://localhost:8080/api/labour/scatter?cities=Toronto,Hamilton&after=2024-10&before=2024-11"

    /*
        The scatterplot API returns a JSON array where each object represents a data point for one city. Each data point includes:

            - city: The name of the city (e.g., "Toronto" or "Hamilton").
            - apartmentStarts: The total number of apartment starts aggregated over the specified time range.
            - unemploymentRate: The calculated average unemployment rate (as a percentage) for that city over the same period.

        This output is designed for a scatterplot visualization where the x‑axis shows housing starts and the y‑axis shows the unemployment rate. Users can directly plug this JSON data into a visualization tool (or chart library) to see how housing activity compares with unemployment across different citie
     */
    @GetMapping("/scatter")
    public ResponseEntity<List<ScatterDataModel>> getScatterPlotData(
            @RequestParam String cities,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) String before) {

        List<String> cityList = Arrays.asList(cities.split(","));
        List<ScatterDataModel> scatterDataList = new ArrayList<>();

        for (String city : cityList) {
            // Retrieve housing starts for the city.
            List<HousingStartsAndCompletionsModel> startsData = housingService.getHousingStarts(city, after, before);
            Integer totalStarts = labourService.aggregateStarts(startsData);

            // Retrieve labour market records for the city.
            List<LabourMarketModel> labourData = labourService.getUnemploymentData(city, after, before);
            Double unemploymentRate = labourService.calculateUnemploymentRate(labourData);

            scatterDataList.add(new ScatterDataModel(city, totalStarts, unemploymentRate));
        }
        return ResponseEntity.ok(scatterDataList);
    }

    
    
}
