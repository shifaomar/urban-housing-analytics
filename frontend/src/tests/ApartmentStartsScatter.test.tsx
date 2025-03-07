// src/tests/ApartmentStartsScatter.test.tsx

import React from "react";
import { render, screen, waitFor } from "@testing-library/react";
import axios from "axios";
import ApartmentStartsScatter from "../components/ApartmentStartsScatter";

// Mock axios to simulate the backend API call
jest.mock("axios", () => ({
  get: jest.fn(() =>
    Promise.resolve({
      data: [
        { city: "Hamilton", unemploymentRate: 6.2, apartmentStarts: 90 },
        { city: "Toronto",  unemploymentRate: 5.1, apartmentStarts: 150 },
      ],
    })
  ),
}));

describe("ApartmentStartsScatter Component", () => {
  it("renders the scatter plot chart header", async () => {
    render(<ApartmentStartsScatter />);
    
    // The header text should be rendered immediately (or once data is loaded)
    const header = screen.getByText("Apartment Starts vs. Unemployment Ratio for 2024-10 to 2024-11");
    expect(header).toBeInTheDocument();
  });
  
  it("renders the component without the loading message after data fetch", async () => {
    render(<ApartmentStartsScatter />);
    
    // Wait for the loading text to disappear after the data is fetched.
    await waitFor(() => {
      expect(screen.queryByText(/Loading data/i)).not.toBeInTheDocument();
    });
    
    // Verify that the header remains visible
    expect(screen.getByText("Apartment Starts vs. Unemployment Ratio for 2024-10 to 2024-11")).toBeInTheDocument();
  });
});
