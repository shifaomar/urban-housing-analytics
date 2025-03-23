// App.tsx
import React, { useState } from "react";
import HousingDataChart from "./components/HousingDataChart";
import YearlyHousingStarts from "./components/YearlyHousingStarts";
import ApartmentStartsScatter from "./components/ApartmentStartsScatter";
import AgeGroupAnalysisDashboard from "./components/AgeGroupAnalysisDashboard";
import CMAHeatmap from "./components/CMAHeatmap";
import Navbar from "./components/Navbar";

const App: React.FC = () => {
  const [activeTab, setActiveTab] = useState("about");

  const renderTabContent = () => {
    switch (activeTab) {
      case "overview":
        return <HousingDataChart />;
      case "yearly":
        return <YearlyHousingStarts />;
      case "apartment":
        return <ApartmentStartsScatter />;
      case "age":
        return <AgeGroupAnalysisDashboard />;
      case "heatmap":
        return <CMAHeatmap/>
      case "about":
        return (
          <div style={{ maxWidth: "800px", margin: "0 auto", textAlign: "left" }}>
            <h2>About This Project</h2>
            <p>
              This interactive dashboard analyzes urban housing demand and development
              trends in the GTA. It leverages recent data to visualize
              key housing metrics, including starts, completions, labour demographics,
              and correlations with unemployment.
            </p>
            <p>
              Users can explore each major dataset through dedicated charts for deeper
              insight into the shifting housing landscape.
            </p>
<img
  src="https://cdn-res.keymedia.com/cms/images/us/074/0343_638715107091426997.png"
  alt="Housing Graphic"
  style={{
    display: "block",
    margin: "2em auto",
    width: "100%",
    maxWidth: "800px",
    padding: "1em",
    borderRadius: "8px",
    boxShadow: "0 4px 12px rgba(0,0,0,0.1)"
  }}
/>
          </div>
        );
      default:
        return null;
    }
  };

  return (
    <div className="App" style={{ fontFamily: "Arial, sans-serif" }}>
      <header
        style={{
          backgroundColor: "#1e293b",
          color: "white",
          padding: "1rem",
          textAlign: "center",
        }}
      >
        <h1 style={{ color: "white" }}>Urban Housing Insights Dashboard</h1>
      </header>

      <Navbar activeTab={activeTab} setActiveTab={setActiveTab} />

      <main style={{ padding: "2rem", backgroundColor: "#f8fafc" }}>
        {renderTabContent()}
      </main>
    </div>
  );
};

export default App;
