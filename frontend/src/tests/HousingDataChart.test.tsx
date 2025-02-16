import { render, screen } from "@testing-library/react";
import HousingDataChart from "../components/HousingDataChart";
import App from "../App";
import React from "react";

// Mock an API call inside HousingDataChart component
jest.mock("axios", () => ({
  get: jest.fn(() =>
    Promise.resolve({
      data: [{ city: "Toronto", starts: 200, completions: 150 }],
    })
  ),
}));
//Testing the housing data chart component
describe("HousingDataChart Component", () => {
  it("renders the chart title", async () => {
    //render the chart
    render(<HousingDataChart />);
    //test to see if the chart shows up and is on the page
    expect(
      screen.getByText("Housing Starts and Completions")
    ).toBeInTheDocument();
  });
});
//Testing the app/home page
describe("App Component", () => {
  //Rendering the app and testing if the project pitch title is there
  it("renders the project title", () => {
    render(<App />);
    expect(screen.getByText("Project Pitch")).toBeInTheDocument();
  });
  //Testing the housing data chart to see if it shows up on app
  it("renders the housing data chart component", () => {
    render(<App />);
    expect(
      screen.getByText("Housing Starts and Completions")
    ).toBeInTheDocument();
  });
});
