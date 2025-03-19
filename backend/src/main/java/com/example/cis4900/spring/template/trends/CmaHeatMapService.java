package com.example.cis4900.spring.template.trends;

import com.example.cis4900.spring.template.trends.dto.heatmap.CmaHeatMapDto;

public interface CmaHeatMapService {
    /**
     * Retrieves aggregated housing completions and employment metrics for a given CMA and date range.
     * 
     * @param after the start date in YYYY-MM format.
     * @param before the end date in YYYY-MM format.
     * @param cma the CMA code as a String.
     * @return a composite DTO containing monthly aggregated housing and employment data.
     */
    CmaHeatMapDto getCmaHeatmapData(String after, String before, String cma);
}
