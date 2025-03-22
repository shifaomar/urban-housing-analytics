# Use the latest stable Python runtime as a parent image
FROM python:3.11-slim

# Set the working directory in the container
WORKDIR /usr/app/

# Install necessary system dependencies
RUN apt-get update && apt-get install -y cron && rm -rf /var/lib/apt/lists/* /var/cache/apt/archives/*

# Copy the requirements file into the container
COPY requirements.txt .

# Install Python dependencies
RUN pip install -r requirements.txt

#Used for mock data when data service is not working

########################################################################################
#              Change DATA_SERVICE to equal NONE when use DataIngester
########################################################################################
# ENV DATA_SERVICE=NONE  
# COPY MockDataHousing.py .
# COPY MockDataLabour.py .
# COPY housing_starts_completions.json .
# COPY labour_market.json .

# Copy the Python code into the container
# You may need to copy more than one file to get your entire OO program
COPY DataIngester.py .

# Copy the entrypoint script into the container and make it executable
# COPY runService.sh .
# RUN chmod +x runService.sh

# These next lines set up a cron job to
# run the script every 24 hours.
COPY ingester-cron /etc/cron.d/ingester-cron

# Convert Windows-style CRLF line endings to Unix-style LF, Give execution rights on the cron job, Apply cron job
RUN sed -i 's/\r$//' /etc/cron.d/ingester-cron \
 && chmod 664 /etc/cron.d/ingester-cron \
 && crontab /etc/cron.d/ingester-cron


# command to make cron run the script 
# CMD ["sh", "-c", "cron -f & tail -f /var/log/cron.log"]
# CMD ["/usr/local/bin/python", "DataIngester.py"]
CMD ["cron", "-f"]

