import { render, screen } from "@testing-library/react";
import AgeGroupAnalysisDashboard from "../components/AgeGroupAnalysisDashboard";
import React from "react";

// Mock axios to prevent actual API requests
jest.mock("axios", () => ({
  get: jest.fn(() =>
    Promise.resolve({
      data: {
        labourData: {
          "15-24": 1000,
          "25-44": 2500,
          "45-64": 2000,
          "65+": 500,
        },
        housingData: [
          { year: 2024, month: 1, completions: 120 },
          { year: 2024, month: 2, completions: 150 },
        ],
      },
    })
  ),
}));

describe("AgeGroupAnalysisDashboard Component", () => {
  it("renders filter controls and loads dashboard data", async () => {
    render(<AgeGroupAnalysisDashboard />);

    // Check for UI filters
    expect(screen.getByText(/City/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/From/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/To/i)).toBeInTheDocument();
    expect(screen.getByRole("button", { name: /Apply Filter/i })).toBeInTheDocument();

    // Wait for the chart titles to appear
    expect(await screen.findByText(/Age Group Distribution/i)).toBeInTheDocument();
    expect(await screen.findByText(/Monthly Housing Completions/i)).toBeInTheDocument();
  });
});
