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
