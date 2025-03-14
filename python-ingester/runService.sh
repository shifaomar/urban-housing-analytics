#!/bin/sh
# Explicitly set DATA_SERVICE if not already set
export DATA_SERVICE=${DATA_SERVICE:-MOCK}

cd /usr/app
if [ "$DATA_SERVICE" = "MOCK" ]; then
    echo "Running MockDataHousing.py"
    echo "Running MockDataLabour.py"
    
    /usr/local/bin/python MockDataHousing.py
    /usr/local/bin/python MockDataLabour.py
else
    echo "Running DataIngester.py"
    /usr/local/bin/python DataIngester.py
fi
