import os
import pymysql
import ijson
from datetime import datetime

class HousingDataService:
    @staticmethod
    def safe_int(value):
        try:
            if value is None or value == "":
                return 0
            return int(value)
        except ValueError:
            return 0

    def __init__(self):
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        print("Housing DB configuration:", self.db_config)
        self.json_file = os.path.join(os.path.dirname(__file__), 'housing_starts_completions.json')
    
    def stream_records(self):
        try:
            with open(self.json_file, 'r') as f:
                # Expecting a top-level JSON array.
                for record in ijson.items(f, 'item'):
                    yield record
        except Exception as e:
            print(f"Error streaming housing data from {self.json_file}: {e}")

    def transform_record(self, record):
        try:
            year = int(record.get("Year", 0))
            month = int(record.get("Month", 0))
        except ValueError:
            year, month = 0, 0
        cma = record.get("CMA", "Unknown")
        singles_starts = self.safe_int(record.get("Singles_starts", 0))
        semis_starts = self.safe_int(record.get("Semis_starts", 0))
        row_starts = self.safe_int(record.get("Row_starts", 0))
        apt_other_starts = self.safe_int(record.get("Apt_Other_starts", 0))
        total_starts = self.safe_int(record.get("Total_starts", 0))
        singles_complete = self.safe_int(record.get("Singles_complete", 0))
        semis_complete = self.safe_int(record.get("Semis_complete", 0))
        row_complete = self.safe_int(record.get("Row_complete", 0))
        apt_other_complete = self.safe_int(record.get("Apt_other_complete", 0))
        total_complete = self.safe_int(record.get("Total_complete", 0))
        return (year, month, cma, singles_starts, semis_starts, row_starts, apt_other_starts, total_starts,
                singles_complete, semis_complete, row_complete, apt_other_complete, total_complete)

    def record_exists(self, conn, year, month, cma):
        query = "SELECT 1 FROM housing_starts_and_completions WHERE Year = %s AND Month = %s AND CMA = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (year, month, cma))
            return cursor.fetchone() is not None

    def insert_data(self):
        insert_query = """
            INSERT INTO housing_starts_and_completions 
            (Year, Month, CMA, Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts,
             Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        conn = None
        try:
            conn = pymysql.connect(**self.db_config)
            print("Starting housing data insertion")
            for record in self.stream_records():
                transformed = self.transform_record(record)
                year, month, cma = transformed[0], transformed[1], transformed[2]
                if not self.record_exists(conn, year, month, cma):
                    with conn.cursor() as cursor:
                        cursor.execute(insert_query, transformed)
                    conn.commit()
            print("Housing data inserted successfully.")
        except Exception as e:
            print("Housing data DB error:", e)
        finally:
            if conn:
                conn.close()

if __name__ == "__main__":
    print("HousingData.py is running")
    service = HousingDataService()
    service.insert_data()
