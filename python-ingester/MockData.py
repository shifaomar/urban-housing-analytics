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

    @staticmethod
    def safe_decimal(value):
        try:
            if value is None or value == "":
                return 0.0
            return float(value)
        except ValueError:
            return 0.0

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
        # Path to the local JSON files
        self.housing_json_file = os.path.join(os.path.dirname(__file__), 'housing_starts_completions.json')
        self.labour_market_file = os.path.join(os.path.dirname(__file__), 'labour_market.json')
        # File to store the last ingestion date
        self.date_stamp_file = "dateStamp.txt"
    
    def test_connection(self):
        try:
            conn = pymysql.connect(**self.db_config)
            print("Connection successful!")
            conn.close()
        except Exception as e:
            print("Test connection failed:", e)

    def load_json_data(self, file_path):
        """
        Load and return data from a JSON file.
        """
        try:
            with open(file_path, 'r') as file:
                data = json.load(file)
            print(f"Data loaded successfully from {file_path}.")
            return data
        except Exception as e:
            print(f"Error loading data from {file_path}: {e}")
            return []

    def load_housing_data(self):
        """
        Loads housing starts and completions data.
        """
        return self.load_json_data(self.housing_json_file)
    
    def load_labour_market_data(self):
        """
        Loads labour market data.
        """
        return self.load_json_data(self.labour_market_file)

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

    def transform_labour_market_data(self, data):
        """
        Transforms raw labour market data from JSON into a list of tuples matching the
        employment_data table.

        Expected JSON fields (keys from file):
          - REC_NUM, SURVYEAR, SURVMNTH, LFSSTAT, PROV, CMA, AGE_12, AGE_6,
            SEX, MARSTAT, EDUC, MJH, EVERWORK, FTPTLAST, COWMAIN, IMMIG,
            NAICS_21, NOC_10, HRLYEARN, UNION, PERMTEMP, FIRMSIZE, DURUNEMP,
            FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT
        """
        transformed = []
        for record in data:
            rec_num     = self.safe_int(record.get("REC_NUM"))
            survyear    = self.safe_int(record.get("SURVYEAR"))
            survmnth    = self.safe_int(record.get("SURVMNTH"))
            lfsstat     = self.safe_int(record.get("LFSSTAT"))
            prov        = self.safe_int(record.get("PROV"))
            cma         = self.safe_int(record.get("CMA"))
            age_12      = self.safe_int(record.get("AGE_12"))
            age_6       = self.safe_int(record.get("AGE_6"))
            sex         = self.safe_int(record.get("SEX"))
            marstat     = self.safe_int(record.get("MARSTAT"))
            educ        = self.safe_int(record.get("EDUC"))
            mjh         = self.safe_int(record.get("MJH"))
            everwork    = self.safe_int(record.get("EVERWORK"))
            ftptlast    = self.safe_int(record.get("FTPTLAST"))
            cowmain     = self.safe_int(record.get("COWMAIN"))
            immig       = self.safe_int(record.get("IMMIG"))
            naics_21    = self.safe_int(record.get("NAICS_21"))
            noc_10      = self.safe_int(record.get("NOC_10"))
            hrlyearn    = self.safe_decimal(record.get("HRLYEARN"))
            unionn      = self.safe_int(record.get("UNION"))  # mapped to UNIONN in DB
            permtemp    = self.safe_int(record.get("PERMTEMP"))
            firmsize    = self.safe_int(record.get("FIRMSIZE"))
            durunemp    = self.safe_int(record.get("DURUNEMP"))
            flowunem    = self.safe_int(record.get("FLOWUNEM"))
            schooln     = self.safe_int(record.get("SCHOOLN"))
            efamtype    = self.safe_int(record.get("EFAMTYPE"))
            finalwt     = self.safe_decimal(record.get("FINALWT"))

            transformed.append((
                rec_num,
                survyear,
                survmnth,
                lfsstat,
                prov,
                cma,
                age_12,
                age_6,
                sex,
                marstat,
                educ,
                mjh,
                everwork,
                ftptlast,
                cowmain,
                immig,
                naics_21,
                noc_10,
                hrlyearn,
                unionn,
                permtemp,
                firmsize,
                durunemp,
                flowunem,
                schooln,
                efamtype,
                finalwt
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

    def record_exists_employment(self, conn, rec_num):
        """
        Checks if a record with the given primary key (rec_num) exists in employment_data.
        """
        query = "SELECT 1 FROM employment_data WHERE rec_num = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (rec_num,))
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
            insert_counter = 0
            with conn.cursor() as cursor:
                for record in data:
                    year, month, cma = record[0], record[1], record[2]
                    if not self.record_exists(conn, "housing_starts_and_completions", year, month, cma):
                        cursor.execute(insert_query, record)
                        insert_counter += 1
                        if insert_counter % 25 == 0:
                            print(f"Inserted {insert_counter} housing records so far.")
                    else:
                        print("Housing record already exists, skipping insertion.")
            conn.commit()
            print("Housing data inserted successfully.")
        except Exception as e:
            print(f"Housing data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_labour_market_data(self, data):
        """
        Inserts transformed labour market data into the employment_data table.
        """
        insert_query = """
            INSERT INTO employment_data 
            (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            insert_counter = 0
            with conn.cursor() as cursor:
                for record in data:
                    rec_num = record[0]
                    if not self.record_exists_employment(conn, rec_num):
                        cursor.execute(insert_query, record)
                        insert_counter += 1
                        if insert_counter % 1000 == 0:
                            print(f"Inserted {insert_counter} labour market records so far.")
                    else:
                        print("Labour market record already exists, skipping insertion.")
            conn.commit()
            print("Labour market data inserted successfully.")
        except Exception as e:
            print(f"Labour market data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def run(self):
        """
        Main function to load, transform, and insert the mock housing and labour market data.
        Updates the ingestion timestamp after processing.
        """
        # Process housing data
        raw_housing_data = self.load_housing_data()
        if raw_housing_data:
            housing_data = self.transform_housing_data(raw_housing_data)
            self.insert_housing_data(housing_data)
        else:
            print("No housing data to process.")
        
        # Process labour market data
        raw_labour_data = self.load_labour_market_data()
        if raw_labour_data:
            labour_data = self.transform_labour_market_data(raw_labour_data)
            self.insert_labour_market_data(labour_data)
        else:
            print("No labour market data to process.")

        self.update_ingestion_date()
        print("All data ingestion done.")

if __name__ == "__main__":
    print("MockData.py is running")
    service = MockDataService()
    service.test_connection()
    service.run()
