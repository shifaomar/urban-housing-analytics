import React, { useState, useEffect } from "react";
import axios from "axios";
import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip, CartesianGrid, Legend } from "recharts";

interface HeatmapData {
  cma: string;
  month: string;
  totalComplete: number;
  avgHourlyEarnings: number;
}

const CMAHeatmap: React.FC = () => {
  const [data, setData] = useState<HeatmapData[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [filters, setFilters] = useState({ startDate: "2024-01", endDate: "2024-12", cma: "Hamilton" });
  const [error, setError] = useState<string | null>(null);

  const fetchData = async () => {
    try {
      const response = await axios.get(`/api/cma-heatmap`, {
        params: {
          cma: filters.cma,
          after: filters.startDate,
          before: filters.endDate,
        },
      });
  
      // Log the entire response to check the structure
      console.log('Response data:', response.data);
  
      // Ensure the response has both totalCompletions and avgHourlyEarnings
      if (response.data && response.data.housingData) {
        const housingData = response.data.housingData;
  
        const formattedData = housingData.map((entry: any) => ({
          month: `${entry.year}-${String(entry.month).padStart(2, '0')}`, // e.g., "2024-01"
          totalComplete: entry.totalCompletions,
          avgHourlyEarnings: entry.avgHourlyEarnings, // Ensure this is correctly mapped
        }));
  
        setData(formattedData);  // Set the data for the chart
        setLoading(false);
      } else {
        setError("Unexpected data format received.");
        setLoading(false);
      }
    } catch (error) {
      console.error(error);
      setError("Error loading heatmap data.");
      setLoading(false);
    }
  };
  

  useEffect(() => {
    fetchData();
  }, [filters]);

  const handleFilterChange = (filter: string, value: string) => {
    setFilters((prevFilters) => ({ ...prevFilters, [filter]: value }));
  };

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Interactive CMA Housing Heatmap</h2>

      {loading && <p>Loading heatmap data...</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}

      {/* Filters */}
      <div>
        <label>Start Date: </label>
        <input
          type="month"
          value={filters.startDate}
          onChange={(e) => handleFilterChange("startDate", e.target.value)}
        />
        <label> End Date: </label>
        <input
          type="month"
          value={filters.endDate}
          onChange={(e) => handleFilterChange("endDate", e.target.value)}
        />
        <label> CMA: </label>
        <select
          value={filters.cma}
          onChange={(e) => handleFilterChange("cma", e.target.value)}
        >
          <option value="Hamilton">Hamilton</option>
          <option value="Toronto">Toronto</option>
        </select>
      </div>

      {/* Dual-Axis Line Chart Visualization */}
      <ResponsiveContainer width="100%" height={400}>
        <LineChart data={data}>
          <CartesianGrid strokeDasharray="3 3" />
          <XAxis dataKey="month" />
          <YAxis yAxisId="left" />
          <YAxis yAxisId="right" orientation="right" />
          <Tooltip
            formatter={(value: any, name: string, props: any) => {
              const payload = props.payload[0];
              if (payload) {
                const { cma, month, totalComplete, avgHourlyEarnings } = payload;
                return [
                  `${cma} - ${month}`,
                  [
                    `Housing Completions: ${totalComplete}`,
                    `Avg Hourly Earnings: $${avgHourlyEarnings.toFixed(2)}`,
                  ],
                ];
              }
              return ["", ""];
            }}
          />
          <Legend />
          
          {/* Housing Completions Line */}
          <Line
            yAxisId="left"
            type="monotone"
            dataKey="totalComplete"
            stroke="#8884d8"
            name="Housing Completions"
            dot={false}
            activeDot={{ r: 8 }}
          />

          {/* Avg Hourly Earnings Line */}
          <Line
            yAxisId="right"
            type="monotone"
            dataKey="avgHourlyEarnings"
            stroke="#ff7300"
            name="Avg Hourly Earnings"
            dot={false}
            activeDot={{ r: 8 }}
          />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
};

export default CMAHeatmap;
