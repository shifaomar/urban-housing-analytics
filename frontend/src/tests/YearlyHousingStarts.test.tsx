import React from "react";
import { render, screen, waitFor, fireEvent } from "@testing-library/react";
import YearlyHousingStarts from "../components/YearlyHousingStarts"; // Adjust path as needed
import axios from "axios";

// Mock axios
jest.mock("axios");
const mockedAxios = axios as jest.Mocked<typeof axios>;

// Dummy API response to simulate housing data for two cities.
const mockResponse = {
  data: {
    Toronto: {
      starts: [
        {
          year: 2024,
          month: 1,
          singlesStarts: 200,
          semisStarts: 50,
          rowStarts: 30,
          aptOtherStarts: 20,
          totalStarts: 300,
        },
      ],
      completions: [
        {
          year: 2024,
          month: 1,
          singlesComplete: 180,
          semisComplete: 40,
          rowComplete: 25,
          aptOtherComplete: 15,
          totalComplete: 260,
        },
      ],
    },
    Hamilton: {
      starts: [
        {
          year: 2024,
          month: 1,
          singlesStarts: 100,
          semisStarts: 20,
          rowStarts: 15,
          aptOtherStarts: 10,
          totalStarts: 145,
        },
      ],
      completions: [
        {
          year: 2024,
          month: 1,
          singlesComplete: 90,
          semisComplete: 15,
          rowComplete: 10,
          aptOtherComplete: 5,
          totalComplete: 120,
        },
      ],
    },
  },
};

describe("YearlyHousingStarts Component", () => {
  beforeEach(() => {
    mockedAxios.get.mockClear();
    mockedAxios.get.mockResolvedValue(mockResponse);
  });

  it("renders the component title and filter controls", async () => {
    render(<YearlyHousingStarts />);
    // Check that the main title is rendered.
    expect(
      await screen.findByText("Housing Starts and Completions")
    ).toBeInTheDocument();
    // Verify that filter controls (e.g., the "From:" label) are present.
    expect(screen.getByText(/From:/i)).toBeInTheDocument();
    expect(screen.getAllByRole("combobox").length).toBeGreaterThan(0);
  });

  it("displays loading state then renders chart data on successful API call", async () => {
    const { container } = render(<YearlyHousingStarts />);
    // Check that the loading message is visible initially.
    expect(screen.getByText(/Loading data.../i)).toBeInTheDocument();

    // Wait for the API call to complete.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());

    // Wait until the loading message is removed.
    await waitFor(() =>
      expect(screen.queryByText(/Loading data.../i)).toBeNull()
    );

    // Verify that the chart container (with the class "recharts-responsive-container") is in the document.
    expect(container.querySelector(".recharts-responsive-container")).toBeInTheDocument();
  });

  it("displays an error message if API call fails", async () => {
    mockedAxios.get.mockRejectedValueOnce(new Error("API Error"));
    render(<YearlyHousingStarts />);

    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalled());
    await waitFor(() =>
      expect(
        screen.getByText(/Failed to load data\. Please try again\./i)
      ).toBeInTheDocument()
    );
  });

  it("triggers a re-fetch when filter controls are changed", async () => {
    const { container } = render(<YearlyHousingStarts />);

    // Wait for the initial API call.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(1));

    // Find one of the select elements with the default value "2024".
    const selectElements = container.querySelectorAll("select");
    let fromYearSelect: HTMLSelectElement | null = null;
    selectElements.forEach((select) => {
      if (select.value === "2024") {
        fromYearSelect = select;
      }
    });
    expect(fromYearSelect).not.toBeNull();

    // Change the "fromYear" value to "2023".
    fireEvent.change(fromYearSelect!, { target: { value: "2023" } });

    // Wait for the component to trigger a second API call due to filter change.
    await waitFor(() => expect(mockedAxios.get).toHaveBeenCalledTimes(2));
  });
});
