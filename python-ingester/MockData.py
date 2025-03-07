import os
import json
import pymysql
from datetime import datetime
import ijson  # incremental JSON parser

BATCH_SIZE = 1000

class MockDataService:
    @staticmethod
    def safe_int(value):
        try:
            if value is None or value == "":
                return 0
            return int(value)
        except ValueError:
            return 0

    @staticmethod
    def safe_decimal(value):
        try:
            if value is None or value == "":
                return 0.0
            return float(value)
        except ValueError:
            return 0.0

    def __init__(self):
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        print("Database configuration:", self.db_config)
        self.housing_json_file = os.path.join(os.path.dirname(__file__), 'housing_starts_completions.json')
        self.labour_market_file = os.path.join(os.path.dirname(__file__), 'labour_market.json')
        self.date_stamp_file = "dateStamp.txt"
    
    def test_connection(self):
        try:
            conn = pymysql.connect(**self.db_config)
            print("Connection successful!")
            conn.close()
        except Exception as e:
            print("Test connection failed:", e)

    def stream_json_records(self, file_path):
        try:
            with open(file_path, 'r') as f:
                for record in ijson.items(f, 'item'):
                    yield record
        except Exception as e:
            print(f"Error streaming data from {file_path}: {e}")

    def transform_housing_record(self, record):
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

        return (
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
        )

    def transform_labour_market_record(self, record):
        return (
            self.safe_int(record.get("REC_NUM")),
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
            self.safe_decimal(record.get("HRLYEARN")),
            self.safe_int(record.get("UNION")),
            self.safe_int(record.get("PERMTEMP")),
            self.safe_int(record.get("FIRMSIZE")),
            self.safe_int(record.get("DURUNEMP")),
            self.safe_int(record.get("FLOWUNEM")),
            self.safe_int(record.get("SCHOOLN")),
            self.safe_int(record.get("EFAMTYPE")),
            self.safe_decimal(record.get("FINALWT"))
        )

    def get_last_ingestion_date(self):
        try:
            with open(self.date_stamp_file, "r") as f:
                date_str = f.read().strip()
                return date_str if date_str else None
        except FileNotFoundError:
            return None

    def update_ingestion_date(self):
        current_date = datetime.utcnow().strftime('%Y-%m-%d')
        with open(self.date_stamp_file, "w") as f:
            f.write(current_date)

    def record_exists(self, conn, table, year, month, cma):
        query = f"SELECT 1 FROM {table} WHERE Year = %s AND Month = %s AND CMA = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (year, month, cma))
            return cursor.fetchone() is not None

    def record_exists_employment(self, conn, rec_num):
        query = "SELECT 1 FROM employment_data WHERE rec_num = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (rec_num,))
            return cursor.fetchone() is not None

    def insert_housing_data(self):
        insert_query = """
            INSERT INTO housing_starts_and_completions 
            (Year, Month, CMA, Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts,
             Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            print("Starting housing data insertion")
            batch = []
            batch_count = 0
            seen_keys = set()  # to track duplicates in the current ingestion run
            for record in self.stream_json_records(self.housing_json_file):
                transformed = self.transform_housing_record(record)
                key = (transformed[0], transformed[1], transformed[2])
                # Skip if duplicate in current run or already in DB
                if key in seen_keys or self.record_exists(conn, "housing_starts_and_completions", transformed[0], transformed[1], transformed[2]):
                    continue
                seen_keys.add(key)
                batch.append(transformed)
                if len(batch) >= BATCH_SIZE:
                    with conn.cursor() as cursor:
                        cursor.executemany(insert_query, batch)
                    conn.commit()
                    batch_count += 1
                    print(f"Inserted batch {batch_count} of housing data (batch size {BATCH_SIZE}).")
                    batch = []
            if batch:
                with conn.cursor() as cursor:
                    cursor.executemany(insert_query, batch)
                conn.commit()
                batch_count += 1
                print(f"Inserted final batch {batch_count} of housing data (batch size {len(batch)}).")
            print("Housing data inserted successfully.")
        except Exception as e:
            print(f"Housing data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_labour_market_data(self):
        insert_query = """
            INSERT INTO employment_data 
            (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            print("Starting labour market data insertion")
            batch = []
            batch_count = 0
            seen_rec_nums = set()  # track seen primary keys in this ingestion run
            for record in self.stream_json_records(self.labour_market_file):
                transformed = self.transform_labour_market_record(record)
                rec_num = transformed[0]
                # Skip if duplicate in current run or already in DB
                if rec_num in seen_rec_nums or self.record_exists_employment(conn, rec_num):
                    continue
                seen_rec_nums.add(rec_num)
                batch.append(transformed)
                if len(batch) >= BATCH_SIZE:
                    with conn.cursor() as cursor:
                        cursor.executemany(insert_query, batch)
                    conn.commit()
                    batch_count += 1
                    print(f"Inserted batch {batch_count} of labour market data (batch size {BATCH_SIZE}).")
                    batch = []
            if batch:
                with conn.cursor() as cursor:
                    cursor.executemany(insert_query, batch)
                conn.commit()
                batch_count += 1
                print(f"Inserted final batch {batch_count} of labour market data (batch size {len(batch)}).")
            print("Labour market data inserted successfully.")
        except Exception as e:
            print(f"Labour market data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def run(self):
        if os.path.exists(self.housing_json_file):
            self.insert_housing_data()
        else:
            print("No housing data file found.")
        
        if os.path.exists(self.labour_market_file):
            self.insert_labour_market_data()
        else:
            print("No labour market data file found.")

        self.update_ingestion_date()
        print("All data ingestion done.")

if __name__ == "__main__":
    print("MockData.py is running")
    service = MockDataService()
    service.test_connection()
    service.run()
