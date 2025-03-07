import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  ScatterChart,
  Scatter,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer
} from "recharts";

// Example interface for each data point
interface ApartmentUnemploymentData {
  city: string;
  // e.g., "2024-01" or something similar if you need date info
  // date: string; 
  unemploymentRate: number;   // e.g. 5.2
  apartmentStarts: number;    // e.g. 120
}

const ApartmentStartsScatter: React.FC = () => {
  const [data, setData] = useState<ApartmentUnemploymentData[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // On mount, fetch data from the backend
  useEffect(() => {
    axios
      .get<ApartmentUnemploymentData[]>("/api/housings/apartment-unemployment?cities=Toronto,Hamilton")
      .then((res) => {
        setData(res.data);
        setLoading(false);
      })
      .catch((err) => {
        console.error("Error fetching scatter plot data:", err);
        setError("Failed to load data. Please try again.");
        setLoading(false);
      });
  }, []);

  // Fake data 
  // useEffect(() => {
    
  //   setData([
  //     { city: "Hamilton", unemploymentRate: 6.2, apartmentStarts: 90 },
  //     { city: "Toronto", unemploymentRate: 5.1, apartmentStarts: 150 }
  //   ]);
  //   setLoading(false);
  // }, []);

  // Separate the data by city for easier plotting
  const hamiltonData = data.filter((d) => d.city === "Hamilton");
  const torontoData = data.filter((d) => d.city === "Toronto");

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Apartment Starts vs. Unemployment Ratio</h2>
      {loading ? (
        <p>Loading data...</p>
      ) : error ? (
        <p style={{ color: "red" }}>{error}</p>
      ) : (
        <ResponsiveContainer width="100%" height={500}>
          <ScatterChart margin={{ top: 20, right: 20, bottom: 20, left: 20 }}>
            <CartesianGrid />
            {/* 
              X-axis is unemployment ratio, Y-axis is apartment starts 
              Adjust the domain or tick formatting as needed 
            */}
            <XAxis
              type="number"
              dataKey="unemploymentRate"
              name="Unemployment Rate"
              unit="%"
            />
            <YAxis
              type="number"
              dataKey="apartmentStarts"
              name="Apartment Starts"
            />
            <Tooltip cursor={{ strokeDasharray: "3 3" }} />
            <Legend />

            {/* 
              Two separate Scatter components for Hamilton and Toronto, 
              each pulling from its own data array 
            */}
            <Scatter
              name="Hamilton"
              data={hamiltonData}
              fill="#8884d8"
            />
            <Scatter
              name="Toronto"
              data={torontoData}
              fill="#82ca9d"
            />
          </ScatterChart>
        </ResponsiveContainer>
      )}
    </div>
  );
};

export default ApartmentStartsScatter;
