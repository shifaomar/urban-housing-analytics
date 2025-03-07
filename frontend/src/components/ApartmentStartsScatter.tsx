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
      .get<ApartmentUnemploymentData[]>("/api/labour/scatter?cities=Toronto,Hamilton&after=2024-10&before=2024-11")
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

  // Separate the data by city for easier plotting
  const hamiltonData = data.filter((d) => d.city === "Hamilton");
  const torontoData = data.filter((d) => d.city === "Toronto");

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Apartment Starts vs. Unemployment Ratio for 2024-10 to 2024-11</h2>
      {loading ? (
        <p>Loading data...</p>
      ) : error ? (
        <p style={{ color: "red" }}>{error}</p>
      ) : (
        <ResponsiveContainer width="100%" height={500}>
          <ScatterChart margin={{ top: 20, right: 20, bottom: 20, left: 20 }}>
            <CartesianGrid />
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
            {/* Added data-testid to Legend for testing */}
            <Legend data-testid="legend" />
            <Scatter name="Hamilton" data={hamiltonData} fill="#8884d8" />
            <Scatter name="Toronto" data={torontoData} fill="#82ca9d" />
          </ScatterChart>
        </ResponsiveContainer>
      )}
    </div>
  );
};

export default ApartmentStartsScatter;
