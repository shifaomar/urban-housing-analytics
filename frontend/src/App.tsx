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
          This is a placeholder for our project pitch. Here, you can describe the
          core vision, objectives, and expected outcomes of the project.
        </p>
        <p>
          Stay tuned for more updates as we refine our plans and add new features!
        </p>
      </section>
    </div>
  );
};

export default App;
