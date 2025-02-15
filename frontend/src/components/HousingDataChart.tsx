import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  ResponsiveContainer
} from "recharts";

interface HousingData {
  city: string;
  starts: number;
  completions: number;
}

const HousingDataChart: React.FC = () => {
  const [data, setData] = useState<HousingData[]>([]);

  useEffect(() => {
    const mockData: HousingData[] = [
      { city: "Hamilton", starts: 120, completions: 80 },
      { city: "Toronto", starts: 200, completions: 150 },
    ];
  
    setData(mockData);
  
    // Keep this commented out until the backend is ready
    // axios.get<{ data: HousingData[] }>("http://localhost:8080/api/housing-data")
    //   .then((response) => {
    //     setData(response.data);
    //   })
    //   .catch((error) => {
    //     console.error("Error fetching housing data:", error);
    //   });
  }, []);

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Housing Starts and Completions</h2>
      <ResponsiveContainer width="100%" height={400}>
        <BarChart data={data}>
          <XAxis dataKey="city" />
          <YAxis />
          <Tooltip />
          <Legend />
          <Bar dataKey="starts" fill="#8884d8" name="Housing Starts" />
          <Bar dataKey="completions" fill="#82ca9d" name="Completions" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
};

export default HousingDataChart;
