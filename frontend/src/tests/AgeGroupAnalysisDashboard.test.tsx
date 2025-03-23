// AgeGroupAnalysisDashboard.test.tsx

import React from "react";
import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import axios from "axios";
import { renderCustomBarShape } from "../components/AgeGroupAnalysisDashboard";

// Define an interface for any object props
interface BarProps {
  onBarClick?: (data: { ageGroup: string; count: number }) => void;
  [key: string]: unknown;
}

interface CustomBarShapeProps {
  x: number;
  y: number;
  width: number;
  height: number;
  fill: string;
  payload: { ageGroup: string; count: number };
  onBarClick: (data: { ageGroup: string; count: number }) => void;
  dataKey: string; // Added required property
}

// --- Global axios mock ---
jest.mock("axios");
const mockedAxios = axios as jest.Mocked<typeof axios>;

// --- FULL Recharts Mock ---
// This mock fully overrides Recharts so that no internal context is required.
// (Every component that might call a hook internally is replaced with a simple stub.)
jest.mock("recharts", () => ({
  ResponsiveContainer: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
  BarChart: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
  LineChart: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
  CartesianGrid: () => <div>CartesianGrid</div>,
  XAxis: () => <div>XAxis</div>,
  YAxis: () => <div>YAxis</div>,
  Tooltip: () => <div>Tooltip</div>,
  Legend: () => <div>Legend</div>,
  Line: () => <div>Line</div>,
  // Our Bar override renders a clickable div with data-testid="age-bar".
  Bar: (props: BarProps) => (
    <div
      data-testid="age-bar"
      onClick={() => props.onBarClick?.({ ageGroup: "1", count: 853 })}
    >
      Bar
    </div>
  ),
}));

// --- Import the component AFTER the Recharts mock ---
import AgeGroupAnalysisDashboard from "../components/AgeGroupAnalysisDashboard";

// --- Sample API response ---
const mockResponse = {
  labourData: { "1": 853, "2": 898 },
  housingData: [
    { year: 2024, month: 10, completions: 2364 },
    { year: 2024, month: 11, completions: 1406 },
  ],
};

//
// STANDARD TESTS
//
describe("AgeGroupAnalysisDashboard Component (Standard)", () => {
  beforeEach(() => {
    mockedAxios.get.mockClear();
  });

  test("renders filter controls and loads dashboard data", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(
      <div style={{ width: "800px", height: "600px" }}>
        <AgeGroupAnalysisDashboard />
      </div>
    );

    // Verify filter controls.
    expect(screen.getByLabelText(/City/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/From/i)).toBeInTheDocument();
    expect(screen.getByLabelText(/To/i)).toBeInTheDocument();

    // Wait for API call and verify chart titles.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.getByText(/Age Group Distribution/i)).toBeInTheDocument();
    expect(screen.getByText(/Monthly Housing Completions/i)).toBeInTheDocument();
  });

  test("displays error message if API fails", async () => {
    mockedAxios.get.mockRejectedValueOnce(new Error("API Error"));
    render(<AgeGroupAnalysisDashboard />);
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.getByText(/Failed to load dashboard data/i)).toBeInTheDocument();
  });

  test("validates that start date is before end date", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);
    const fromInput = screen.getByLabelText(/From/i) as HTMLInputElement;
    const toInput = screen.getByLabelText(/To/i) as HTMLInputElement;
    const applyButton = screen.getByText(/Apply Filter/i);
    fireEvent.change(fromInput, { target: { value: "2024-12" } });
    fireEvent.change(toInput, { target: { value: "2024-01" } });
    fireEvent.click(applyButton);
    expect(screen.getByText(/Start date must be before end date/i)).toBeInTheDocument();
  });

  test("displays loading state before data is fetched", async () => {
    let resolveFetch!: (value: { data: typeof mockResponse }) => void;
    const fetchPromise = new Promise<{ data: typeof mockResponse }>((resolve) => {
      resolveFetch = resolve;
    });
    mockedAxios.get.mockReturnValueOnce(fetchPromise);
    render(<AgeGroupAnalysisDashboard />);
    expect(screen.getByText(/Loading dashboard data.../i)).toBeInTheDocument();
    resolveFetch({ data: mockResponse });
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.queryByText(/Loading dashboard data.../i)).toBeNull();
  });
  
  test("displays fallback messages when API returns empty data", async () => {
    const emptyResponse = { labourData: {}, housingData: [] };
    mockedAxios.get.mockResolvedValueOnce({ data: emptyResponse });
    render(<AgeGroupAnalysisDashboard />);
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.getByText(/No age group data available./i)).toBeInTheDocument();
    expect(screen.getByText(/No housing completion data available./i)).toBeInTheDocument();
  });

  test("updates dashboard data when city is changed", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(1));
    expect(mockedAxios.get.mock.calls[0][0]).toContain("city=Hamilton");
    const citySelect = screen.getByLabelText(/City/i);
    fireEvent.change(citySelect, { target: { value: "Toronto" } });
    const torontoResponse = { labourData: { "1": 1000 }, housingData: [] };
    mockedAxios.get.mockResolvedValueOnce({ data: torontoResponse });
    fireEvent.click(screen.getByText(/Apply Filter/i));
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(2));
    expect(mockedAxios.get.mock.calls[1][0]).toContain("city=Toronto");
    expect(screen.getByText(/No housing completion data available./i)).toBeInTheDocument();
  });

  test("makes a new request when filters are re-applied", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(<AgeGroupAnalysisDashboard />);
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(1));
    fireEvent.change(screen.getByLabelText(/From/i), { target: { value: "2024-02" } });
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    fireEvent.click(screen.getByText(/Apply Filter/i));
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(2));
  });
});

//
// Additional Tests for Render and Shape Logic
//
describe("AgeGroupAnalysisDashboard - Render and Shape Logic", () => {
  test("renders dashboard and loads API data successfully", async () => {
    mockedAxios.get.mockResolvedValueOnce({ data: mockResponse });
    render(
      <div style={{ width: "800px", height: "600px" }}>
        <AgeGroupAnalysisDashboard />
      </div>
    );
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    expect(screen.getByText(/Age Group Distribution/i)).toBeInTheDocument();
    expect(screen.getByText(/Monthly Housing Completions/i)).toBeInTheDocument();
  });

  test("renders the custom bar shape and handles click", () => {
    // Create a mock click handler.
    const handleBarClick = jest.fn();
    // Directly render the custom bar shape using the proper type.
    render(
      renderCustomBarShape({
        x: 0,
        y: 0,
        width: 100,
        height: 50,
        fill: "#8884d8",
        payload: { ageGroup: "1", count: 853 },
        onBarClick: handleBarClick,
        dataKey: "count", // Provide the required dataKey property
      } as CustomBarShapeProps)
    );
    const ageBar = screen.getByTestId("age-bar");
    fireEvent.click(ageBar);
    expect(handleBarClick).toHaveBeenCalledWith({ ageGroup: "1", count: 853 });
  });
});
