import { render, screen } from "@testing-library/react";
import HousingDataChart from "../components/HousingDataChart";
import App from "../App";
import React from "react";

// Mock the API call inside HousingDataChart
jest.mock("axios", () => ({
  get: jest.fn(() =>
    Promise.resolve({
      data: [{ city: "Toronto", starts: 200, completions: 150 }],
    })
  ),
}));

describe("HousingDataChart Component", () => {
  it("renders the chart title", async () => {
    render(<HousingDataChart />);
    
    expect(
      screen.getByText("Housing Starts and Completions")
    ).toBeInTheDocument();
  });
});

describe("App Component", () => {
  it("renders the project title", () => {
    render(<App />);
    expect(screen.getByText("Project Pitch")).toBeInTheDocument();
  });

  it("renders the housing data chart component", () => {
    render(<App />);
    expect(
      screen.getByText("Housing Starts and Completions")
    ).toBeInTheDocument();
  });
});
