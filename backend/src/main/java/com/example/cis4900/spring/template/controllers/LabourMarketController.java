package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.HousingProjectService;
import com.example.cis4900.spring.template.trends.LabourMarketService;
import com.example.cis4900.spring.template.trends.dto.AgeGroupAnalysisDto;
import com.example.cis4900.spring.template.trends.dto.CmaHeatmapDto;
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
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/labour")
public class LabourMarketController {

    private final LabourMarketService labourService;
    private final HousingProjectService housingService;
    private final HousingProjectService cmaHeatmapService;

    @Autowired 
    public LabourMarketController(LabourMarketService labourService, HousingProjectService housingService) {
        this.labourService = labourService;
        this.housingService = housingService;
        this.cmaHeatmapService = cmaHeatmapService;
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

    
    // New endpoint for Age Group Analysis using DTO:
    // Endpoint: GET /api/labour/analysis/age-group?city=Toronto&after=YYYY-MM&before=YYYY-MM
    // endpoint only calls one cma at a time, must call either Toronto or Hamilton 

    /*
     
     labourData: A map where keys (1–12) represent age groups, and values are the count of labour market records for each group.

        - {1: '15 to 19 years', 2: '20 to 24 years', 3: '25 to 29 years', 4: '30 to 34 years', 5: '35 to 39 years', 6: '40 to 44 years', 7: '45 to 49 years', 8: '50 to 54 years', 9: '55 to 59 years', 10: '60 to 64 years', 11: '65 to 69 years', 12: '70 and over'}

     housingData: An array of monthly housing completions.
        - year: The year of the data.
        - month: The month of the data.
        - completions: The number of housing completions recorded for that month. 

        example output: 
        curl "http://localhost:8080/api/labour/analysis/age-group?city=Toronto&after=2024-10&before=2024-11"
        {"labourData":{"1":853,"2":898,"3":936,"4":866,"5":914,"6":944,"7":864,"8":1008,"9":954,"10":951,"11":786,"12":1792},"housingData":[{"year":2024,"month":10,"completions":2364},{"year":2024,"month":11,"completions":1406}]}

     */
    @GetMapping("/analysis/age-group")
    public ResponseEntity<AgeGroupAnalysisDto> getAgeGroupAnalysis(
            @RequestParam String city,
            @RequestParam String after,
            @RequestParam String before) {
        try {
            Map<Integer, Long> aggregatedLabourData = labourService.getLabourDataGroupedByAge(city, after, before);
            List<HousingStartsAndCompletionsModel> completionsData = housingService.getHousingCompletions(city, after, before);
            List<AgeGroupAnalysisDto.MonthlyHousingData> monthlyHousingData = completionsData.stream()
                    .map(record -> new AgeGroupAnalysisDto.MonthlyHousingData(record.getYear(), record.getMonth(), record.getTotalComplete()))
                    .collect(Collectors.toList());
            AgeGroupAnalysisDto dto = new AgeGroupAnalysisDto(aggregatedLabourData, monthlyHousingData);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
    //Userstory 8
    @GetMapping("/cma-heatmap")
    public ResponseEntity<CmaHeatmapDto> getCmaHeatmap(
        @RequestParam String city,
        @RequestParam String after,  // Format: YYYY-MM
        @RequestParam String before  // Format: YYYY-MM
    ) {
        try {
            // Get the raw employment data as List<Object[]>
            List<Object[]> employmentDataRaw = cmaHeatmapService.getEmploymentData(city, after, before);

            // Map the raw data to List<MonthlyEmploymentData>
            List<CmaHeatmapDto.MonthlyEmploymentData> employmentData = employmentDataRaw.stream()
                .map(data -> new CmaHeatmapDto.MonthlyEmploymentData(
                    (Integer) data[0],   // Year
                    (Integer) data[1],   // Month
                    BigDecimal avgHourlyEarnings = null;
                    if (data[2] instanceof Number) {
                        avgHourlyEarnings = new BigDecimal(((Number) data[2]).toString());
                    } else if (data[2] instanceof String) {
                        avgHourlyEarnings = new BigDecimal((String) data[2]);
                    }
                ))
                .collect(Collectors.toList());

            // Get the housing data as List<MonthlyHousingData> (no change to this part)
            List<CmaHeatmapDto.MonthlyHousingData> housingData = cmaHeatmapService.getHousingCompletions(city, after, before);

            // Create the DTO and return it
            CmaHeatmapDto dto = new CmaHeatmapDto(employmentData, housingData);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().build();
        }
    }
   
}
