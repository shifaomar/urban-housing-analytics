import React, { useState, useEffect } from "react";
import axios from "axios";
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  CartesianGrid
} from "recharts";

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

// Each object in chartData will represent a city, with dynamic keys for each month’s starts/completions
interface StackedData {
  city: string;
  [key: string]: string | number;
}

const HousingDataChart: React.FC = () => {
  // Filter states: from year/month and to year/month
  const [fromYear, setFromYear] = useState("2024");
  const [fromMonth, setFromMonth] = useState("01");
  const [toYear, setToYear] = useState("2024");
  const [toMonth, setToMonth] = useState("12");

  const [chartData, setChartData] = useState<StackedData[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Up to 12 distinct colors for starts and completions
  const monthColorsStarts = [
    "#8884d8","#83a6ed","#8dd1e1","#82ca9d","#d0ed57","#a4de6c",
    "#ffc658","#ff8042","#b8860b","#6495ed","#cd5c5c","#ffa500"
  ];
  const monthColorsCompletions = [
    "#d8f4c4","#b3f6ef","#add1a1","#92ca7d","#70fd57","#34de6c",
    "#abc658","#df4042","#af860b","#64f5ed","#cddc5c","#ff0500"
  ];

  // Helper to build a YYYY-MM string
  const makeMonthKey = (year: number, month: number) =>
    `${year}-${String(month).padStart(2, "0")}`;

  useEffect(() => {
    const fetchData = async () => {
      setLoading(true);
      setError(null);

      try {
        const after = `${fromYear}-${fromMonth}`;
        const before = `${toYear}-${toMonth}`;

        const response = await axios.get<APIHousingData>(
          `/api/housings/comparison?cities=Toronto,Hamilton&after=${after}&before=${before}`
        );
        const transformed = transformDataToStacked(response.data);
        setChartData(transformed);
      } catch (err) {
        console.error("Error fetching data:", err);
        setError("Failed to load data. Please try again.");
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [fromYear, fromMonth, toYear, toMonth]);

  // Transform API data into stacked form for Recharts
  const transformDataToStacked = (apiData: APIHousingData): StackedData[] => {
    const cities = Object.keys(apiData);
    const allMonths = new Set<string>();

    // Gather all (year-month) from starts and completions
    cities.forEach((city) => {
      apiData[city].starts.forEach((rec) => {
        allMonths.add(makeMonthKey(rec.year, rec.month));
      });
      apiData[city].completions.forEach((rec) => {
        allMonths.add(makeMonthKey(rec.year, rec.month));
      });
    });

    // Sort ascending, then limit to the last 12
    const sortedMonths = Array.from(allMonths).sort();
    const last12Months = sortedMonths.slice(-12);

    // Build an array with one object per city
    return cities.map((city) => {
      const cityObj: StackedData = { city };

      last12Months.forEach((monthKey) => {
        // Parse the year/month from monthKey
        const [yearStr, monthStr] = monthKey.split("-");
        const yearNum = Number(yearStr);
        const monthNum = Number(monthStr);

        // Find matching records
        const startRecord = apiData[city].starts.find(
          (r) => r.year === yearNum && r.month === monthNum
        );
        const completionRecord = apiData[city].completions.find(
          (r) => r.year === yearNum && r.month === monthNum
        );

        const startsValue = startRecord
          ? startRecord.singlesStarts +
            startRecord.semisStarts +
            startRecord.rowStarts +
            startRecord.aptOtherStarts
          : 0;

        const completionsValue = completionRecord
          ? completionRecord.singlesComplete +
            completionRecord.semisComplete +
            completionRecord.rowComplete +
            completionRecord.aptOtherComplete
          : 0;

        cityObj[`${monthKey}-starts`] = startsValue;
        cityObj[`${monthKey}-completions`] = completionsValue;
      });

      return cityObj;
    });
  };

  return (
    <div style={{ margin: "2em auto", width: "80%", textAlign: "center" }}>
      <h2>Housing Starts and Completions</h2>
      {/* Filter Controls */}
      <div style={{ marginBottom: "1em" }}>
        <label>From: </label>
        <select value={fromYear} onChange={(e) => setFromYear(e.target.value)}>
          <option value="2020">2020</option>
          <option value="2021">2021</option>
          <option value="2022">2022</option>
          <option value="2023">2023</option>
          <option value="2024">2024</option>
        </select>
        <select value={fromMonth} onChange={(e) => setFromMonth(e.target.value)}>
          {[...Array(12)].map((_, i) => {
            const m = (i + 1).toString().padStart(2, "0");
            return (
              <option key={m} value={m}>
                {m}
              </option>
            );
          })}
        </select>

        <span style={{ margin: "0 1em" }}>to</span>

        <select value={toYear} onChange={(e) => setToYear(e.target.value)}>
          <option value="2020">2020</option>
          <option value="2021">2021</option>
          <option value="2022">2022</option>
          <option value="2023">2023</option>
          <option value="2024">2024</option>
        </select>
        <select value={toMonth} onChange={(e) => setToMonth(e.target.value)}>
          {[...Array(12)].map((_, i) => {
            const m = (i + 1).toString().padStart(2, "0");
            return (
              <option key={m} value={m}>
                {m}
              </option>
            );
          })}
        </select>
      </div>

      {loading ? (
        <p>Loading data...</p>
      ) : error ? (
        <p style={{ color: "red" }}>{error}</p>
      ) : (
        <ResponsiveContainer width="100%" height={400}>
          <BarChart data={chartData} margin={{ top: 20, right: 30, left: 20, bottom: 5 }}>
            <CartesianGrid strokeDasharray="3 3" />
            <XAxis dataKey="city" />
            <YAxis />
            <Tooltip />
            <Legend />

            {/* Stacked bars for starts */}
            {chartData.length > 0 &&
              Object.keys(chartData[0])
                .filter((k) => k.endsWith("-starts") && k !== "city")
                .map((monthKey, idx) => (
                  <Bar
                    key={monthKey}
                    dataKey={monthKey}
                    stackId="starts"
                    fill={monthColorsStarts[idx % monthColorsStarts.length]}
                    name={`Starts: ${monthKey.replace("-starts", "")}`}
                  />
                ))}

            {/* Stacked bars for completions */}
            {chartData.length > 0 &&
              Object.keys(chartData[0])
                .filter((k) => k.endsWith("-completions") && k !== "city")
                .map((monthKey, idx) => (
                  <Bar
                    key={monthKey}
                    dataKey={monthKey}
                    stackId="completions"
                    fill={monthColorsCompletions[idx % monthColorsCompletions.length]}
                    name={`Completions: ${monthKey.replace("-completions", "")}`}
                  />
                ))}
          </BarChart>
        </ResponsiveContainer>
      )}
    </div>
  );
};

export default HousingDataChart;
