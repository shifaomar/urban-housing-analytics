import React, { useState, useEffect } from "react";
import AddNote from "./components/AddNote";
import NoteList from "./components/NoteList";
import NoteCount from "./components/NoteCount";
import HousingDataChart from "./components/HousingDataChart"; // New component for visualization

const App: React.FC = () => {
  const [refreshKey, setRefreshKey] = useState(0);

  // Define the callback to refresh the notes
  const refreshNotes = () => setRefreshKey((prev) => prev + 1);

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
      {/* Title */}
      <header
        style={{
          backgroundColor: "#8b4513",
          color: "white",
          textAlign: "center",
          padding: "1em 0",
        }}
      >
        <h1>Project Pitch</h1>
      </header>

      {/* Introduction */}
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

      {/* New Housing Data Chart Component */}
      <HousingDataChart />

      {/* Pass the callback as a prop */}
      <AddNote onNoteAdded={refreshNotes} />
      <NoteList key={refreshKey} filter="all" />

    </div>
  );
};

export default App;
