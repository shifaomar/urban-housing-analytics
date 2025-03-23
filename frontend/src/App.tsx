import React from "react";
import HousingDataChart from "./components/HousingDataChart";
import YearlyHousingStarts from "./components/YearlyHousingStarts";
import ApartmentStartsScatter from "./components/ApartmentStartsScatter";
import AgeGroupAnalysisDashboard from "./components/AgeGroupAnalysisDashboard";
import CMAHeatmap from "./components/CMAHeatmap"; // Import the new heatmap component

const App: React.FC = () => {
  return (
    <div
      className="App"
      style={{
        fontFamily: "Arial, sans-serif",
        backgroundColor: "#f4f4f4",
        color: "#333",
        margin: 0,
        padding: 0,
      }}
    >
      <header
        style={{
          backgroundColor: "#fedde9",
          color: "#2a2426",
          textAlign: "center",
          padding: "1em 0",
        }}
      >
        <h1>Project Pitch</h1>
      </header>

      <section
        style={{
          backgroundColor: "#fff",
          margin: "1em auto",
          padding: "1em",
          borderRadius: "8px",
          maxWidth: "800px",
          boxShadow: "0 0 10px rgba(0, 0, 0, 0.1)",
          textAlign: "center",
        }}
      >
        <h2>Welcome to Our Project</h2>
        <p>
          This project will analyze the urban housing demand in Hamilton versus
          Toronto, examining demographic needs and comparing them with building
          starts and completions.
        </p>
        <p>Stay tuned for what’s to come!</p>
      </section>

      {/* Existing components */}
      <HousingDataChart />
      <YearlyHousingStarts />
      <ApartmentStartsScatter />

      {/* New CMA Heatmap Component */}
      <CMAHeatmap /> {/* Add heatmap here */}
      
      {/* New Age Group Analysis Dashboard */}
      <AgeGroupAnalysisDashboard />

    </div>
  );
};

export default App;
