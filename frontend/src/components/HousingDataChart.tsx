import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  ResponsiveContainer,
  CartesianGrid
} from "recharts";

interface DetailedHousingData {
  housingType: string; // e.g., "singles", "semis", "row", "apartments"
  value: number;
}

interface TransformedHousingData {
  city: string;
  singlesStarts: number;
  semisStarts: number;
  rowStarts: number;
  apartmentsStarts: number;
  singlesCompletions: number;
  semisCompletions: number;
  rowCompletions: number;
  apartmentsCompletions: number;
}

interface APIHousingData {
  [city: string]: {
    starts: DetailedHousingData[];
    completions: DetailedHousingData[];
  };
}

const HousingDataChart: React.FC = () => {
  const [data, setData] = useState<TransformedHousingData[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const transformData = (rawData: APIHousingData): TransformedHousingData[] => {
    return Object.entries(rawData).map(([city, values]) => {
      const { starts, completions } = values;

      const getValue = (arr: DetailedHousingData[], type: string) =>
        arr.find((item) => item.housingType === type)?.value || 0;

      return {
        city,
        singlesStarts: getValue(starts, "singles"),
        semisStarts: getValue(starts, "semis"),
        rowStarts: getValue(starts, "row"),
        apartmentsStarts: getValue(starts, "apartments"),
        singlesCompletions: getValue(completions, "singles"),
        semisCompletions: getValue(completions, "semis"),
        rowCompletions: getValue(completions, "row"),
        apartmentsCompletions: getValue(completions, "apartments"),
      };
    });
  };

  useEffect(() => {
    axios
      .get<APIHousingData>(
        "http://localhost:3000/api/housings/comparison?cities=Toronto,Hamilton&after=2024-01&before=2024-12"
      )
      .then((response) => {
        const transformed = transformData(response.data);
        setData(transformed);
        setLoading(false);
      })
      .catch((error) => {
        console.error("Error fetching housing data:", error);
        setError("Failed to load data. Please try again.");
        setLoading(false);
      });
  }, []);

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Housing Starts and Completions Breakdown</h2>
      {loading ? (
        <p>Loading data...</p>
      ) : error ? (
        <p style={{ color: "red" }}>{error}</p>
      ) : (
        <ResponsiveContainer width="100%" height={500}>
          <BarChart
            data={data}
            margin={{ top: 20, right: 30, left: 20, bottom: 30 }}
            // Optional: tweak gaps to space bars out
            barCategoryGap="20%"
            barGap={5}
          >
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="city" />
            <YAxis />
            <Tooltip />
            <Legend />

            {/* Remove stackId so bars appear side by side */}
            <Bar
              dataKey="singlesStarts"
              fill="#8884d8"
              name="Singles Starts"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="semisStarts"
              fill="#83a6ed"
              name="Semis Starts"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="rowStarts"
              fill="#8dd1e1"
              name="Row Starts"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="apartmentsStarts"
              fill="#82ca9d"
              name="Apartments Starts"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="singlesCompletions"
              fill="#d0ed57"
              name="Singles Completions"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="semisCompletions"
              fill="#a4de6c"
              name="Semis Completions"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="rowCompletions"
              fill="#ffc658"
              name="Row Completions"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
            <Bar
              dataKey="apartmentsCompletions"
              fill="#ff8042"
              name="Apartments Completions"
              label={{ position: "insideBottom", fill: "#000", fontSize: 12 }}
            />
          </BarChart>
        </ResponsiveContainer>
      )}
    </div>
  );
};

export default HousingDataChart;
