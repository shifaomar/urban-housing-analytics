import React, { useState, useEffect } from 'react';
import axios from 'axios';

const HousingDataChart: React.FC = () => {
  const [year, setYear] = useState('2022');
  const [month, setMonth] = useState('08');
  const [data, setData] = useState([]);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const response = await axios.get(`/api/housings/comparison?cities=Toronto,Hamilton&after=${year}-${month}&before=${year}-${month}`);
        setData(response.data);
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
          <option value="01">01</option>
          <option value="02">02</option>
          <option value="03">03</option>
          <option value="04">04</option>
          <option value="05">05</option>
          <option value="06">06</option>
          <option value="07">07</option>
          <option value="08">08</option>
          <option value="09">09</option>
          <option value="10">10</option>
          <option value="11">11</option>
          <option value="12">12</option>
        </select>
      </div>
      <div className="recharts-responsive-container" style={{ width: '100%', height: '400px', minWidth: '0' }}>
        {/* Chart rendering logic goes here */}
      </div>
    </div>
  );
};

export default HousingDataChart;
