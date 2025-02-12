use template_db;

create table if not exists note
(
    id int auto_increment comment 'Primary Key'
        primary key,
    text varchar(255) null,
    progress varchar(50) default 'not started',
    dueDate DATE NULL
);

-- Just Some Dummy Tables For Now We Can Change Later
CREATE TABLE HousingProjects (
    project_id INT PRIMARY KEY,  -- Assuming INT as the data type for the project ID
    city VARCHAR(50),            -- Store city name (Hamilton or Toronto)
    project_type VARCHAR(50),    -- Type of the project (Residential, Commercial, Mixed-use, etc.)
    start_date DATE,             -- Start date of the project
    completion_date DATE,       -- Completion date of the project
    units_completed INT         -- Number of units completed
);

-- Table: Demographics
CREATE TABLE Demographics (
    city VARCHAR(50) PRIMARY KEY,  -- City name (Hamilton or Toronto)
    population INT,               -- Population of the city
    family_size_average DECIMAL(3,2),  -- Average family size (e.g., 3.2)
    single_income_percentage DECIMAL(5,2), -- Percentage of single-income households
    unemployment_rate DECIMAL(5,2)   -- Unemployment rate in percentage
);

-- Table: HousingDemand
CREATE TABLE HousingDemand (
    city VARCHAR(50) PRIMARY KEY,        -- City name (Hamilton or Toronto)
    housing_demand_score INT,            -- A calculated demand score based on factors
    demand_type VARCHAR(50)              -- Type of demand (Single-income, Family housing, etc.)
);



