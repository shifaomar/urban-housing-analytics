import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { ResponsiveContainer, BarChart, Bar, XAxis, YAxis, Tooltip, Legend } from 'recharts';

interface ChartData {
  city: string;
  total_starts: number;
  total_completions: number;
}

const HousingDataChart = () => {
  const [year, setYear] = useState('2024');
  const [month, setMonth] = useState('10');
  const [data, setData] = useState<ChartData[]>([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await axios.get(
          `/api/housings/comparison?cities=Toronto,Hamilton&after=${year}-${month}&before=${year}-${month}`
        );
        // Transform the response data into an array that Recharts expects.
        const transformedData: ChartData[] = Object.keys(response.data).map((city) => {
          const cityData = response.data[city];
          // Get first element or use default values if empty
          const starts = cityData.starts[0] || {};
          const completions = cityData.completions[0] || {};
          return {
            city,
            total_starts: starts.totalStarts || 0,
            total_completions: completions.totalComplete || 0,
          };
        });
        setData(transformedData);
      } catch (error) {
        console.error('Error fetching data:', error);
      }
    };
    fetchData();
  }, [year, month]);

  return (
    <div style={{ margin: '2em auto', width: '80%', textAlign: 'center' }}>
      <h2>Housing Starts and Completions</h2>
      <div>
        <label htmlFor="year-select">Year:</label>
        <select id="year-select" value={year} onChange={(e) => setYear(e.target.value)}>
          <option value="2020">2020</option>
          <option value="2021">2021</option>
          <option value="2022">2022</option>
          <option value="2023">2023</option>
          <option value="2024">2024</option>
        </select>
        <label htmlFor="month-select"> Month:</label>
        <select id="month-select" value={month} onChange={(e) => setMonth(e.target.value)}>
          {[...Array(12)].map((_, i) => (
            <option key={i + 1} value={(i + 1).toString().padStart(2, '0')}>
              {(i + 1).toString().padStart(2, '0')}
            </option>
          ))}
        </select>
      </div>
      <ResponsiveContainer width="100%" height={400}>
        <BarChart data={data} margin={{ top: 20, right: 30, left: 20, bottom: 5 }}>
          <XAxis dataKey="city" />
          <YAxis />
          <Tooltip />
          <Legend />
          <Bar dataKey="total_starts" fill="#8884d8" name="Housing Starts" />
          <Bar dataKey="total_completions" fill="#82ca9d" name="Completions" />
        </BarChart>
      </ResponsiveContainer>
    </div>
  );
};

export default HousingDataChart;
