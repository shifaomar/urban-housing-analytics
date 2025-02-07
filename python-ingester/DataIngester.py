import os
import requests
import pymysql
import json
from datetime import datetime

class DataIngester:
    def __init__(self):
        self.api_key = os.getenv("API_KEY")
        self.db_config = {
            "host": os.getenv("DB_HOST", "database"),
			"port": int(os.getenv("DB_PORT", 3306)),
            "user": os.getenv("DB_USER", "root"),
            "password": os.getenv("DB_PASSWORD", "pwd"),
            "database": os.getenv("DB_DATABASE", "template_db")
        }
        self.api_url = "https://cis-data-service.socs.uoguelph.ca/data/tasks"

    def fetch_data(self):
        headers = {"Apikey": self.api_key}
        response = requests.get(self.api_url, headers=headers)
		
        if response.status_code == 200:
            return response.json()
			
        else:
            print(f"Error fetching data: {response.status_code}")
            return []

    def transform_data(self, data):
        transformed = []
		
        for item in data:
            transformed.append({
                "id": item["id"],
                "text": item["Description"],
                "progress": item["Status"],
                "dueDate": datetime.utcfromtimestamp(int(item["Due Date"])).strftime('%Y-%m-%d')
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
			
        print("Data ingestion done")

if __name__ == "__main__":
    ingester = DataIngester()
    ingester.run()
