import React from "react"; // Add this import
import { render, screen } from "@testing-library/react";
import axios from "axios";
import CMAHeatmap from "../components/CMAHeatmap";

// Mock axios
jest.mock("axios");

describe("CMAHeatmap Component", () => {
  it("renders the heatmap", async () => {
    // Mock the API response
    (axios.get as jest.Mock).mockResolvedValue({
      data: [
        { cma: "Hamilton", month: "2024-01", totalComplete: 100, avgHourlyEarnings: 20 },
        { cma: "Toronto", month: "2024-01", totalComplete: 200, avgHourlyEarnings: 25 },
      ],
    });

    // Render the component
    render(<CMAHeatmap />);

    // Assert the heatmap title is rendered
    expect(screen.getByText("Interactive CMA Housing Heatmap")).toBeInTheDocument();
  });
});
