// Navbar.tsx
import React from "react";

interface NavbarProps {
  activeTab: string;
  setActiveTab: (tab: string) => void;
}

const tabs = [
  { id: "about", label: "About" },
  { id: "overview", label: "Housing Overview" },
  { id: "yearly", label: "Yearly Starts & Completions" },
  { id: "apartment", label: "Apartment vs Unemployment" },
  { id: "age", label: "Age Group Dashboard" },
  { id: "heatmap", label: "Dual-Axis Chart" },
];

const Navbar: React.FC<NavbarProps> = ({ activeTab, setActiveTab }) => {
  return (
    <nav
      style={{
        display: "flex",
        justifyContent: "center",
        backgroundColor: "#e2e8f0",
        borderBottom: "2px solid #cbd5e1",
        padding: "0.5rem 0",
      }}
    >
      {tabs.map((tab) => (
        <button
          key={tab.id}
          onClick={() => setActiveTab(tab.id)}
          style={{
            backgroundColor: activeTab === tab.id ? "#334155" : "transparent",
            color: activeTab === tab.id ? "#fff" : "#1e293b",
            border: "none",
            padding: "0.75rem 1.25rem",
            margin: "0 0.25rem",
            borderRadius: "6px",
            fontSize: "1rem",
            cursor: "pointer",
            transition: "all 0.3s",
          }}
        >
          {tab.label}
        </button>
      ))}
    </nav>
  );
};

export default Navbar;
