package com.example.cis4900.spring.template.controllers;

import com.example.cis4900.spring.template.trends.CmaHeatMapService;
import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CmaHeatMapController {

    private final CmaHeatMapService cmaHeatmapService;

    @Autowired
    public CmaHeatMapController(CmaHeatMapService cmaHeatmapService) {
        this.cmaHeatmapService = cmaHeatmapService;
    }

    /**
     * GET /api/cma-heatmap
     * Query parameters:
     *  - after: starting date in YYYY-MM format.
     *  - before: ending date in YYYY-MM format.
     *  - cma: CMA filter (e.g., "Toronto" or "Hamilton").
     *
     * Returns a composite DTO containing aggregated monthly housing and employment data.
     */
    @GetMapping("/cma-heatmap")
    public ResponseEntity<?> getCmaHeatmapData(
            @RequestParam String after,
            @RequestParam String before,
            @RequestParam String cma) {
        try {
            CmaHeatMapDto dto = cmaHeatmapService.getCmaHeatmapData(after, before, cma);
            return ResponseEntity.ok(dto);
        } catch (IllegalArgumentException e) {
            // Return a 400 Bad Request with the error message if input validation fails.
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // For any unexpected errors, return a 500 Internal Server Error.
            return ResponseEntity.status(500).body("An error occurred while processing the request.");
        }
    }
    
}
