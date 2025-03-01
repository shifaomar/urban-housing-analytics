import { render, screen} from "@testing-library/react";
//!!!!!!!!!!!!!!!!!import { fireEvent, waitFor } from "@testing-library/react";
import HousingDataChart from "../components/HousingDataChart";
import App from "../App";
import React from "react";
//import axios from "axios";
//import { act } from "react-dom/test-utils";

// Mock API call inside HousingDataChart component
jest.mock("axios");
//!!!!!!!!!!!const mockedAxios = axios as jest.Mocked<typeof axios>;

describe("HousingDataChart Component", () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  it("renders the chart title", () => {
    render(<HousingDataChart />);
    expect(screen.getByText("Housing Starts and Completions")).toBeInTheDocument();
  });

  /*it("renders dropdowns for selecting year and month", () => {
    render(<HousingDataChart />);
    expect(screen.getByLabelText("Year:")).toBeInTheDocument();
    expect(screen.getByLabelText("Month:")).toBeInTheDocument();
  });*/

  /*!!!!!!!!!!!!!!!!it("fetches data and updates the chart when year and month change", async () => {
    mockedAxios.get.mockResolvedValueOnce({
      data: {
        Toronto: { starts: [{ totalStarts: 200 }], completions: [{ totalComplete: 150 }] },
        Hamilton: { starts: [{ totalStarts: 100 }], completions: [{ totalComplete: 80 }] }
      }
    });
    
    render(<HousingDataChart />);
    
    // Simulate selecting a different year/month
    fireEvent.change(screen.getByLabelText("Year:"), { target: { value: "2023" } });
    fireEvent.change(screen.getByLabelText("Month:"), { target: { value: "05" } });

    await waitFor(() => expect(axios.get).toHaveBeenCalledTimes(1));
    expect(axios.get).toHaveBeenCalledWith("/api/housings/comparison?cities=Toronto,Hamilton&after=2023-05&before=2023-05");
  });*/
});

describe("App Component", () => {
  it("renders the project title", () => {
    render(<App />);
    expect(screen.getByText("Project Pitch")).toBeInTheDocument();
  });

  it("renders the housing data chart component", () => {
    render(<App />);
    expect(screen.getByText("Housing Starts and Completions")).toBeInTheDocument();
  });
});
