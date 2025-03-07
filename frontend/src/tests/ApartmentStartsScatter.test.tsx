import React from "react";
import { render, screen, waitFor } from "@testing-library/react";
import axios from "axios";
import ApartmentStartsScatter from "../components/ApartmentStartsScatter";

jest.mock("axios");
const mockedAxios = axios as jest.Mocked<typeof axios>;

describe("ApartmentStartsScatter", () => {
  it("renders scatter plot data after fetch", async () => {
    // Mock API response
    mockedAxios.get.mockResolvedValueOnce({
      data: [
        { city: "Hamilton", unemploymentRate: 6.2, apartmentStarts: 90 },
        { city: "Toronto",  unemploymentRate: 5.1, apartmentStarts: 150 },
      ],
    });

    render(<ApartmentStartsScatter />);

    // Initially show loading
    expect(screen.getByText(/Loading data/i)).toBeInTheDocument();

    // Wait for data to load
    await waitFor(() => {
      expect(screen.queryByText(/Loading data/i)).not.toBeInTheDocument();
      // Confirm that the city names or some data appear in the tooltip or legend
      expect(screen.getByText(/Hamilton/i)).toBeInTheDocument();
      expect(screen.getByText(/Toronto/i)).toBeInTheDocument();
    });
  });
});
