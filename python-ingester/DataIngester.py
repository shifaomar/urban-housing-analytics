#!/usr/bin/env python3
import os
import requests
import pymysql
import json
import time
from datetime import datetime, timedelta

class DataIngester:
    def __init__(self):
        # Set the API key from environment variable, with a default if not provided.
        self.api_key = os.getenv("API_KEY", "4OjNE7mEaCtk3pWwYA_1UtWXzWzfWc2U0BBCsFvwQAWfyL2Tqt5lFg")
        # Database configuration read from environment variables.
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        # API endpoints
        self.api_url_employment = "https://cis-data-service.socs.uoguelph.ca/data/labour_market"
        self.api_url_housing = "https://cis-data-service.socs.uoguelph.ca/data/housing_starts_completions"
        # Files to store last ingestion date (optional)
        self.date_stamp_employment = "dateStamp_employment.txt"
        self.date_stamp_housing = "dateStamp_housing.txt"

    def safe_int(self, value):
        try:
            if value is None or value == "":
                return 0
            if isinstance(value, str):
                value = value.replace(",", "")
            return int(value)
        except ValueError:
            return 0

    # -------------------- Common Methods --------------------

    def get_last_ingestion_date(self, file_path):
        """Reads the given dateStamp file to get the last ingestion date (YYYY-MM-DD)."""
        try:
            with open(file_path, "r") as f:
                date_str = f.read().strip()
                return date_str if date_str else None
        except FileNotFoundError:
            return None

    def update_ingestion_date(self, file_path):
        """Updates the given dateStamp file with the current UTC date."""
        current_date = datetime.utcnow().strftime('%Y-%m-%d')
        with open(file_path, "w") as f:
            f.write(current_date)

    # -------------------- Employment Data Methods --------------------

    def fetch_employment_data_offset(self, offset):
        """Fetch a batch of employment data using the given offset."""
        headers = {"Apikey": self.api_key}
        response = requests.get(f"{self.api_url_employment}?offset={offset}", headers=headers)
        if response.status_code == 200:
            return response.json()
        else:
            print(f"Error fetching employment data at offset {offset}: {response.status_code}")
            return []

    def transform_employment_data(self, data):
        """
        Transforms raw employment data into tuples for insertion.
        Expected fields (in order) using uppercase keys:
          REC_NUM, SURVYEAR, SURVMNTH, LFSSTAT, PROV, CMA, AGE_12, AGE_6, SEX, MARSTAT,
          EDUC, MJH, EVERWORK, FTPTLAST, COWMAIN, IMMIG, NAICS_21, NOC_10, HRLYEARN,
          UNION, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT.
        """
        transformed = []
        for idx, record in enumerate(data):
            if isinstance(record, str):
                try:
                    record = json.loads(record)
                except Exception as e:
                    print(f"Error parsing record as JSON: {e}")
                    continue

            rec_num = record.get("REC_NUM")
            if not rec_num or rec_num == "":
                rec_num = idx + 1

            transformed.append((
                self.safe_int(rec_num),
                self.safe_int(record.get("SURVYEAR")),
                self.safe_int(record.get("SURVMNTH")),
                self.safe_int(record.get("LFSSTAT")),
                self.safe_int(record.get("PROV")),
                self.safe_int(record.get("CMA")),
                self.safe_int(record.get("AGE_12")),
                self.safe_int(record.get("AGE_6")),
                self.safe_int(record.get("SEX")),
                self.safe_int(record.get("MARSTAT")),
                self.safe_int(record.get("EDUC")),
                self.safe_int(record.get("MJH")),
                self.safe_int(record.get("EVERWORK")),
                self.safe_int(record.get("FTPTLAST")),
                self.safe_int(record.get("COWMAIN")),
                self.safe_int(record.get("IMMIG")),
                self.safe_int(record.get("NAICS_21")),
                self.safe_int(record.get("NOC_10")),
                record.get("HRLYEARN") if record.get("HRLYEARN") not in (None, "") else 0,
                self.safe_int(record.get("UNION")),  # API returns "UNION", mapping to DB column UNIONN
                self.safe_int(record.get("PERMTEMP")),
                self.safe_int(record.get("FIRMSIZE")),
                self.safe_int(record.get("DURUNEMP")),
                self.safe_int(record.get("FLOWUNEM")),
                self.safe_int(record.get("SCHOOLN")),
                self.safe_int(record.get("EFAMTYPE")),
                record.get("FINALWT") if record.get("FINALWT") not in (None, "") else 0
            ))
        return transformed

    def insert_employment_data(self, data):
        """Inserts transformed employment data into the employment_data table."""
        insert_query = """
            INSERT INTO employment_data 
            (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, 
             ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, 
             FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        conn = None
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    rec_num = record[0]
                    if not self.record_exists_single(conn, "employment_data", "rec_num", rec_num):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Employment data DB error: {e}")
            raise
        finally:
            if conn:
                conn.close()

    def record_exists_single(self, conn, table, key_name, key_value):
        """Checks if a record with a single-column primary key exists in the specified table."""
        query = f"SELECT 1 FROM {table} WHERE {key_name} = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (key_value,))
            return cursor.fetchone() is not None

    def run_employment(self):
        print("Starting employment data ingestion with offset pagination")
        offset = 0
        batch_size = 5000
        total_records = 0
        start_time = time.time()
        while True:
            batch = self.fetch_employment_data_offset(offset)
            if not batch or len(batch) == 0:
                break
            transformed_batch = self.transform_employment_data(batch)
            self.insert_employment_data(transformed_batch)
            count = len(batch)
            total_records += count
            print(f"Processed {count} employment records at offset {offset}. Elapsed time: {time.time()-start_time:.2f} seconds")
            offset += batch_size
        self.update_ingestion_date(self.date_stamp_employment)
        print(f"Employment data ingestion complete. Total records processed: {total_records}")

    # -------------------- Housing Data Methods --------------------

    def fetch_housing_data_offset(self, offset):
        """Fetch a batch of housing_starts_completions data using the given offset."""
        headers = {"Apikey": self.api_key}
        response = requests.get(f"{self.api_url_housing}?offset={offset}", headers=headers)
        if response.status_code == 200:
            return response.json()
        else:
            print(f"Error fetching housing data at offset {offset}: {response.status_code}")
            return []

    def transform_housing_data(self, data):
        """
        Transforms raw housing_starts_completions data into tuples for insertion.
        Expected fields (in order):
          Year, Month, CMA, Singles_starts, Semis_starts, Row_starts,
          Apt_other_starts, Total_starts, Singles_complete, Semis_complete,
          Row_complete, Apt_other_complete, Total_complete.
        Note: Values may be strings and might include commas.
        """
        transformed = []
        for record in data:
            if isinstance(record, str):
                try:
                    record = json.loads(record)
                except Exception as e:
                    print(f"Error parsing housing record as JSON: {e}")
                    continue

            apt_other_starts = record.get("Apt_other_starts") or record.get("Apt_Other_starts")
            apt_other_complete = record.get("Apt_other_complete") or record.get("Apt_Other_complete")
            transformed.append((
                self.safe_int(record.get("Year")),
                self.safe_int(record.get("Month")),
                record.get("CMA", "Unknown"),
                self.safe_int(record.get("Singles_starts")),
                self.safe_int(record.get("Semis_starts")),
                self.safe_int(record.get("Row_starts")),
                self.safe_int(apt_other_starts),
                self.safe_int(record.get("Total_starts")),
                self.safe_int(record.get("Singles_complete")),
                self.safe_int(record.get("Semis_complete")),
                self.safe_int(record.get("Row_complete")),
                self.safe_int(apt_other_complete),
                self.safe_int(record.get("Total_complete"))
            ))
        return transformed

    def insert_housing_data(self, data):
        """Inserts transformed housing data into the housing_starts_and_completions table."""
        insert_query = """
            INSERT INTO housing_starts_and_completions 
            (Year, Month, CMA, Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts,
             Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        conn = None
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    year, month, cma = record[0], record[1], record[2]
                    if not self.record_exists(conn, "housing_starts_and_completions", year, month, cma):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Housing data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def record_exists(self, conn, table, year, month, cma):
        """
        Checks if a record with the composite primary key (Year, Month, CMA)
        exists in the specified table.
        """
        query = f"SELECT 1 FROM {table} WHERE Year = %s AND Month = %s AND CMA = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (year, month, cma))
            return cursor.fetchone() is not None

    def run_housing(self):
        print("Starting housing data ingestion with offset pagination")
        offset = 0
        batch_size = 5000
        total_records = 0
        start_time = time.time()
        while True:
            batch = self.fetch_housing_data_offset(offset)
            if not batch or len(batch) == 0:
                break
            transformed_batch = self.transform_housing_data(batch)
            self.insert_housing_data(transformed_batch)
            count = len(batch)
            total_records += count
            print(f"Processed {count} housing records at offset {offset}. Elapsed time: {time.time()-start_time:.2f} seconds")
            offset += batch_size
        self.update_ingestion_date(self.date_stamp_housing)
        print(f"Housing data ingestion complete. Total records processed: {total_records}")

    # -------------------- Main Run --------------------

    def run(self):
        # Run both employment and housing ingestion processes.
        self.run_employment()
        self.run_housing()

if __name__ == "__main__":
    ingester = DataIngester()
    ingester.run()
