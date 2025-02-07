import React from 'react';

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

      {/* Project Pitch Content */}
      <section
        style={{
          backgroundColor: "#fff",
          margin: "2em auto",
          padding: "2em",
          borderRadius: "8px",
          maxWidth: "800px",
          boxShadow: "0 0 10px rgba(0, 0, 0, 0.1)",
          textAlign: "center",
        }}
      >
        <h2>Welcome to Our Project</h2>
        <p>
          This project will analyze the urban housing demand in Hamilton versus Toronto, examining factors like demographic needs (singles, families, single-income, unemployed, etc.) and comparing them with building starts and completions in both cities. The goal is to identify trends, disparities, and opportunities in the housing markets, providing valuable insights to guide real estate investment decisions. By understanding where supply meets demand, this analysis will support strategic investments and growth in both cities.
        </p>
        <p>
          Stay tuned for whats to come!
        </p>
      </section>
    </div>
  );
};

export default App;
