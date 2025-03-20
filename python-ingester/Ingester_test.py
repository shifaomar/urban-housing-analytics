import json
import os
import time
from datetime import datetime
import pytest
import requests

from DataIngester import DataIngester

# --- Fake classes for testing DB record existence ---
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

# --- Fake Response for API calls ---
class FakeResponse:
    def __init__(self, json_data, status_code):
        self._json_data = json_data
        self.status_code = status_code

    def json(self):
        return self._json_data

# --- Pytest Fixtures ---
@pytest.fixture
def ingester():
    return DataIngester()

@pytest.fixture
def mock_employment_response():
    return [
        {
            "REC_NUM": 1,
            "SURVYEAR": 2025,
            "SURVMNTH": 1,
            "LFSSTAT": 1,
            "PROV": 35,
            "CMA": 4,
            "AGE_12": 3,
            "AGE_6": 2,
            "SEX": 1,
            "MARSTAT": 6,
            "EDUC": 5,
            "MJH": 1,
            "EVERWORK": 1,
            "FTPTLAST": 1,
            "COWMAIN": 2,
            "IMMIG": 3,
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
def mock_housing_response():
    return [
        {
            "Year": "2025",
            "Month": "1",
            "CMA": "Toronto",
            "Singles_starts": "100",
            "Semis_starts": "50",
            "Row_starts": "20",
            "Apt_other_starts": "80",
            "Total_starts": "250",
            "Singles_complete": "90",
            "Semis_complete": "45",
            "Row_complete": "18",
            "Apt_other_complete": "75",
            "Total_complete": "228"
        }
    ]

# --- Tests for Transformation Functions ---
def test_transform_employment_data(ingester, mock_employment_response):
    transformed = ingester.transform_employment_data(mock_employment_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # Expected tuple with 27 elements as defined in the transformation function
    expected = (
        1,     # REC_NUM
        2025,  # SURVYEAR
        1,     # SURVMNTH
        1,     # LFSSTAT
        35,    # PROV
        4,     # CMA
        3,     # AGE_12
        2,     # AGE_6
        1,     # SEX
        6,     # MARSTAT
        5,     # EDUC
        1,     # MJH
        1,     # EVERWORK
        1,     # FTPTLAST
        2,     # COWMAIN
        3,     # IMMIG
        10,    # NAICS_21
        2,     # NOC_10
        25.50, # HRLYEARN
        1,     # UNION (maps to UNIONN)
        1,     # PERMTEMP
        2,     # FIRMSIZE
        0,     # DURUNEMP
        1,     # FLOWUNEM
        1,     # SCHOOLN
        1,     # EFAMTYPE
        1.0    # FINALWT
    )
    assert record == expected

def test_transform_housing_data(ingester, mock_housing_response):
    transformed = ingester.transform_housing_data(mock_housing_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1
    record = transformed[0]
    # There should be 13 elements matching the table columns for housing data
    expected = (2025, 1, "Toronto", 100, 50, 20, 80, 250, 90, 45, 18, 75, 228)
    assert record == expected

# --- Tests for Database Record Existence Check ---
def test_record_exists_true(ingester):
    fake_conn = FakeConnection((1,))
    exists = ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto")
    assert exists is True

def test_record_exists_false(ingester):
    fake_conn = FakeConnection(None)
    exists = ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto")
    assert exists is False

def test_record_exists_single_true(ingester):
    fake_conn = FakeConnection((1,))
    exists = ingester.record_exists_single(fake_conn, "employment_data", "rec_num", 1)
    assert exists is True

def test_record_exists_single_false(ingester):
    fake_conn = FakeConnection(None)
    exists = ingester.record_exists_single(fake_conn, "employment_data", "rec_num", 1)
    assert exists is False

# --- Tests for API Fetching using monkeypatch ---
def test_fetch_employment_data_offset(monkeypatch, ingester):
    def fake_get(url, headers):
        if "offset=0" in url:
            return FakeResponse([{
                "REC_NUM": "1", "SURVYEAR": "2025", "SURVMNTH": "1", "LFSSTAT": "1",
                "PROV": "35", "CMA": "4", "AGE_12": "3", "AGE_6": "2", "SEX": "1", "MARSTAT": "6",
                "EDUC": "5", "MJH": "1", "EVERWORK": "1", "FTPTLAST": "1", "COWMAIN": "2", "IMMIG": "3",
                "NAICS_21": "10", "NOC_10": "2", "HRLYEARN": "25.50", "UNION": "1", "PERMTEMP": "1",
                "FIRMSIZE": "2", "DURUNEMP": "0", "FLOWUNEM": "1", "SCHOOLN": "1", "EFAMTYPE": "1",
                "FINALWT": "1.0"
            }], 200)
        return FakeResponse([], 200)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_employment_data_offset(0)
    assert isinstance(data, list)
    assert len(data) == 1

def test_fetch_housing_data_offset(monkeypatch, ingester):
    def fake_get(url, headers):
        if "offset=0" in url:
            return FakeResponse([{
                "Year": "2025", "Month": "1", "CMA": "Toronto",
                "Singles_starts": "100", "Semis_starts": "50", "Row_starts": "20",
                "Apt_other_starts": "80", "Total_starts": "250", "Singles_complete": "90",
                "Semis_complete": "45", "Row_complete": "18", "Apt_other_complete": "75",
                "Total_complete": "228"
            }], 200)
        return FakeResponse([], 200)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_housing_data_offset(0)
    assert isinstance(data, list)
    assert len(data) == 1

# --- Tests for Timestamp File Functions ---
def test_get_and_update_ingestion_date(tmp_path, ingester):
    test_file = tmp_path / "dateStamp_test.txt"
    # Initially, the file should not exist
    assert ingester.get_last_ingestion_date(str(test_file)) is None
    ingester.update_ingestion_date(str(test_file))
    date_str = ingester.get_last_ingestion_date(str(test_file))
    try:
        datetime.strptime(date_str, "%Y-%m-%d")
    except ValueError:
        pytest.fail("Date string is not in the expected format YYYY-MM-DD")

# --- Additional Tests to Boost Coverage ---

def test_safe_int(ingester):
    # Test conversion of a string with commas
    assert ingester.safe_int("1,234") == 1234
    # Test empty string returns 0
    assert ingester.safe_int("") == 0
    # Test None returns 0
    assert ingester.safe_int(None) == 0
    # Test non-numeric string returns 0
    assert ingester.safe_int("abc") == 0
    # Test numeric input remains unchanged
    assert ingester.safe_int(42) == 42

def test_run_employment(monkeypatch, ingester):
    inserted = []
    def fake_fetch_employment_data_offset(offset):
         if offset == 0:
             return [{
                 "REC_NUM": 1, "SURVYEAR": 2025, "SURVMNTH": 1, "LFSSTAT": 1,
                 "PROV": 35, "CMA": 4, "AGE_12": 3, "AGE_6": 2, "SEX": 1, "MARSTAT": 6,
                 "EDUC": 5, "MJH": 1, "EVERWORK": 1, "FTPTLAST": 1, "COWMAIN": 2,
                 "IMMIG": 3, "NAICS_21": 10, "NOC_10": 2, "HRLYEARN": 25.50,
                 "UNION": 1, "PERMTEMP": 1, "FIRMSIZE": 2, "DURUNEMP": 0,
                 "FLOWUNEM": 1, "SCHOOLN": 1, "EFAMTYPE": 1, "FINALWT": 1.0
             }]
         return []
    monkeypatch.setattr(ingester, "fetch_employment_data_offset", fake_fetch_employment_data_offset)
    def fake_insert_employment_data(data):
         inserted.append(data)
    monkeypatch.setattr(ingester, "insert_employment_data", fake_insert_employment_data)
    monkeypatch.setattr(ingester, "update_ingestion_date", lambda x: None)
    ingester.run_employment()
    # Should process one batch of employment data
    assert len(inserted) == 1

def test_run_housing(monkeypatch, ingester):
    inserted = []
    def fake_fetch_housing_data_offset(offset):
         if offset == 0:
             return [{
                 "Year": "2025", "Month": "1", "CMA": "Toronto",
                 "Singles_starts": "100", "Semis_starts": "50", "Row_starts": "20",
                 "Apt_other_starts": "80", "Total_starts": "250", "Singles_complete": "90",
                 "Semis_complete": "45", "Row_complete": "18", "Apt_other_complete": "75",
                 "Total_complete": "228"
             }]
         return []
    monkeypatch.setattr(ingester, "fetch_housing_data_offset", fake_fetch_housing_data_offset)
    def fake_insert_housing_data(data):
         inserted.append(data)
    monkeypatch.setattr(ingester, "insert_housing_data", fake_insert_housing_data)
    monkeypatch.setattr(ingester, "update_ingestion_date", lambda x: None)
    ingester.run_housing()
    # Should process one batch of housing data
    assert len(inserted) == 1

def test_run(monkeypatch, ingester):
    ran_employment = False
    ran_housing = False
    def fake_run_employment():
         nonlocal ran_employment
         ran_employment = True
    def fake_run_housing():
         nonlocal ran_housing
         ran_housing = True
    monkeypatch.setattr(ingester, "run_employment", fake_run_employment)
    monkeypatch.setattr(ingester, "run_housing", fake_run_housing)
    ingester.run()
    assert ran_employment is True
    assert ran_housing is True
