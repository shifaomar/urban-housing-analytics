import pytest
from datetime import datetime
from DataIngester import HousingDataIngester

# --- Fake classes for testing record_exists and fetch_data ---
class FakeCursor:
    def __init__(self, result):
        self.result = result

    def execute(self, query, params):
        self.query = query
        self.params = params

    def fetchone(self):
        return self.result

    def __enter__(self):
        return self

    def __exit__(self, exc_type, exc_val, exc_tb):
        pass

class FakeConnection:
    def __init__(self, result):
        self.result = result

    def cursor(self):
        return FakeCursor(self.result)

    def close(self):
        pass

class FakeResponse:
    def __init__(self, json_data, status_code):
        self._json_data = json_data
        self.status_code = status_code

    def json(self):
        return self._json_data

# --- Pytest Fixtures ---
@pytest.fixture
def ingester():
    return HousingDataIngester()

@pytest.fixture
def mock_housing_response():
    return [
        {
            "Year": 2025,
            "Month": 1,
            "CMA": "Toronto",
            "Singles_starts": 100,
            "Semis_starts": 50,
            "Row_starts": 20,
            "Apt_other_starts": 80,
            "Total_starts": 250,
            "Singles_complete": 90,
            "Semis_complete": 45,
            "Row_complete": 18,
            "Apt_other_complete": 75,
            "Total_complete": 228
        }
    ]

@pytest.fixture
def mock_apartment_starts_response():
    return [
        {
            "Year": 2025,
            "Month": 1,
            "CMA": "Toronto",
            "Structure_1_5": 2,
            "Units_1_5": 10,
            "Structure_6_19": 1,
            "Units_6_19": 15,
            "Structure_20_49": 0,
            "Units_20_49": 0,
            "Structure_50_99": 0,
            "Units_50_99": 0,
            "Structure_100_199": 0,
            "Units_100_199": 0,
            "Structure_200_plus": 0,
            "Units_200_plus": 0,
            "Total_Structure": 3,
            "Total_Units": 25
        }
    ]

@pytest.fixture
def mock_apartment_completions_response():
    return [
        {
            "Year": 2025,
            "Month": 1,
            "CMA": "Toronto",
            "Structure_1_5": 3,
            "Units_1_5": 12,
            "Structure_6_19": 2,
            "Units_6_19": 18,
            "Structure_20_49": 1,
            "Units_20_49": 5,
            "Structure_50_99": 0,
            "Units_50_99": 0,
            "Structure_100_199": 0,
            "Units_100_199": 0,
            "Structure_200_plus": 0,
            "Units_200_plus": 0,
            "Total_Structure": 6,
            "Total_Units": 35
        }
    ]

# --- New Fixtures for Additional Datasets ---
@pytest.fixture
def mock_employment_response():
    return [
        {
            "rec_num": 1,
            "survyear": 2025,
            "survmnth": 1,
            "lfsstat": 1,
            "prov": 35,
            "cma": 4,
            "age_12": 3,
            "age_6": 2,
            "sex": 1,
            "marstat": 6,
            "educ": 5,
            "mjh": 1,
            "everwork": 1,
            "ftptlast": 1,
            "cowmain": 2,
            "immig": 3,
            "NAICS_21": 10,
            "NOC_10": 2,
            "HRLYEARN": 25.50,
            "UNION": 1,
            "PERMTEMP": 1,
            "FIRMSIZE": 2,
            "DURUNEMP": 0,
            "FLOWUNEM": 1,
            "SCHOOLN": 1,
            "EFAMTYPE": 1,
            "FINALWT": 1.0
        }
    ]

@pytest.fixture
def mock_housing_projects_response():
    return [
        {
            "project_id": 101,
            "city": "Hamilton",
            "project_type": "Residential",
            "start_date": "2025-01-01",
            "completion_date": "2026-01-01",
            "units_completed": 50
        }
    ]

@pytest.fixture
def mock_demographics_response():
    return [
        {
            "city": "Toronto",
            "population": 3000000,
            "family_size_average": 3.20,
            "single_income_percentage": 45.50,
            "unemployment_rate": 5.00
        }
    ]

@pytest.fixture
def mock_housing_demand_response():
    return [
        {
            "city": "Hamilton",
            "housing_demand_score": 80,
            "demand_type": "Family housing"
        }
    ]

