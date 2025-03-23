import React from "react";
import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import CMAHeatmap from "../components/CMAHeatmap";
import axios from "axios";

// Mock axios
jest.mock("axios");
const mockedAxios = axios as jest.Mocked<typeof axios>;

// Mock Recharts components so that all necessary components render predictable elements.
jest.mock("recharts", () => {
  return {
    ResponsiveContainer: ({ children }: { children: React.ReactNode }) => <div>{children}</div>,
    LineChart: ({ children }: { children: React.ReactNode }) => (
      <div data-testid="line-chart">{children}</div>
    ),
    Legend: () => <div data-testid="legend-test">Housing Completions | Avg Hourly Earnings</div>,
    CartesianGrid: () => <div data-testid="cartesian-grid" />,
    XAxis: () => <div data-testid="x-axis">XAxis</div>,
    YAxis: () => <div data-testid="y-axis">YAxis</div>,
    Tooltip: () => <div data-testid="tooltip">Tooltip</div>,
    Line: () => <div data-testid="line">Line</div>,
  };
});

// Dummy API response matching expected structure.
const mockResponse = {
  data: {
    housingData: [
      { year: 2024, month: 1, totalCompletions: 100 },
      { year: 2024, month: 2, totalCompletions: 150 },
    ],
    employmentData: [
      { year: 2024, month: 1, avgHourlyEarnings: 20 },
      { year: 2024, month: 2, avgHourlyEarnings: 25 },
    ],
  },
};

describe("CMAHeatmap Component", () => {
  beforeEach(() => {
    mockedAxios.get.mockClear();
    mockedAxios.get.mockResolvedValue(mockResponse);
  });

  it("renders the component title and filter controls", async () => {
    const { container } = render(<CMAHeatmap />);
    // Verify that the main title is rendered.
    expect(
      await screen.findByText("Interactive Dual Axis Chart")
    ).toBeInTheDocument();

    // Check that the filter labels are rendered.
    expect(screen.getByText(/Start Date:/i)).toBeInTheDocument();
    expect(screen.getByText(/End Date:/i)).toBeInTheDocument();
    expect(screen.getByText(/CMA:/i)).toBeInTheDocument();

    // Verify that input elements of type "month" exist.
    const monthInputs = container.querySelectorAll("input[type='month']");
    expect(monthInputs.length).toBeGreaterThanOrEqual(2);

    // Verify that a select element exists.
    const selectElement = container.querySelector("select");
    expect(selectElement).toBeInTheDocument();
  });

  it("displays loading state then renders chart data on successful API call", async () => {
    const { container } = render(<CMAHeatmap />);
    // Initially, the loading message should be visible.
    expect(screen.getByText(/Loading heatmap data.../i)).toBeInTheDocument();

    // Wait for the API call to complete.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());

    // Wait until the loading message is removed.
    await waitFor(() =>
      expect(screen.queryByText(/Loading heatmap data.../i)).toBeNull()
    );

    // Wait for the mocked LineChart to appear.
    await waitFor(() =>
      expect(screen.getByTestId("line-chart")).toBeInTheDocument()
    );

    // Optionally, also verify that the mocked Legend appears.
    expect(screen.getByTestId("legend-test")).toBeInTheDocument();
  });

  it("displays an error message if API call fails", async () => {
    mockedAxios.get.mockRejectedValueOnce(new Error("API Error"));
    render(<CMAHeatmap />);

    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    await waitFor(() =>
      expect(
        screen.getByText(/Error loading heatmap data\./i)
      ).toBeInTheDocument()
    );
  });

  it("triggers a re-fetch when filter controls change", async () => {
    const { container } = render(<CMAHeatmap />);

    // Wait for the initial API call.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(1));

    // Find an input element of type "month" (assume the first is for the start date).
    const monthInputs = container.querySelectorAll("input[type='month']");
    const startDateInput = monthInputs[0] as HTMLInputElement;
    expect(startDateInput).toBeInTheDocument();
    expect(startDateInput.value).toBe("2024-01");

    // Change the start date value.
    fireEvent.change(startDateInput, { target: { value: "2024-02" } });

    // Wait for a second API call triggered by the filter change.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(2));
  });
});
