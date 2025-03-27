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



// Update API interfaces to reflect the actual monthly record structure
interface MonthlyRecordStarts {
  year: number;
  month: number;
  singlesStarts: number;
  semisStarts: number;
  rowStarts: number;
  aptOtherStarts: number;
  totalStarts: number;
}

interface MonthlyRecordCompletions {
  year: number;
  month: number;
  singlesComplete: number;
  semisComplete: number;
  rowComplete: number;
  aptOtherComplete: number;
  totalComplete: number;
}

interface APIHousingData {
  [city: string]: {
    starts: MonthlyRecordStarts[];
    completions: MonthlyRecordCompletions[];
  };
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

const HousingDataChart: React.FC = () => {
  const [data, setData] = useState<TransformedHousingData[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const transformData = (rawData: APIHousingData): TransformedHousingData[] => {
    return Object.entries(rawData).map(([city, values]) => {
      const { starts, completions } = values;

      // Sum the values for each field across all monthly records
      const singlesStarts = starts.reduce((sum, record) => sum + (record.singlesStarts || 0), 0);
      const semisStarts = starts.reduce((sum, record) => sum + (record.semisStarts || 0), 0);
      const rowStarts = starts.reduce((sum, record) => sum + (record.rowStarts || 0), 0);
      const apartmentsStarts = starts.reduce((sum, record) => sum + (record.aptOtherStarts || 0), 0);

      const singlesCompletions = completions.reduce((sum, record) => sum + (record.singlesComplete || 0), 0);
      const semisCompletions = completions.reduce((sum, record) => sum + (record.semisComplete || 0), 0);
      const rowCompletions = completions.reduce((sum, record) => sum + (record.rowComplete || 0), 0);
      const apartmentsCompletions = completions.reduce((sum, record) => sum + (record.aptOtherComplete || 0), 0);

      return {
        city,
        singlesStarts,
        semisStarts,
        rowStarts,
        apartmentsStarts,
        singlesCompletions,
        semisCompletions,
        rowCompletions,
        apartmentsCompletions,
      };
    });
  };

  import { HousingDataFactory } from './HousingDataFactory';

  useEffect(() => {
    axios
      .get<APIHousingData>(
        "/api/housings/comparison?cities=Toronto,Hamilton&after=2024-01&before=2024-12"
      )
      .then((response) => {
        const transformed = HousingDataFactory.transformData(response.data);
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
            barCategoryGap="20%"
            barGap={5}
          >
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="city" />
            <YAxis />
            <Tooltip />
            <Legend />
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