# --- Tests for Transformation Functions ---
def test_transform_housing_data(ingester, mock_housing_response):
    transformed = ingester.transform_housing_data(mock_housing_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # There should be 13 elements in the tuple (matching the table columns)
    assert len(record) == 13
    expected = (2025, 1, "Toronto", 100, 50, 20, 80, 250, 90, 45, 18, 75, 228)
    assert record == expected

def test_transform_apartment_starts_data(ingester, mock_apartment_starts_response):
    transformed = ingester.transform_apartment_starts_data(mock_apartment_starts_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # Expecting 17 elements in the tuple (matching the table columns)
    assert len(record) == 17
    expected = (2025, 1, "Toronto", 2, 10, 1, 15, 0, 0, 0, 0, 0, 0, 0, 0, 3, 25)
    assert record == expected

def test_transform_apartment_completions_data(ingester, mock_apartment_completions_response):
    transformed = ingester.transform_apartment_completions_data(mock_apartment_completions_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # Expecting 17 elements in the tuple
    assert len(record) == 17
    expected = (2025, 1, "Toronto", 3, 12, 2, 18, 1, 5, 0, 0, 0, 0, 0, 0, 6, 35)
    assert record == expected

def test_transform_employment_data(ingester, mock_employment_response):
    transformed = ingester.transform_employment_data(mock_employment_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # Expected tuple has 27 elements matching the table columns
    expected = (
        1,    # rec_num
        2025, # survyear
        1,    # survmnth
        1,    # lfsstat
        35,   # prov
        4,    # cma
        3,    # age_12
        2,    # age_6
        1,    # sex
        6,    # marstat
        5,    # educ
        1,    # mjh
        1,    # everwork
        1,    # ftptlast
        2,    # cowmain
        3,    # immig
        10,   # NAICS_21
        2,    # NOC_10
        25.50,# HRLYEARN
        1,    # UNION (maps to UNIONN)
        1,    # PERMTEMP
        2,    # FIRMSIZE
        0,    # DURUNEMP
        1,    # FLOWUNEM
        1,    # SCHOOLN
        1,    # EFAMTYPE
        1.0   # FINALWT
    )
    assert record == expected

def test_transform_housing_projects_data(ingester, mock_housing_projects_response):
    transformed = ingester.transform_housing_projects_data(mock_housing_projects_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    expected = (101, "Hamilton", "Residential", "2025-01-01", "2026-01-01", 50)
    assert record == expected

def test_transform_demographics_data(ingester, mock_demographics_response):
    transformed = ingester.transform_demographics_data(mock_demographics_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    expected = ("Toronto", 3000000, 3.20, 45.50, 5.00)
    assert record == expected

def test_transform_housing_demand_data(ingester, mock_housing_demand_response):
    transformed = ingester.transform_housing_demand_data(mock_housing_demand_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    expected = ("Hamilton", 80, "Family housing")
    assert record == expected

# --- Tests for Database Record Existence Check ---
def test_record_exists_true(ingester):
    fake_conn = FakeConnection((1,))  # Simulate that a record exists (fetchone returns non-None)
    exists = ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto")
    assert exists is True

def test_record_exists_false(ingester):
    fake_conn = FakeConnection(None)  # Simulate no record found (fetchone returns None)
    exists = ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto")
    assert exists is False

def test_record_exists_single_true(ingester):
    fake_conn = FakeConnection((1,))
    exists = ingester.record_exists_single(fake_conn, "Demographics", "city", "Toronto")
    assert exists is True

def test_record_exists_single_false(ingester):
    fake_conn = FakeConnection(None)
    exists = ingester.record_exists_single(fake_conn, "Demographics", "city", "Toronto")
    assert exists is False

# --- Test for API Fetching (using monkeypatch) ---
def test_fetch_data(monkeypatch, ingester):
    def fake_get(url, headers, params):
        return FakeResponse([{"Year": 2025, "Month": 1, "CMA": "Toronto", "Singles_starts": 100}], 200)
    monkeypatch.setattr("requests.get", fake_get)
    data = ingester.fetch_data("https://fakeapi.com")
    assert isinstance(data, list)
    assert len(data) > 0

# --- Tests for Timestamp File Functions ---
def test_get_and_update_ingestion_date(tmp_path, ingester):
    # Use a temporary file for dateStamp.txt
    test_file = tmp_path / "dateStamp.txt"
    ingester.date_stamp_file = str(test_file)
    
    # Initially, the file should not exist, so get_last_ingestion_date() returns None
    assert ingester.get_last_ingestion_date() is None

    # Update the ingestion date, then read it back
    ingester.update_ingestion_date()
    date_str = ingester.get_last_ingestion_date()
    # Verify that date_str is in the expected YYYY-MM-DD format
    datetime.strptime(date_str, "%Y-%m-%d")  # Will raise ValueError if the format is incorrect
