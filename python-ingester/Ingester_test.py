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

class FakeResponse:
    def __init__(self, json_data, status_code):
        self._json_data = json_data
        self.status_code = status_code

    def json(self):
        return self._json_data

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

# --- EXISTING TESTS ---
def test_transform_employment_data(ingester, mock_employment_response):
    transformed = ingester.transform_employment_data(mock_employment_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1

def test_transform_housing_data(ingester, mock_housing_response):
    transformed = ingester.transform_housing_data(mock_housing_response)
    assert isinstance(transformed, list)
    assert len(transformed) == 1

def test_record_exists_true(ingester):
    fake_conn = FakeConnection((1,))
    assert ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto") is True

def test_record_exists_false(ingester):
    fake_conn = FakeConnection(None)
    assert ingester.record_exists(fake_conn, "housing_starts_and_completions", 2025, 1, "Toronto") is False

def test_record_exists_single_true(ingester):
    fake_conn = FakeConnection((1,))
    assert ingester.record_exists_single(fake_conn, "employment_data", "rec_num", 1) is True

def test_record_exists_single_false(ingester):
    fake_conn = FakeConnection(None)
    assert ingester.record_exists_single(fake_conn, "employment_data", "rec_num", 1) is False

def test_fetch_employment_data_offset(monkeypatch, ingester):
    def fake_get(url, headers):
        return FakeResponse([{"REC_NUM": "1"}], 200)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_employment_data_offset(0)
    assert isinstance(data, list)

def test_fetch_housing_data_offset(monkeypatch, ingester):
    def fake_get(url, headers):
        return FakeResponse([{"Year": "2025", "CMA": "Toronto"}], 200)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_housing_data_offset(0)
    assert isinstance(data, list)

def test_get_and_update_ingestion_date(tmp_path, ingester):
    test_file = tmp_path / "dateStamp_test.txt"
    assert ingester.get_last_ingestion_date(str(test_file)) is None
    ingester.update_ingestion_date(str(test_file))
    date_str = ingester.get_last_ingestion_date(str(test_file))
    datetime.strptime(date_str, "%Y-%m-%d")

def test_safe_int(ingester):
    assert ingester.safe_int("1,234") == 1234
    assert ingester.safe_int("") == 0
    assert ingester.safe_int(None) == 0
    assert ingester.safe_int("abc") == 0
    assert ingester.safe_int(42) == 42

# --- FLOW TESTS ---
def test_run_employment(monkeypatch, ingester):
    inserted = []
    monkeypatch.setattr(ingester, "fetch_employment_data_offset", lambda x: [{"REC_NUM": 1}] if x == 0 else [])
    monkeypatch.setattr(ingester, "insert_employment_data", lambda data: inserted.append(data))
    monkeypatch.setattr(ingester, "update_ingestion_date", lambda x: None)
    ingester.run_employment()
    assert len(inserted) == 1

def test_run_housing(monkeypatch, ingester):
    inserted = []
    monkeypatch.setattr(ingester, "fetch_housing_data_offset", lambda x: [{"Year": "2025", "CMA": "Toronto"}] if x == 0 else [])
    monkeypatch.setattr(ingester, "insert_housing_data", lambda data: inserted.append(data))
    monkeypatch.setattr(ingester, "update_ingestion_date", lambda x: None)
    ingester.run_housing()
    assert len(inserted) == 1

def test_run(monkeypatch, ingester):
    monkeypatch.setattr(ingester, "run_employment", lambda: None)
    monkeypatch.setattr(ingester, "run_housing", lambda: None)
    ingester.run()

# ============================
# NEW TESTS PER TEST PLAN BELOW
# ============================

# Test API failure handling
def test_fetch_employment_data_offset_api_failure(monkeypatch, ingester):
    def fake_get(url, headers):
        return FakeResponse(None, 500)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_employment_data_offset(0)
    assert data == []

# Test empty API response handling
def test_fetch_employment_data_offset_empty(monkeypatch, ingester):
    def fake_get(url, headers):
        return FakeResponse([], 200)
    monkeypatch.setattr(requests, "get", fake_get)
    data = ingester.fetch_employment_data_offset(0)
    assert data == []

# Test simulated database constraint violation on insert
def test_insert_employment_data_constraint_violation(monkeypatch, ingester):
    class FakeCursorWithError(FakeCursor):
        def execute(self, query, params):
            raise Exception("IntegrityError: Duplicate entry")

    class FakeConnectionWithError(FakeConnection):
        def cursor(self):
            return FakeCursorWithError(None)

    monkeypatch.setattr("pymysql.connect", lambda **kwargs: FakeConnectionWithError(None))
    with pytest.raises(Exception) as exc_info:
        ingester.insert_employment_data([(1, 2025, 1, 1, 35, 4, 3, 2, 1, 6, 5, 1, 1, 1, 2, 3, 10, 2, 25.50, 1, 1, 2, 0, 1, 1, 1, 1.0)])
    assert "IntegrityError" in str(exc_info.value)

# (Optional) Example real DB integration test if using test database
# @pytest.mark.integration
# def test_real_db_insertion(test_db_connection):
#     cursor = test_db_connection.cursor()
#     cursor.execute("INSERT INTO employment_data (rec_num, survyear, survmnth) VALUES (999, 2025, 1)")
#     test_db_connection.commit()
#     cursor.execute("SELECT COUNT(*) FROM employment_data WHERE rec_num = 999")
#     assert cursor.fetchone()[0] == 1
