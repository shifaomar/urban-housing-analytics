import os
import requests
import pymysql
from datetime import datetime, timedelta

class HousingDataIngester:
    def __init__(self):
        self.api_key = os.getenv("API_KEY")
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        # Endpoint for the housing starts and completions dataset
        self.api_url = "https://cis-data-service.socs.uoguelph.ca/data/housing_starts_completions"
        self.date_stamp_file = "dateStamp.txt"

    def get_last_ingestion_date(self):
        """
        Reads the dateStamp.txt file to get the last ingestion date.
        Returns None if the file doesn't exist or is empty.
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

    def fetch_data(self):
        """
        Fetch data from the API. If a last ingestion date exists,
        subtracts one day from it (overlap window) and fetches data
        inserted after that date.
        """
        headers = {"Apikey": self.api_key}
        params = {}
        last_date = self.get_last_ingestion_date()
        if last_date:
            try:
                last_date_obj = datetime.strptime(last_date, '%Y-%m-%d')
                # Subtract 1 day for overlap
                overlap_date = (last_date_obj - timedelta(days=1)).strftime('%Y-%m-%d')
                params["after"] = overlap_date
            except Exception as e:
                print(f"Error parsing last ingestion date: {e}")
                params["after"] = last_date

        response = requests.get(self.api_url, headers=headers, params=params)
        if response.status_code == 200:
            return response.json()
        else:
            print(f"Error fetching data: {response.status_code}")
            return []

    def transform_data(self, data):
        """
        For each record from the API, create two records:
          - One for single-family housing (using 'Singles' fields)
          - One for multi-family housing (using 'Apt_Other' fields)

        Each transformed record includes:
          - id: a unique identifier combining Year, Month, housing type, and CMA.
          - text: a description of the record.
          - progress: computed as (completions / starts) * 100.
          - dueDate: a date string constructed from Year and Month.
        """
        transformed = []
        for record in data:
            year = record.get("Year")
            month = record.get("Month")
            cma = record.get("CMA", "Unknown")
            # Construct a date string using the first day of the month.
            date_str = f"{year}-{int(month):02d}-01"
            
            # --- Single-Family Housing Record ---
            single_id = f"{year}-{month}-single-{cma}"
            single_text = (
                f"Single Family in {cma} ({month}/{year}): "
                f"Starts {record.get('Singles_starts', 0)}, "
                f"Completions {record.get('Singles_complete', 0)}"
            )
            # Avoid division by zero: if starts is zero, treat as 1 to compute progress.
            single_starts = record.get('Singles_starts', 0) or 1
            single_progress = round((record.get('Singles_complete', 0) / single_starts) * 100, 2) if record.get('Singles_starts', 0) else 0
            
            transformed.append({
                "id": single_id,
                "text": single_text,
                "progress": single_progress,
                "dueDate": date_str
            })
            
            # --- Multi-Family Housing Record ---
            multi_id = f"{year}-{month}-multi-{cma}"
            multi_text = (
                f"Multi Family in {cma} ({month}/{year}): "
                f"Starts {record.get('Apt_Other_starts', 0)}, "
                f"Completions {record.get('Apt_other_complete', 0)}"
            )
            multi_starts = record.get('Apt_Other_starts', 0) or 1
            multi_progress = round((record.get('Apt_other_complete', 0) / multi_starts) * 100, 2) if record.get('Apt_Other_starts', 0) else 0
            
            transformed.append({
                "id": multi_id,
                "text": multi_text,
                "progress": multi_progress,
                "dueDate": date_str
            })
        
        return transformed

    def check_existing_data(self, conn, item_id):
        with conn.cursor() as cursor:
            cursor.execute("SELECT id FROM note WHERE id = %s", (item_id,))
            return cursor.fetchone() is not None

    def insert_data(self, transformed_data):
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for item in transformed_data:
                    if not self.check_existing_data(conn, item["id"]):
                        cursor.execute(
                            "INSERT INTO note (id, text, progress, dueDate) VALUES (%s, %s, %s, %s)",
                            (item["id"], item["text"], item["progress"], item["dueDate"])
                        )
            conn.commit()
        except Exception as e:
            print(f"Database error: {e}")
        finally:
            if conn:
                conn.close()

    def run(self):
        data = self.fetch_data()
        if data:
            transformed_data = self.transform_data(data)
            self.insert_data(transformed_data)
        # Update the date stamp whether or not new data was ingested.
        self.update_ingestion_date()
        print("Housing data ingestion done")

if __name__ == "__main__":
    ingester = HousingDataIngester()
    ingester.run()
