import React, { useState, useEffect } from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import axios from "axios";

interface HousingData {
  city: string;
  totalStarts: number;
  totalCompletions: number;
}

const HousingDataChart: React.FC = () => {
  const [data, setData] = useState<HousingData[]>([]);
  const [year, setYear] = useState<string>("2024");
  const [month, setMonth] = useState<string>("01");

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await axios.get(
          `/api/housings/comparison?cities=Toronto,Hamilton&after=${year}-${month}&before=${year}-${month}`
        );

        const transformedData = Object.entries(response.data).map(
          ([city, values]: any) => ({
            city,
            totalStarts: values.starts.reduce(
              (sum: number, record: any) => sum + (record.totalStarts || 0),
              0
            ),
            totalCompletions: values.completions.reduce(
              (sum: number, record: any) => sum + (record.totalComplete || 0),
              0
            ),
          })
        );

        setData(transformedData);
      } catch (error) {
        console.error("Error fetching housing data:", error);
      }
    };

    fetchData();
  }, [year, month]);

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Housing Starts and Completions</h2>
      <div>
        <label>Year: </label>
        <select value={year} onChange={(e) => setYear(e.target.value)}>
          {[2020, 2021, 2022, 2023, 2024].map((y) => (
            <option key={y} value={y}>
              {y}
            </option>
          ))}
        </select>
        <label> Month: </label>
        <select value={month} onChange={(e) => setMonth(e.target.value)}>
          {Array.from({ length: 12 }, (_, i) =>
            (i + 1).toString().padStart(2, "0")
          ).map((m) => (
            <option key={m} value={m}>
              {m}
            </option>
          ))}
        </select>
      </div>
      <ResponsiveContainer width="100%" height={400}>
        <BarChart data={data}>
          <XAxis dataKey="city" />
          <YAxis />
          <Tooltip />
          <Legend />
          <Bar dataKey="totalStarts" fill="#8884d8" name="Housing Starts" />
          <Bar dataKey="totalCompletions" fill="#82ca9d" name="Completions" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
};

export default HousingDataChart;
