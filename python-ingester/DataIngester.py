import os
import requests
import pymysql
from datetime import datetime, timedelta

class HousingDataIngester:

    @staticmethod
    def safe_int(value):
        try:
            if value is None or value == "":
                return 0
            return int(value)
        except ValueError:
            return 0
        

    def __init__(self):
        self.api_key = os.getenv("API_KEY", "qPLs3AEYG23ZEQFGHiI2hwtFAHTF226dF8RZb25mkS2HPjKirSgpYg")
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
            "port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        # API endpoints for housing and apartment data (already in use)
        self.api_url_housing = "https://cis-data-service.socs.uoguelph.ca/data/housing_starts_completions"
        self.api_url_apartment_starts = "https://cis-data-service.socs.uoguelph.ca/data/apartment_starts"
        self.api_url_apartment_completions = "https://cis-data-service.socs.uoguelph.ca/data/apartment_completions"
        # New API endpoints for additional datasets
        self.api_url_employment = "https://cis-data-service.socs.uoguelph.ca/data/employment_data"
        self.api_url_housing_projects = "https://cis-data-service.socs.uoguelph.ca/data/HousingProjects"
        self.api_url_demographics = "https://cis-data-service.socs.uoguelph.ca/data/Demographics"
        self.api_url_housing_demand = "https://cis-data-service.socs.uoguelph.ca/data/HousingDemand"
        self.date_stamp_file = "dateStamp.txt"

    def get_last_ingestion_date(self):
        """Reads the dateStamp.txt file to get the last ingestion date (YYYY-MM-DD)."""
        try:
            with open(self.date_stamp_file, "r") as f:
                date_str = f.read().strip()
                return date_str if date_str else None
        except FileNotFoundError:
            return None

    def update_ingestion_date(self):
        """Updates the dateStamp.txt file with the current UTC date."""
        current_date = datetime.utcnow().strftime('%Y-%m-%d')
        with open(self.date_stamp_file, "w") as f:
            f.write(current_date)

    def fetch_data(self, url):
        """
        Fetch data from the given API endpoint.
        If a last ingestion date exists, subtract one day (overlap window)
        and fetch only data after that date.
        """
        headers = {"Apikey": self.api_key}
        params = {}
        last_date = self.get_last_ingestion_date()
        if last_date:
            try:
                last_date_obj = datetime.strptime(last_date, '%Y-%m-%d')
                # Overlap window: fetch data starting from one day before
                overlap_date = (last_date_obj - timedelta(days=1)).strftime('%Y-%m-%d')
                params["after"] = overlap_date
            except Exception as e:
                print(f"Error parsing last ingestion date: {e}")
                params["after"] = last_date

        response = requests.get(url, headers=headers, params=params)
        if response.status_code == 200:
            return response.json()
        else:
            print(f"Error fetching data from {url}: {response.status_code}")
            return []

    # ------------------ Existing Transformation Functions ------------------


    def generic_transform(self, data, fields, defaults=None):
        """
        Generic method to transform data based on specified fields and defaults.
        """
        transformed = []
        defaults = defaults or {}
        for record in data:
            transformed.append(tuple(
                record.get(field, defaults.get(field, 0)) for field in fields
            ))
        return transformed

    def transform_housing_data(self, data):
        fields = [
            "Year", "Month", "CMA", "Singles_starts", "Semis_starts", "Row_starts",
            "Apt_other_starts", "Total_starts", "Singles_complete", "Semis_complete",
            "Row_complete", "Apt_other_complete", "Total_complete"
        ]
        return self.generic_transform(data, fields, {"CMA": "Unknown"})

    # def transform_housing_data(self, data):
    #     """
    #     Transforms the raw housing starts & completions API data into tuples
    #     for insertion into the housing_starts_and_completions table.
    #     Expected fields:
    #       - Year, Month, CMA,
    #       - Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts,
    #       - Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete.
    #     """
    #     transformed = []
    #     for record in data:
    #         transformed.append((
    #             record.get("Year"),
    #             record.get("Month"),
    #             record.get("CMA", "Unknown"),
    #             self.safe_int(record.get("Singles_starts", 0)),
    #             self.safe_int(record.get("Semis_starts", 0)),
    #             self.safe_int(record.get("Row_starts", 0)),
    #             self.safe_int(record.get("Apt_other_starts", 0)),
    #             self.safe_int(record.get("Total_starts", 0)),
    #             self.safe_int(record.get("Singles_complete", 0)),
    #             self.safe_int(record.get("Semis_complete", 0)),
    #             self.safe_int(record.get("Row_complete", 0)),
    #             self.safe_int(record.get("Apt_other_complete", 0)),
    #             self.safe_int(record.get("Total_complete", 0))

    #         ))
    #     return transformed

    def transform_apartment_starts_data(self, data):
        fields = [
            "Year", "Month", "CMA", "Structure_1_5", "Units_1_5",
            "Structure_6_19", "Units_6_19", "Structure_20_49", "Units_20_49",
            "Structure_50_99", "Units_50_99", "Structure_100_199", "Units_100_199",
            "Structure_200_plus", "Units_200_plus", "Total_Structure", "Total_Units"
        ]
        return self.generic_transform(data, fields, {"CMA": "Unknown"})

    # def transform_apartment_starts_data(self, data):
    #     """
    #     Transforms the raw apartment starts API data into tuples for insertion.
    #     Expected fields:
    #       - Year, Month, CMA,
    #       - Structure_1_5, Units_1_5, Structure_6_19, Units_6_19,
    #       - Structure_20_49, Units_20_49, Structure_50_99, Units_50_99,
    #       - Structure_100_199, Units_100_199, Structure_200_plus, Units_200_plus,
    #       - Total_Structure, Total_Units.
    #     """
    #     transformed = []
    #     for record in data:
    #         transformed.append((
    #             record.get("Year"),
    #             record.get("Month"),
    #             record.get("CMA", "Unknown"),
    #             record.get("Structure_1_5", 0),
    #             record.get("Units_1_5", 0),
    #             record.get("Structure_6_19", 0),
    #             record.get("Units_6_19", 0),
    #             record.get("Structure_20_49", 0),
    #             record.get("Units_20_49", 0),
    #             record.get("Structure_50_99", 0),
    #             record.get("Units_50_99", 0),
    #             record.get("Structure_100_199", 0),
    #             record.get("Units_100_199", 0),
    #             record.get("Structure_200_plus", 0),
    #             record.get("Units_200_plus", 0),
    #             record.get("Total_Structure", 0),
    #             record.get("Total_Units", 0)
    #         ))
    #     return transformed

    def transform_apartment_completions_data(self, data):
        fields = [
            "Year", "Month", "CMA", "Structure_1_5", "Units_1_5",
            "Structure_6_19", "Units_6_19", "Structure_20_49", "Units_20_49",
            "Structure_50_99", "Units_50_99", "Structure_100_199", "Units_100_199",
            "Structure_200_plus", "Units_200_plus", "Total_Structure", "Total_Units"
        ]
        return self.generic_transform(data, fields, {"CMA": "Unknown"})

    # def transform_apartment_completions_data(self, data):
    #     """
    #     Transforms the raw apartment completions API data into tuples for insertion.
    #     Expected fields are similar to the apartment_starts data.
    #     """
    #     transformed = []
    #     for record in data:
    #         transformed.append((
    #             record.get("Year"),
    #             record.get("Month"),
    #             record.get("CMA", "Unknown"),
    #             record.get("Structure_1_5", 0),
    #             record.get("Units_1_5", 0),
    #             record.get("Structure_6_19", 0),
    #             record.get("Units_6_19", 0),
    #             record.get("Structure_20_49", 0),
    #             record.get("Units_20_49", 0),
    #             record.get("Structure_50_99", 0),
    #             record.get("Units_50_99", 0),
    #             record.get("Structure_100_199", 0),
    #             record.get("Units_100_199", 0),
    #             record.get("Structure_200_plus", 0),
    #             record.get("Units_200_plus", 0),
    #             record.get("Total_Structure", 0),
    #             record.get("Total_Units", 0)
    #         ))
    #     return transformed

    # ------------------ New Transformation Functions ------------------

    def transform_employment_data(self, data):
        """
        Transforms the raw employment (labour market) data into tuples for insertion
        into the employment_data table.
        Expected fields (in order):
          rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex,
          marstat, educ, mjh, everwork, ftptlast, cowmain, immig, NAICS_21,
          NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM,
          SCHOOLN, EFAMTYPE, FINALWT.
        """
        transformed = []
        for record in data:
            transformed.append((
                record.get("rec_num"),
                record.get("survyear"),
                record.get("survmnth"),  # Note: ensure the key matches your API output
                record.get("lfsstat"),
                record.get("prov"),
                record.get("cma"),
                record.get("age_12"),
                record.get("age_6"),
                record.get("sex"),
                record.get("marstat"),
                record.get("educ"),
                record.get("mjh"),
                record.get("everwork"),
                record.get("ftptlast"),
                record.get("cowmain"),
                record.get("immig"),
                record.get("NAICS_21"),
                record.get("NOC_10"),
                record.get("HRLYEARN"),
                record.get("UNION"),  # API key might be "UNION"; map to UNIONN column
                record.get("PERMTEMP"),
                record.get("FIRMSIZE"),
                record.get("DURUNEMP"),
                record.get("FLOWUNEM"),
                record.get("SCHOOLN"),
                record.get("EFAMTYPE"),
                record.get("FINALWT")
            ))
        return transformed

    def transform_housing_projects_data(self, data):
        """
        Transforms the raw housing projects data into tuples for insertion
        into the HousingProjects table.
        Expected fields:
          project_id, city, project_type, start_date, completion_date, units_completed.
        """
        transformed = []
        for record in data:
            transformed.append((
                record.get("project_id"),
                record.get("city"),
                record.get("project_type"),
                record.get("start_date"),
                record.get("completion_date"),
                record.get("units_completed")
            ))
        return transformed

    def transform_demographics_data(self, data):
        """
        Transforms the raw demographics data into tuples for insertion
        into the Demographics table.
        Expected fields:
          city, population, family_size_average, single_income_percentage, unemployment_rate.
        """
        transformed = []
        for record in data:
            transformed.append((
                record.get("city"),
                record.get("population"),
                record.get("family_size_average"),
                record.get("single_income_percentage"),
                record.get("unemployment_rate")
            ))
        return transformed

    def transform_housing_demand_data(self, data):
        """
        Transforms the raw housing demand data into tuples for insertion
        into the HousingDemand table.
        Expected fields:
          city, housing_demand_score, demand_type.
        """
        transformed = []
        for record in data:
            transformed.append((
                record.get("city"),
                record.get("housing_demand_score"),
                record.get("demand_type")
            ))
        return transformed

    # ------------------ Helper Functions for Record Existence ------------------

    def record_exists(self, conn, table, year, month, cma):
        """
        Checks if a record with the given composite primary key (Year, Month, CMA)
        exists in the specified table.
        """
        query = f"SELECT 1 FROM {table} WHERE Year = %s AND Month = %s AND CMA = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (year, month, cma))
            return cursor.fetchone() is not None

    def record_exists_single(self, conn, table, key_name, key_value):
        """
        Checks if a record with a single-column primary key exists in the specified table.
        """
        query = f"SELECT 1 FROM {table} WHERE {key_name} = %s"
        with conn.cursor() as cursor:
            cursor.execute(query, (key_value,))
            return cursor.fetchone() is not None

    # ------------------ Existing Insertion Functions ------------------

    def insert_housing_data(self, data):
        """Inserts transformed housing starts & completions data into the table."""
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
                    if not self.record_exists(conn, "housing_starts_and_completions", year, month, cma):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Housing data DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_apartment_starts(self, data):
        """Inserts transformed apartment starts data into the table."""
        insert_query = """
            INSERT INTO apartment_starts 
            (Year, Month, CMA, Structure_1_5, Units_1_5, Structure_6_19, Units_6_19, Structure_20_49, Units_20_49, 
             Structure_50_99, Units_50_99, Structure_100_199, Units_100_199, Structure_200_plus, Units_200_plus, 
             Total_Structure, Total_Units)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    year, month, cma = record[0], record[1], record[2]
                    if not self.record_exists(conn, "apartment_starts", year, month, cma):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Apartment starts DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_apartment_completions(self, data):
        """Inserts transformed apartment completions data into the table."""
        insert_query = """
            INSERT INTO apartment_completions 
            (Year, Month, CMA, Structure_1_5, Units_1_5, Structure_6_19, Units_6_19, Structure_20_49, Units_20_49, 
             Structure_50_99, Units_50_99, Structure_100_199, Units_100_199, Structure_200_plus, Units_200_plus, 
             Total_Structure, Total_Units)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    year, month, cma = record[0], record[1], record[2]
                    if not self.record_exists(conn, "apartment_completions", year, month, cma):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Apartment completions DB error: {e}")
        finally:
            if conn:
                conn.close()

    # ------------------ New Insertion Functions ------------------

    def insert_employment_data(self, data):
        """Inserts transformed employment data into the employment_data table."""
        insert_query = """
            INSERT INTO employment_data 
            (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, 
             ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, 
             FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
        """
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
        finally:
            if conn:
                conn.close()

    def insert_housing_projects(self, data):
        """Inserts transformed housing projects data into the HousingProjects table."""
        insert_query = """
            INSERT INTO HousingProjects 
            (project_id, city, project_type, start_date, completion_date, units_completed)
            VALUES (%s, %s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    project_id = record[0]
                    if not self.record_exists_single(conn, "HousingProjects", "project_id", project_id):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Housing projects DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_demographics(self, data):
        """Inserts transformed demographics data into the Demographics table."""
        insert_query = """
            INSERT INTO Demographics 
            (city, population, family_size_average, single_income_percentage, unemployment_rate)
            VALUES (%s, %s, %s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    city = record[0]
                    if not self.record_exists_single(conn, "Demographics", "city", city):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Demographics DB error: {e}")
        finally:
            if conn:
                conn.close()

    def insert_housing_demand(self, data):
        """Inserts transformed housing demand data into the HousingDemand table."""
        insert_query = """
            INSERT INTO HousingDemand 
            (city, housing_demand_score, demand_type)
            VALUES (%s, %s, %s)
        """
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for record in data:
                    city = record[0]
                    if not self.record_exists_single(conn, "HousingDemand", "city", city):
                        cursor.execute(insert_query, record)
            conn.commit()
        except Exception as e:
            print(f"Housing demand DB error: {e}")
        finally:
            if conn:
                conn.close()

    # ------------------ Run Method ------------------

    def run(self):
        # Fetch, transform, and insert housing starts & completions data
        housing_raw = self.fetch_data(self.api_url_housing)
        if housing_raw:
            housing_data = self.transform_housing_data(housing_raw)
            self.insert_housing_data(housing_data)
        else:
            print("No new housing starts & completions data.")

        # Fetch, transform, and insert apartment starts data
        apt_starts_raw = self.fetch_data(self.api_url_apartment_starts)
        if apt_starts_raw:
            apt_starts_data = self.transform_apartment_starts_data(apt_starts_raw)
            self.insert_apartment_starts(apt_starts_data)
        else:
            print("No new apartment starts data.")

        # Fetch, transform, and insert apartment completions data
        apt_compl_raw = self.fetch_data(self.api_url_apartment_completions)
        if apt_compl_raw:
            apt_compl_data = self.transform_apartment_completions_data(apt_compl_raw)
            self.insert_apartment_completions(apt_compl_data)
        else:
            print("No new apartment completions data.")

        # Fetch, transform, and insert employment (labour market) data
        employment_raw = self.fetch_data(self.api_url_employment)
        if employment_raw:
            employment_data = self.transform_employment_data(employment_raw)
            self.insert_employment_data(employment_data)
        else:
            print("No new employment data.")

        # Fetch, transform, and insert housing projects data
        projects_raw = self.fetch_data(self.api_url_housing_projects)
        if projects_raw:
            projects_data = self.transform_housing_projects_data(projects_raw)
            self.insert_housing_projects(projects_data)
        else:
            print("No new housing projects data.")

        # Fetch, transform, and insert demographics data
        demographics_raw = self.fetch_data(self.api_url_demographics)
        if demographics_raw:
            demographics_data = self.transform_demographics_data(demographics_raw)
            self.insert_demographics(demographics_data)
        else:
            print("No new demographics data.")

        # Fetch, transform, and insert housing demand data
        demand_raw = self.fetch_data(self.api_url_housing_demand)
        if demand_raw:
            demand_data = self.transform_housing_demand_data(demand_raw)
            self.insert_housing_demand(demand_data)
        else:
            print("No new housing demand data.")

        # Update the ingestion timestamp after all processing is complete.
        self.update_ingestion_date()
        print("All housing data ingestion done.")

    

if __name__ == "__main__":
    ingester = HousingDataIngester()
    ingester.run()
