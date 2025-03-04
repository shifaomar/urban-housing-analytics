import os
import json
import pymysql
from datetime import datetime

class MockDataService:
    @staticmethod
    def safe_int(value):
        try:
            if value is None or value == "":
                return 0
            return int(value)
        except ValueError:
            return 0

    def __init__(self):
        # Database configuration from environment variables
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        print("Database configuration:", self.db_config)
        # Path to the local JSON file containing housing data.
        self.mock_json_file = os.path.join(os.path.dirname(__file__), 'housing_starts_completions.json')
        # File to store the last ingestion date
        self.date_stamp_file = "dateStamp.txt"
    
    def test_connection(self):
        try:
            conn = pymysql.connect(**self.db_config)
            print("Connection successful!")
            conn.close()
        except Exception as e:
            print("Test connection failed:", e)


    def load_json_data(self):
        """
        Load and return data from the JSON file.
        """
        try:
            with open(self.mock_json_file, 'r') as file:
                data = json.load(file)
            print("Mock data loaded successfully.")
            return data
        except Exception as e:
            print(f"Error loading mock data: {e}")
            return []

    def transform_housing_data(self, data):
        """
        Transforms raw housing data from JSON into a list of tuples matching the
        housing_starts_and_completions table.
        
        Expected JSON fields:
          - Year, Month, CMA,
          - Singles_starts, Semis_starts, Row_starts, Apt_Other_starts, Total_starts,
          - Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete.
        """
        transformed = []
        for record in data:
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

            transformed.append((
                year,
                month,
                cma,
                singles_starts,
                semis_starts,
                row_starts,
                apt_other_starts,
                total_starts,
                singles_complete,
                semis_complete,
                row_complete,
                apt_other_complete,
                total_complete
            ))
        return transformed

    def get_last_ingestion_date(self):
        """
        Reads the dateStamp.txt file to get the last ingestion date (YYYY-MM-DD).
        """
        try:
            with open(self.date_stamp_file, "r") as f:
                date_str = f.read().strip()
                return date_str if date_str else None
        except FileNotFoundError:
            return None

    def update_ingestion_date(self):
        """
        Updates the dateStamp.txt file with the current UTC date.
        """
        current_date = datetime.utcnow().strftime('%Y-%m-%d')
        with open(self.date_stamp_file, "w") as f:
            f.write(current_date)

    def record_exists(self, conn, table, year, month, cma):
        """
        Checks if a record with the given composite primary key (Year, Month, CMA)
        exists in the specified table.
        """
        query = f"SELECT 1 FROM {table} WHERE Year = %s AND Month = %s AND CMA = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (year, month, cma))
            return cursor.fetchone() is not None

    def insert_housing_data(self, data):
        """
        Inserts transformed housing starts & completions data into the table.
        """
        insert_query = """
            INSERT INTO housing_starts_and_completions 
            (Year, Month, CMA, Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts,
             Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    year, month, cma = record[0], record[1], record[2]
                    print(f"Processing record: Year={year}, Month={month}, CMA={cma}")
                    if not self.record_exists(conn, "housing_starts_and_completions", year, month, cma):
                        print("Inserting record:", record)
                        cursor.execute(insert_query, record)
                    else:
                        print("Record already exists, skipping insertion.")
            conn.commit()
            print(f"Housing data inserted successfully.")
        except Exception as e:
            print(f"Housing data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def run(self):
        """
        Main function to load, transform, and insert the mock housing data.
        Updates the ingestion timestamp after processing.
        """
        raw_data = self.load_json_data()
        if raw_data:
            housing_data = self.transform_housing_data(raw_data)
            self.insert_housing_data(housing_data)
        else:
            print("No housing data to process.")
        self.update_ingestion_date()
        print("All housing data ingestion done.")

if __name__ == "__main__":
    print("MockData.py is running")
    service = MockDataService()
    service.test_connection()
    service.run()
