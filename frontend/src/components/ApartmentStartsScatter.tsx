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
  ResponsiveContainer,
} from "recharts";

// Example interface for each data point
interface ApartmentUnemploymentData {
  city: string;
  unemploymentRate: number;
  apartmentStarts: number;
}

const ApartmentStartsScatter: React.FC = () => {
  const [data, setData] = useState<ApartmentUnemploymentData[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // States for custom time range filtering
  const [startDate, setStartDate] = useState("2024-10");
  const [endDate, setEndDate] = useState("2024-11");
  const [filterError, setFilterError] = useState<string>("");

  // Function to fetch data based on current filter values
  const fetchData = () => {
    // Validate: start date should be before or equal to end date
    if (startDate > endDate) {
      setFilterError("Start date must be before end date.");
      return;
    } else {
      setFilterError("");
    }

    setLoading(true);
    setError(null);

    axios
      .get<ApartmentUnemploymentData[]>(
        `/api/labour/scatter?cities=Toronto,Hamilton&after=${startDate}&before=${endDate}`
      )
      .then((res) => {
        setData(res.data);
        setLoading(false);
      })
      .catch((err) => {
        console.error("Error fetching scatter plot data:", err);
        setError("Failed to load data. Please try again.");
        setLoading(false);
      });
  };

  // Initially fetch data on mount
  useEffect(() => {
    fetchData();
  }, []);

  // Handle filter submission
  const handleFilterSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    fetchData();
  };

  // Separate the data by city for easier plotting
  const hamiltonData = data.filter((d) => d.city === "Hamilton");
  const torontoData = data.filter((d) => d.city === "Toronto");

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>
        Apartment Starts vs. Unemployment Ratio for {startDate} to {endDate}
      </h2>
      {/* Custom Time Range Filter */}
      <form onSubmit={handleFilterSubmit} style={{ marginBottom: "1em" }}>
        <label>
          Start Date:{" "}
          <input
            type="month"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
          />
        </label>
        <span style={{ margin: "0 1em" }}>to</span>
        <label>
          End Date:{" "}
          <input
            type="month"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
          />
        </label>
        <button type="submit" style={{ marginLeft: "1em" }}>
          Apply Filter
        </button>
      </form>
      {filterError && <p style={{ color: "red" }}>{filterError}</p>}
      {loading ? (
        <p>Loading data...</p>
      ) : error ? (
        <p style={{ color: "red" }}>{error}</p>
      ) : (
        <>
          <p>
            Showing data for <strong>{startDate}</strong> to{" "}
            <strong>{endDate}</strong>
          </p>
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
              <Legend data-testid="legend" />
              <Scatter name="Hamilton" data={hamiltonData} fill="#8884d8" />
              <Scatter name="Toronto" data={torontoData} fill="#82ca9d" />
            </ScatterChart>
          </ResponsiveContainer>
        </>
      )}
    </div>
  );
};

export default ApartmentStartsScatter;
