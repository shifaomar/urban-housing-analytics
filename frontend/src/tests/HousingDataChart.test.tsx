import { render, screen } from "@testing-library/react";
import HousingDataChart from "../components/HousingDataChart";
import App from "../App";
import React from "react";

// Mock an API call inside HousingDataChart component
jest.mock("axios", () => ({
  get: jest.fn(() =>
    Promise.resolve({
      data: {
        Toronto: {
          starts: [
            {
              singlesStarts: 200,
              semisStarts: 50,
              rowStarts: 30,
              aptOtherStarts: 20,
              totalStarts: 300,
            }
          ],
          completions: [
            {
              singlesComplete: 180,
              semisComplete: 40,
              rowComplete: 25,
              aptOtherComplete: 15,
              totalComplete: 260,
            }
          ]
        },
        Hamilton: {
          starts: [
            {
              singlesStarts: 100,
              semisStarts: 20,
              rowStarts: 15,
              aptOtherStarts: 10,
              totalStarts: 145,
            }
          ],
          completions: [
            {
              singlesComplete: 90,
              semisComplete: 15,
              rowComplete: 10,
              aptOtherComplete: 5,
              totalComplete: 120,
            }
          ]
        }
      },
    })
  ),
}));

// Testing the HousingDataChart component
describe("HousingDataChart Component", () => {
  it("renders the chart title", async () => {
    render(<HousingDataChart />);
    // Look for the chart title in the document
    expect(
      screen.getByText("Housing Starts and Completions Breakdown")
    ).toBeInTheDocument();
  });
});

// Testing the App component
describe("App Component", () => {
  it("renders the project title", () => {
    render(<App />);
    expect(screen.getByText("Project Pitch")).toBeInTheDocument();
  });

  it("renders the housing data chart component", () => {
    render(<App />);
    expect(
      screen.getByText("Housing Starts and Completions Breakdown")
    ).toBeInTheDocument();
  });
});
