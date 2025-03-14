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
  CartesianGrid,
  LineChart,
  Line,
} from "recharts";

interface AgeGroupData {
  ageGroup: string;
  count: number;
}

interface HousingCompletionData {
  month: string; // formatted as "YYYY-MM"
  totalComplete: number;
}

interface AgeGroupAnalysisResponse {
  labourData: { [key: string]: number };
  housingData: Array<{
    year: number;
    month: number;
    completions: number;
  }>;
}

interface DrillDownModalProps {
  isOpen: boolean;
  ageGroup: string;
  count: number;
  totalCount: number;
  onClose: () => void;
}

const DrillDownModal: React.FC<DrillDownModalProps> = ({
  isOpen,
  ageGroup,
  count,
  totalCount,
  onClose,
}) => {
  if (!isOpen) return null;
  const percentage =
    totalCount > 0 ? ((count / totalCount) * 100).toFixed(2) : "0.00";
  return (
    <div
      style={{
        position: "fixed",
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: "rgba(0,0,0,0.5)",
        display: "flex",
        justifyContent: "center",
        alignItems: "center",
        zIndex: 1000,
      }}
    >
      <div
        style={{
          background: "white",
          padding: "2em",
          borderRadius: "8px",
          width: "300px",
          textAlign: "center",
        }}
      >
        <h3>Drill Down Details</h3>
        <p>
          <strong>Age Group:</strong> {ageGroup}
        </p>
        <p>
          <strong>Count:</strong> {count}
        </p>
        <p>
          <strong>Percentage of Total Labour Force:</strong> {percentage}%
        </p>
        <button onClick={onClose}>Close</button>
      </div>
    </div>
  );
};

// Define interface for custom bar shape props
interface CustomBarShapeProps {
  x: number;
  y: number;
  width: number;
  height: number;
  fill: string;
  payload: AgeGroupData;
}

