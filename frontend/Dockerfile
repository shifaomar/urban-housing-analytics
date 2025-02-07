# Use an official Node.js runtime as a parent image
FROM node:18

# Set the working directory in the container
WORKDIR /usr/src/app

# Copy package.json and package-lock.json files to the container
COPY package*.json ./

# Update npm to a newer version (for example, npm 8)
RUN npm install -g npm@8

# Set environment variable for CI and install dependencies
ENV CI=true
RUN npm ci --no-audit --progress=false --verbose

# Copy the rest of the application files to the container
COPY . .

# Expose the port the app runs on
EXPOSE 3000

# Define the command to run the app using react-scripts
CMD ["npm", "start"]
