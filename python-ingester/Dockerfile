# Use the latest stable Python runtime as a parent image
FROM python:3.11-slim

# Set the working directory in the container
WORKDIR /usr/app/

# Copy the requirements file into the container
COPY requirements.txt .

# Install Python dependencies
RUN pip install -r requirements.txt

# Copy the Python code into the container
# You may need to copy more than one file to get your entire OO program
COPY DataIngester.py .

# command to run the script once and keep the container running
# CMD ["sh", "-c", "sleep 20 && python DataIngester.py && tail -f /dev/null"]

# These next lines set up a cron job to
# run the script every 24 hours.
COPY ingester-cron /etc/cron.d/ingester-cron

# Give execution rights on the cron job
RUN chmod 0644 /etc/cron.d/ingester-cron

# Apply cron job
RUN crontab /etc/cron.d/ingester-cron