const AgeGroupAnalysisDashboard: React.FC = () => {
  // Filter states for city and time range
  const [city, setCity] = useState("Hamilton");
  const [startDate, setStartDate] = useState("2024-01");
  const [endDate, setEndDate] = useState("2024-12");

  // Data states for the two panels
  const [ageData, setAgeData] = useState<AgeGroupData[]>([]);
  const [housingData, setHousingData] = useState<HousingCompletionData[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // Drill-down modal state
  const [modalOpen, setModalOpen] = useState(false);
  const [selectedAgeGroup, setSelectedAgeGroup] = useState<string>("");
  const [selectedCount, setSelectedCount] = useState<number>(0);

  const fetchDashboardData = async () => {
    if (startDate > endDate) {
      setError("Start date must be before end date.");
      return;
    }
    setError(null);
    setLoading(true);
    try {
      // Call the combined endpoint.
      const response = await axios.get<AgeGroupAnalysisResponse>(
        `/api/labour/analysis/age-group?city=${city}&after=${startDate}&before=${endDate}`
      );
      // Convert labourData object to an array for the bar chart.
      const ageDataArray: AgeGroupData[] = Object.entries(response.data.labourData).map(
        ([ageGroup, count]) => ({
          ageGroup,
          count: Number(count),
        })
      );
      setAgeData(ageDataArray);

      // Process housingData.
      const housingDataArray: HousingCompletionData[] = response.data.housingData
        .map((record) => {
          const monthStr = String(record.month).padStart(2, "0");
          return {
            month: `${record.year}-${monthStr}`,
            totalComplete: record.completions,
          };
        })
        .sort((a, b) => a.month.localeCompare(b.month));
      setHousingData(housingDataArray);
    } catch (err: unknown) {
      console.error("Error fetching dashboard data:", err);
      setError("Failed to load dashboard data. Please try again.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const handleApplyFilter = (e: React.FormEvent) => {
    e.preventDefault();
    fetchDashboardData();
  };

  // When a bar is clicked, open the drill-down modal.
  const handleAgeBarClick = (data: AgeGroupData) => {
    setSelectedAgeGroup(data.ageGroup);
    setSelectedCount(data.count);
    setModalOpen(true);
  };

  const closeModal = () => {
    setModalOpen(false);
  };

  // Calculate total labour force from the age data.
  const totalLabourForce = ageData.reduce((sum, item) => sum + item.count, 0);

  return (
    <div style={{ margin: "2em auto", width: "90%", textAlign: "center" }}>
      <h2>Age Group Analysis and Housing Demand Dashboard</h2>
      {/* Filter Controls */}
      <form onSubmit={handleApplyFilter} style={{ marginBottom: "1em" }}>
        <label>
          City:{" "}
          <select
            value={city}
            onChange={(e) => setCity(e.target.value)}
            style={{ margin: "0 1em" }}
          >
            <option value="Hamilton">Hamilton</option>
            <option value="Toronto">Toronto</option>
          </select>
        </label>
        <label>
          From:{" "}
          <input
            type="month"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            style={{ margin: "0 1em" }}
          />
        </label>
        <label>
          To:{" "}
          <input
            type="month"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
            style={{ margin: "0 1em" }}
          />
        </label>
        <button type="submit" style={{ marginLeft: "1em" }}>
          Apply Filter
        </button>
      </form>
      {error && <p style={{ color: "red" }}>{error}</p>}
      {loading ? (
        <p>Loading dashboard data...</p>
      ) : (
        <div style={{ display: "flex", flexWrap: "wrap", gap: "2em", justifyContent: "center" }}>
          {/* Panel 1: Bar Chart for Age Group Distribution */}
          <div style={{ flex: "1 1 400px", minWidth: "300px", height: "400px" }}>
            <h3>Age Group Distribution</h3>
            {ageData.length === 0 ? (
              <p>No age group data available.</p>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={ageData} margin={{ top: 20, right: 30, left: 20, bottom: 20 }}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis
                    dataKey="ageGroup"
                    label={{ value: "Age Group", position: "insideBottom", offset: -5 }}
                  />
                  <YAxis label={{ value: "Count", angle: -90, position: "insideLeft" }} />
                  <Tooltip />
                  <Legend />
                  <Bar
                    dataKey="count"
                    name="Number of Individuals"
                    fill="#8884d8"
                    cursor="pointer"
                    // Use "any" for the parameter and cast internally to CustomBarShapeProps.
                    shape={(props: any): JSX.Element => {
                      const { x, y, width, height, fill, payload } = props as CustomBarShapeProps;
                      return (
                        <rect
                          x={x}
                          y={y}
                          width={width}
                          height={height}
                          fill={fill}
                          onClick={() => handleAgeBarClick(payload)}
                          data-testid="age-bar"
                        />
                      );
                    }}
                  />
                </BarChart>
              </ResponsiveContainer>
            )}
          </div>
          {/* Panel 2: Line Chart for Monthly Housing Completions */}
          <div style={{ flex: "1 1 400px", minWidth: "300px", height: "400px" }}>
            <h3>Monthly Housing Completions</h3>
            {housingData.length === 0 ? (
              <p>No housing completion data available.</p>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={housingData} margin={{ top: 20, right: 30, left: 20, bottom: 20 }}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis
                    dataKey="month"
                    label={{ value: "Month", position: "insideBottom", offset: -5 }}
                  />
                  <YAxis label={{ value: "Total Completions", angle: -90, position: "insideLeft" }} />
                  <Tooltip />
                  <Legend />
                  <Line
                    type="monotone"
                    dataKey="totalComplete"
                    name="Housing Completions"
                    stroke="#82ca9d"
                  />
                </LineChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>
      )}
      {/* Drill-Down Modal */}
      <DrillDownModal
        isOpen={modalOpen}
        ageGroup={selectedAgeGroup}
        count={selectedCount}
        totalCount={totalLabourForce}
        onClose={closeModal}
      />
    </div>
  );
};

export default AgeGroupAnalysisDashboard;
