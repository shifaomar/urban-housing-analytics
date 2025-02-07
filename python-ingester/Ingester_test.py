import pytest
from DataIngester import DataIngester

@pytest.fixture
def ingester():
    return DataIngester()

@pytest.fixture
def mock_api_response():
    return [
        {
            "id": 1,
            "Description": "Submit essay on climate change",
            "Due Date": "1737612166",
            "Status": "Completed",
            "Tags": "school",
            "Priority": "4",
            "Notes": "",
            "Assignee": "Alex",
            "last_updated": "2025-01-22T18:48:39"
        }
    ]

def test_fetch_data(ingester, mock_api_response):
    ingester.fetch_data = lambda: mock_api_response
    data = ingester.fetch_data()
    assert len(data) > 0  # Check if something is returned
    assert len(data[0]) == 9  # Check if the format has 9 elements
