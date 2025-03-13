import React from "react";
import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import AgeGroupAnalysisDashboard from "../components/AgeGroupAnalysisDashboard";
import axios from "axios";

// Mock axios for our tests
jest.mock("axios");
const mockedAxios = axios as jest.Mocked<typeof axios>;

describe("AgeGroupAnalysisDashboard Component", () => {
  const mockResponse = {
    labourData: {
      "1": 853,
      "2": 898,
      "3": 936,
      "4": 866,
      "5": 914,
      "6": 944,
      "7": 864,
      "8": 1008,
      "9": 954,
      "10": 951,
      "11": 786,
      "12": 1792,
    },
    housingData: [
      { year: 2024, month: 10, completions: 2364 },
      { year: 2024, month: 11, completions: 1406 },
    ],
  };

  beforeEach(() => {
    // Clear any previous mocks
    mockedAxios.get.mockClear();
  });

  test("renders filter controls and loads dashboard data", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);

    // Verify filter controls are rendered
    expect(screen.getByLabelText(/City/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/From/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/To/i)).toBeInTheDocument();

    // Wait for axios call and data loading
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());

    // Verify that chart titles appear
    expect(screen.getByText(/Age Group Distribution/i)).toBeInTheDocument();
    expect(screen.getByText(/Monthly Housing Completions/i)).toBeInTheDocument();
  });

  test("opens drill-down modal when an age bar is clicked", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);

    // Wait for data to load
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());

    // Find the age bar element (using the test id we added)
    const ageBar = screen.getByTestId("age-bar");
    fireEvent.click(ageBar);

    // Check that the drill-down modal opens with the proper details
    expect(await screen.findByText(/Drill Down Details/i)).toBeInTheDocument();
    expect(screen.getByText(/Age Group:/i)).toBeInTheDocument();
  });

  test("displays error message if API fails", async () => {
    mockedAxios.get.mockRejectedValueOnce(new Error("API Error"));
    render(<AgeGroupAnalysisDashboard />);

    // Wait for axios call and error handling
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.getByText(/Failed to load dashboard data/i)).toBeInTheDocument();
  });

  test("validates that start date is before end date", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);

    const fromInput = screen.getByLabelText(/From/i) as HTMLInputElement;
    const toInput = screen.getByLabelText(/To/i) as HTMLInputElement;
    const applyButton = screen.getByText(/Apply Filter/i);

    // Set an invalid date range: start date later than end date.
    fireEvent.change(fromInput, { target: { value: "2024-12" } });
    fireEvent.change(toInput, { target: { value: "2024-01" } });
    fireEvent.click(applyButton);

    // Expect to see the validation error
    expect(screen.getByText(/Start date must be before end date/i)).toBeInTheDocument();
  });
});
