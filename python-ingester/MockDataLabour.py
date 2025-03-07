import os
import pymysql
import ijson
from datetime import datetime

class LabourMarketDataService:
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
        print("Labour Market DB configuration:", self.db_config)
        self.json_file = os.path.join(os.path.dirname(__file__), 'labour_market.json')
    
    def stream_records(self):
        try:
            with open(self.json_file, 'r') as f:
                # Expecting a top-level JSON array.
                for record in ijson.items(f, 'item'):
                    yield record
        except Exception as e:
            print(f"Error streaming labour market data from {self.json_file}: {e}")

    def transform_record(self, record):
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

    def record_exists(self, conn, rec_num):
        query = "SELECT 1 FROM employment_data WHERE rec_num = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (rec_num,))
            return cursor.fetchone() is not None

    def insert_data(self):
        insert_query = """
            INSERT INTO employment_data 
            (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        conn = None
        try:
            conn = pymysql.connect(**self.db_config)
            print("Starting labour market data insertion")
            for record in self.stream_records():
                transformed = self.transform_record(record)
                rec_num = transformed[0]
                if not self.record_exists(conn, rec_num):
                    with conn.cursor() as cursor:
                        cursor.execute(insert_query, transformed)
                    conn.commit()
            print("Labour market data inserted successfully.")
        except Exception as e:
            print("Labour market data DB error:", e)
        finally:
            if conn:
                conn.close()

if __name__ == "__main__":
    print("LabourMarketData.py is running")
    service = LabourMarketDataService()
    service.insert_data()
