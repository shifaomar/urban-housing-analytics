#!/bin/bash
# Exit immediately if a command exits with a non-zero status
set -e

echo "Starting integration tests..."

# 1. Run Frontend Tests
echo ">> Running frontend tests..."
cd frontend || { echo "Frontend directory not found"; exit 1; }
npm install
npm test -- "src/tests/AgeGroupAnalysisDashboard.test.tsx"

# 2. Run Backend Tests
echo ">> Running backend tests..."
cd ../backend || { echo "Backend directory not found"; exit 1; }

./gradlew test \
  --tests "com.example.cis4900.spring.template.controllers.CmaHeatMapControllerTest" \
  --tests "com.example.cis4900.spring.template.trends.dao.CmaHeatMapDaoTest" \
  --tests "com.example.cis4900.spring.template.trends.dto.CmaHeatMapDtoTest"

# 3. Run Data Ingester (Python) Tests
echo ">> Running data ingester tests..."
cd ../python-ingester || { echo "Ingester directory not found"; exit 1; }
pip install -r requirements.txt
pytest

echo "All integration tests passed successfully."
