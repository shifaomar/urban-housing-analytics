import os
import requests
import pymysql
import json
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
        print(f"Loaded API_KEY: {self.api_key}")

        self.api_urls = {
            "note": "https://cis-data-service.socs.uoguelph.ca/data/tasks",
            "employment_data": "https://cis-data-service.socs.uoguelph.ca/data/labour_market",
            "apartment_completions": "https://cis-data-service.socs.uoguelph.ca/data/apartment_completions",
            "apartment_starts": "https://cis-data-service.socs.uoguelph.ca/data/apartment_starts",
            "housing_starts_completions": "https://cis-data-service.socs.uoguelph.ca/data/housing_starts_completions"
            
        }

        self.date_stamp_file = "dateStamp.txt"

    # def fetch_data(self, url):
    #     headers = {"Apikey": self.api_key}
    #     response = requests.get(url, headers=headers)
        
    #     if response.status_code == 200:
    #         return response.json()
            
    #     else:
    #         print(f"Error fetching data: {response.status_code}")
    #         return []


    def get_last_ingestion_date(self):
        """ Reads last ingestion date from `dateStamp.txt` """
        try:
            with open(self.date_stamp_file, "r") as f:
                date_str = f.read().strip()
                return date_str if date_str else None
        except FileNotFoundError:
            return None

    def update_ingestion_date(self):
        """ Updates `dateStamp.txt` with the current date """
        current_date = datetime.utcnow().strftime('%Y-%m-%d')
        with open(self.date_stamp_file, "w") as f:
            f.write(current_date)

    # def fetch_data(self, url):
    #     headers = {"Apikey": self.api_key}
    #     try:
    #         response = requests.get(url, headers=headers, timeout=180)
    #         response.raise_for_status()
    #         data = response.json()
            
    #         #DEBUG: Print first few records to inspect structure
    #         print(f" Data fetched from {url}:")
    #         print(json.dumps(data[:3], indent=2))  # Print first 3 records for debugging
            
    #         return data
    #     except requests.exceptions.Timeout:
    #         print(f" Timeout error: API took too long to respond ({url})")
    #     except requests.exceptions.RequestException as e:
    #         print(f" Error fetching data from {url}: {e}")
    #     return []

    def fetch_data(self, url):
        """
        Fetch data from the API. If a last ingestion date exists,
        subtracts one day from it (overlap window) and fetches data
        inserted after that date.
        """
        headers = {"Apikey": self.api_key}
        params = {}

        # Retrieve last ingestion date
        last_date = self.get_last_ingestion_date()
        if last_date:
            try:
                last_date_obj = datetime.strptime(last_date, '%Y-%m-%d')
                # Subtract 1 day for overlap
                overlap_date = (last_date_obj - timedelta(days=1)).strftime('%Y-%m-%d')
                params["after"] = overlap_date  # API filter for fetching new data
            except Exception as e:
                print(f"Error parsing last ingestion date: {e}")
                params["after"] = last_date  # Fallback

        try:
            response = requests.get(url, headers=headers, params=params, timeout=180)
            response.raise_for_status()
            data = response.json()

            # Debugging: Print first 3 records for verification
            print(f" Data fetched from {url}:")
            print(json.dumps(data[:3], indent=2))  

            return data
        except requests.exceptions.Timeout:
            print(f"Timeout error: API took too long to respond ({url})")
        except requests.exceptions.RequestException as e:
            print(f"Error fetching data from {url}: {e}")
        return []


    def transform_data(self, data, table):
        transformed = []
        
        for item in data:
            year = item.get("Year")
            month = item.get("Month")
            cma = item.get("CMA", "Unknown")

            date_str = f"{year}-{int(month):02d}-01"

            if table == "note":
                transformed.append({
                    "id": item["id"],
                    "text": item["Description"],
                    "progress": item["Status"],
                    "dueDate": datetime.utcfromtimestamp(int(item["Due Date"])).strftime('%Y-%m-%d')
                })
            elif table == "employment_data":
                transformed.append({
                    "rec_num": item["REC_NUM"],  
                    "survyear": item["SURVYEAR"],  
                    "survmnth": item["SURVMNTH"],
                    "lfsstat": item["LFSSTAT"],
                    "prov": item["PROV"],
                    "cma": item["CMA"],
                    "age_12": item["AGE_12"],
                    "age_6": item.get("AGE_6", None),
                    "sex": item["SEX"],
                    "marstat": item.get("MARSTAT", None),
                    "educ": item["EDUC"],
                    "mjh": item.get("MJH", None),
                    "everwork": item.get("EVERWORK", None),
                    "ftptlast": item.get("FTPTLAST", None),
                    "cowmain": item.get("COWMAIN", None),
                    "immig": item.get("IMMIG", None),
                    "NAICS_21": item.get("NAICS_21", None),
                    "NOC_10": item.get("NOC_10", None),
                    "HRLYEARN": item.get("HRLYEARN", None),
                    "UNIONN": item.get("UNION", None), 
                    "PERMTEMP": item.get("PERMTEMP", None),
                    "FIRMSIZE": item.get("FIRMSIZE", None),
                    "DURUNEMP": item.get("DURUNEMP", None),
                    "FLOWUNEM": item.get("FLOWUNEM", None),
                    "SCHOOLN": item.get("SCHOOLN", None),
                    "EFAMTYPE": item.get("EFAMTYPE", None),
                    "FINALWT": item.get("FINALWT", None)
                })
            elif table == "apartment_completions":
                transformed.append({
                    "Year": item.get("Year", None),
                    "Month": item.get("Month", None),
                    "CMA": item.get("CMA", None),
                    "structure_1_5": item.get("15 Structure", None),
                    "Units_1_5": item.get("15 Units", None),
                    "Structure_6_19": item.get("619 Structure", None),
                    "Units_6_19": item.get("619 Units", None),
                    "Structure_20_49": item.get("2049 Structure", None),
                    "Units_20_49": item.get("2049 Units", None),
                    "Structure_50_99": item.get("5099 Structure", None),
                    "Units_50_99": item.get("5099 Units", None),
                    "Structure_100_199": item.get("100199 Structure", None),
                    "Units_100_199": item.get("100199 Units", None),
                    "Structure_200_plus": item.get("200+ Structure", None),
                    "Units_200_plus": item.get("200+ Units", None),
                    "Total_structure": item.get("Total Structure", None),
                    "Total_units": item.get("Total Units", None)
                })
            elif table == "apartment_starts":
                transformed.append({
                    "Year": item.get("Year", None),
                    "Month": item.get("Month", None),
                    "CMA": item.get("CMA", None),
                    "Structure_1_5": item.get("15 Structure", None),
                    "Units_1_5": item.get("15 Units", None),
                    "Structure_6_19": item.get("619 Structure", None),
                    "Units_6_19": item.get("619 Units", None),
                    "Structure_20_49": item.get("2049 Structure", None),
                    "Units_20_49": item.get("2049 Units", None),
                    "Structure_50_99": item.get("5099 Structure", None),
                    "Units_50_99": item.get("5099 Units", None),
                    "Structure_100_199": item.get("100199 Structure", None),
                    "Units_100_199": item.get("100199 Units", None),
                    "Structure_200_plus": item.get("200+ Structure", None),
                    "Units_200_plus": item.get("200+ Units", None),
                    "Total_structure": item.get("Total Structure", None),
                    "Total_units": item.get("Total Units", None)
                })
                
            elif table == "housing_starts_and_completions":
                # --- Single-Family Housing Record ---
                single_id = f"{year}-{month}-single-{cma}"
                single_text = (
                    f"Single Family in {cma} ({month}/{year}): "
                    f"Starts {item.get('Singles_starts', 0)}, "
                    f"Completions {item.get('Singles_complete', 0)}"
                )
                single_starts = item.get('Singles_starts', 0) or 1  # Avoid division by zero
                single_progress = round((item.get('Singles_complete', 0) / single_starts) * 100, 2) if item.get('Singles_starts', 0) else 0
                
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
                    f"Starts {item.get('Apt_Other_starts', 0)}, "
                    f"Completions {item.get('Apt_other_complete', 0)}"
                )
                multi_starts = item.get('Apt_Other_starts', 0) or 1  # Avoid division by zero
                multi_progress = round((item.get('Apt_other_complete', 0) / multi_starts) * 100, 2) if item.get('Apt_Other_starts', 0) else 0
                
                transformed.append({
                    "id": multi_id,
                    "text": multi_text,
                    "progress": multi_progress,
                    "dueDate": date_str
                })
        return transformed


    def check_existing_data(self, conn, table, key, value):
        """ Generic function to check if a row exists in any table """
        with conn.cursor() as cursor:
            cursor.execute(f"SELECT {key} FROM {table} WHERE {key} = %s", (value,))
            return cursor.fetchone() is not None

    def insert_data(self, transformed_data, table):
        try:
            conn = pymysql.connect(**self.db_config)
            with conn.cursor() as cursor:
                for item in transformed_data:
                    if table == "note":
                        cursor.execute("""
                            INSERT INTO note (id, text, progress, dueDate)
                            VALUES (%s, %s, %s, %s)
                            ON DUPLICATE KEY UPDATE 
                                text = VALUES(text), 
                                progress = VALUES(progress), 
                                dueDate = VALUES(dueDate)
                        """, (item["id"], item["text"], item["progress"], item["dueDate"]))

                    elif table == "employment_data":
                        cursor.execute("""
                            INSERT INTO employment_data (rec_num, survyear, survmnth, lfsstat, prov, cma, age_12, age_6, sex, marstat, educ, mjh, everwork, ftptlast, cowmain, immig, NAICS_21, NOC_10, HRLYEARN, UNIONN, PERMTEMP, FIRMSIZE, DURUNEMP, FLOWUNEM, SCHOOLN, EFAMTYPE, FINALWT)
                            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                            ON DUPLICATE KEY UPDATE 
                                survyear = VALUES(survyear), 
                                survmnth = VALUES(survmnth), 
                                lfsstat = VALUES(lfsstat), 
                                prov = VALUES(prov), 
                                cma = VALUES(cma),
                                age_12 = VALUES(age_12),
                                age_6 = VALUES(age_6),
                                sex = VALUES(sex),
                                marstat = VALUES(marstat),
                                educ = VALUES(educ),
                                mjh = VALUES(mjh), 
                                everwork = VALUES(everwork),
                                ftptlast = VALUES(ftptlast),
                                cowmain = VALUES(cowmain),
                                immig = VALUES(immig),
                                NAICS_21 = VALUES(NAICS_21),
                                NOC_10 = VALUES(NOC_10),
                                HRLYEARN = VALUES(HRLYEARN),
                                UNIONN = VALUES(UNIONN),
                                PERMTEMP = VALUES(PERMTEMP),
                                FIRMSIZE = VALUES(FIRMSIZE),
                                DURUNEMP = VALUES(DURUNEMP),
                                FLOWUNEM = VALUES(FLOWUNEM),
                                SCHOOLN = VALUES(SCHOOLN),
                                EFAMTYPE = VALUES(EFAMTYPE),
                                FINALWT = VALUES(FINALWT)
                        """, (item["rec_num"], item["survyear"], item["survmnth"], item["lfsstat"], item["prov"], item["cma"], item.get("AGE_12", None) if item.get("AGE_12") != "" else None, item.get("AGE_6", None) if item.get("AGE_6") != "" else None, item["sex"], item["marstat"], item["educ"], item["mjh"], item["everwork"], item["ftptlast"], item["cowmain"], item["immig"], item["NAICS_21"], item["NOC_10"], item["HRLYEARN"], item["UNIONN"], item["PERMTEMP"], item["FIRMSIZE"], item["DURUNEMP"], item["FLOWUNEM"], item["SCHOOLN"], item["EFAMTYPE"], item["FINALWT"]))

                    elif table == "apartment_completions":
                        cursor.execute("""
                            INSERT INTO apartment_completions (Year, Month, CMA, Structure_1_5, Units_1_5, Structure_6_19, Units_6_19, Structure_20_49, Units_20_49, Structure_50_99, Units_50_99, Structure_100_199, Units_100_199, Structure_200_plus, Units_200_plus, Total_Structure, Total_Units)
                            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                            ON DUPLICATE KEY UPDATE 
                                Structure_1_5 = VALUES(Structure_1_5),
                                Units_1_5 = VALUES(Units_1_5),
                                Structure_6_19 = VALUES(Structure_6_19),
                                Units_6_19 = VALUES(Units_6_19),
                                Structure_20_49 = VALUES(Structure_20_49),
                                Units_20_49 = VALUES(Units_20_49),
                                Structure_50_99 = VALUES(Structure_50_99),
                                Units_50_99 = VALUES(Units_50_99),
                                Structure_100_199 = VALUES(Structure_100_199),
                                Units_100_199 = VALUES(Units_100_199),
                                Structure_200_plus = VALUES(Structure_200_plus),
                                Units_200_plus = VALUES(Units_200_plus),
                                Total_Structure = VALUES(Total_Structure),
                                Total_Units = VALUES(Total_Units)
                        """, (item["Year"], item["Month"], item["CMA"], item.get("1-5 Structure", None), item.get("1-5 Units", None), item.get("6-19 Structure", None), item.get("6-19 Units", None), item.get("20-49 Structure", None), item.get("20-49 Units", None), item.get("50-99 Structure", None), item.get("50-99 Units", None), item.get("100-199 Structure", None), item.get("100-199 Units", None), item.get("200+ Structure", None), item.get("200+ Units", None), item.get("Total Structure", None), item.get("Total Units", None)))

                    elif table == "apartment_starts":
                        cursor.execute("""
                            INSERT INTO apartment_starts (Year, Month, CMA, Structure_1_5, Units_1_5, Structure_6_19, Units_6_19, Structure_20_49, Units_20_49, Structure_50_99, Units_50_99, Structure_100_199, Units_100_199, Structure_200_plus, Units_200_plus, Total_Structure, Total_Units)
                            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                            ON DUPLICATE KEY UPDATE 
                                Structure_1_5 = VALUES(Structure_1_5),
                                Units_1_5 = VALUES(Units_1_5),
                                Structure_6_19 = VALUES(Structure_6_19),
                                Units_6_19 = VALUES(Units_6_19),
                                Structure_20_49 = VALUES(Structure_20_49),
                                Units_20_49 = VALUES(Units_20_49),
                                Structure_50_99 = VALUES(Structure_50_99),
                                Units_50_99 = VALUES(Units_50_99),
                                Structure_100_199 = VALUES(Structure_100_199),
                                Units_100_199 = VALUES(Units_100_199),
                                Structure_200_plus = VALUES(Structure_200_plus),
                                Units_200_plus = VALUES(Units_200_plus),
                                Total_Structure = VALUES(Total_Structure),
                                Total_Units = VALUES(Total_Units)
                        """, (item["Year"], item["Month"], item["CMA"], item.get("1-5 Structure", None), item.get("1-5 Units", None), item.get("6-19 Structure", None), item.get("6-19 Units", None), item.get("20-49 Structure", None), item.get("20-49 Units", None), item.get("50-99 Structure", None), item.get("50-99 Units", None), item.get("100-199 Structure", None), item.get("100-199 Units", None), item.get("200+ Structure", None), item.get("200+ Units", None), item.get("Total Structure", None), item.get("Total Units", None)))


                    elif table == "housing_starts_and_completions":
                        cursor.execute("""
                            INSERT INTO housing_starts_and_completions (Year, Month, CMA, Singles_starts, Semis_starts, Row_starts, Apt_other_starts, Total_starts, Singles_complete, Semis_complete, Row_complete, Apt_other_complete, Total_complete)
                            VALUES (%s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s, %s)
                            ON DUPLICATE KEY UPDATE 
                                Singles_starts = VALUES(Singles_starts),
                                Semis_starts = VALUES(Semis_starts),
                                Row_starts = VALUES(Row_starts),
                                Apt_other_starts = VALUES(Apt_Other_starts),
                                Total_starts = VALUES(Total_starts),
                                Singles_complete = VALUES(Singles_complete),
                                Semis_complete = VALUES(Semis_complete),
                                Row_complete = VALUES(Row_complete),
                                Apt_other_complete = VALUES(Apt_other_complete),
                                Total_complete = VALUES(Total_complete)
                        """, (item["Year"], item["Month"], item["CMA"], item["Singles_starts"], item["Semis_starts"], item["Row_starts"], item["Apt_other_starts"], item["Total_starts"], item["Singles_complete"], item["Semis_complete"], item["Row_complete"], item["Apt_other_complete"], item["Total_complete"]))

            conn.commit()
        except Exception as e:
            print(f"Database error: {e}")
        finally:
            if conn:
                conn.close()

    def run(self):
        for table, url in self.api_urls.items():
            data = self.fetch_data(url)
        
            if data:
                transformed_data = self.transform_data(data, table)
                self.insert_data(transformed_data, table)
            
        print("Data ingestion done")

if __name__ == "__main__":
    ingester = HousingDataIngester()
    ingester.run()
