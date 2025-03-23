import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
  Legend
} from "recharts";

interface HeatmapData {
  cma: string;
  month: string;
  totalComplete: number;
  avgHourlyEarnings: number;
}

interface HousingEntry {
  year: number;
  month: number;
  totalCompletions: number;
}

interface EmploymentEntry {
  year: number;
  month: number;
  avgHourlyEarnings: number;
}

interface CustomTooltipProps {
  active?: boolean;
  payload?: Array<{ payload: HeatmapData }>;
}

// Custom Tooltip Component
const CustomTooltip: React.FC<CustomTooltipProps> = ({ active, payload }) => {
  if (active && payload && payload.length) {
    const data = payload[0].payload;
    return (
      <div
        style={{
          backgroundColor: "white",
          border: "1px solid #ccc",
          padding: "10px"
        }}
      >
        <p style={{ margin: 0 }}>{`${data.cma} - ${data.month}`}</p>
        <p style={{ margin: 0 }}>{`Housing Completions: ${data.totalComplete}`}</p>
        <p style={{ margin: 0 }}>{`Avg Hourly Earnings: $${data.avgHourlyEarnings.toFixed(2)}`}</p>
      </div>
    );
  }
  return null;
};

const CMAHeatmap: React.FC = () => {
  const [data, setData] = useState<HeatmapData[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [filters, setFilters] = useState({ startDate: "2024-01", endDate: "2024-12", cma: "Hamilton" });
  const [error, setError] = useState<string | null>(null);

  // Array of month names for nicer formatting.
  const monthNames = [
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
  ];

  const fetchData = async () => {
    try {
      const response = await axios.get(`/api/cma-line-chart`, {
        params: {
          cma: filters.cma,
          after: filters.startDate,
          before: filters.endDate,
        },
      });

      console.log("Response data:", response.data);

      if (response.data && response.data.housingData && response.data.employmentData) {
        const housingData: HousingEntry[] = response.data.housingData;
        const employmentData: EmploymentEntry[] = response.data.employmentData;

        // Merge housing and employment data by matching year and month.
        const formattedData = housingData.map((housingEntry) => {
          const matchingEmployment = employmentData.find(
            (emp) => emp.year === housingEntry.year && emp.month === housingEntry.month
          );
          return {
            cma: filters.cma,
            // Format month as "October 2024" rather than "2024-10"
            month: `${monthNames[housingEntry.month - 1]} ${housingEntry.year}`,
            totalComplete: housingEntry.totalCompletions,
            avgHourlyEarnings: matchingEmployment ? matchingEmployment.avgHourlyEarnings : 0,
          };
        });

        setData(formattedData);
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
          <Tooltip content={<CustomTooltip />} />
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
