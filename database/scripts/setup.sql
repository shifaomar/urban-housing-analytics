use template_db;

create table if not exists note
(
    id int auto_increment comment 'Primary Key'
        primary key,
    text varchar(255) null,
    progress varchar(50) default 'not started',
    dueDate DATE NULL
);

-- -- Just Some Dummy Tables For Now We Can Change Later
-- CREATE TABLE HousingProjects (
--     project_id INT PRIMARY KEY,  -- Assuming INT as the data type for the project ID
--     city VARCHAR(50),            -- Store city name (Hamilton or Toronto)
--     project_type VARCHAR(50),    -- Type of the project (Residential, Commercial, Mixed-use, etc.)
--     start_date DATE,             -- Start date of the project
--     completion_date DATE,       -- Completion date of the project
--     units_completed INT         -- Number of units completed
-- );

CREATE TABLE employment_data (
    rec_num INT PRIMARY KEY,  -- Order of record in file
    survyear INT,  -- Survey year
    survmnth INT,  -- Survey month (1-12)
    lfsstat INT,  -- Labour force status (1-4)
    prov INT,  -- Province code (10-59)
    cma INT,  -- Census Metropolitan Area code (0-9)
    age_12 INT,  -- Five-year age group (1-12)
    age_6 INT,  -- Age in 2-3 year groups (1-6)
    sex INT,  -- Sex (1 = Male, 2 = Female)
    marstat INT,  -- Marital status (1-6)
    educ INT,  -- Highest education level (0-6)
    mjh INT,  -- Single/multiple jobholder (1-2)
    everwork INT,  -- Has worked in the last year (1-3)
    ftptlast INT,  -- Full-time/part-time last job (1-2)
    cowmain INT,  -- Class of worker (1-7)
    immig INT,  -- Immigrant status (1-3)
    NAICS_21 INT,  -- Industry code (1-21)
    NOC_10 INT,  -- Occupation code (1-10)
    HRLYEARN DECIMAL(10,2),  -- Hourly wages
    UNIONN INT,  -- Union status (1-3)
    PERMTEMP INT,  -- Job permanency (1-4)
    FIRMSIZE INT,  -- Firm size (1-4)
    DURUNEMP INT,  -- Duration of unemployment (weeks)
    FLOWUNEM INT,  -- Flows into unemployment (1-8)
    SCHOOLN INT,  -- Student status (1-3)
    EFAMTYPE INT,  -- Economic family type (1-18)
    FINALWT DECIMAL(10,2)  -- Weight for statistical adjustments
);


CREATE TABLE housing_starts_and_completions(
    Year INT,  -- Year of the housing data
    Month INT,  -- Month (1-12)
    CMA VARCHAR(50),  -- Census Metropolitan Area
    Singles_starts INT,  -- Single-family housing starts
    Semis_starts INT,  -- Semi-detached housing starts
    Row_starts INT,  -- Row housing (townhouses) starts
    Apt_other_starts INT,  -- Apartment & other multi-unit starts
    Total_starts INT,  -- Total housing starts
    Singles_complete INT,  -- Single-family housing completions
    Semis_complete INT,  -- Semi-detached housing completions
    Row_complete INT,  -- Row housing completions
    Apt_other_complete INT,  -- Apartment & other completions
    Total_complete INT,  -- Total housing completions
    PRIMARY KEY (Year, Month, CMA)  -- Unique per period & location
);

CREATE TABLE apartment_starts(
    Year INT,  
    Month INT,  
    CMA VARCHAR(50),  
    Structure_1_5 INT,  
    Units_1_5 INT,  
    Structure_6_19 INT,  
    Units_6_19 INT,  
    Structure_20_49 INT,  
    Units_20_49 INT,  
    Structure_50_99 INT,  
    Units_50_99 INT,  
    Structure_100_199 INT,  
    Units_100_199 INT,  
    Structure_200_plus INT,  
    Units_200_plus INT,  
    Total_Structure INT,  
    Total_Units INT,  
    PRIMARY KEY (Year, Month, CMA)
);

CREATE TABLE apartment_completions(
    Year INT,  
    Month INT,  
    CMA VARCHAR(50),  
    Structure_1_5 INT,  
    Units_1_5 INT,  
    Structure_6_19 INT,  
    Units_6_19 INT,  
    Structure_20_49 INT,  
    Units_20_49 INT,  
    Structure_50_99 INT,  
    Units_50_99 INT,  
    Structure_100_199 INT,  
    Units_100_199 INT,  
    Structure_200_plus INT,  
    Units_200_plus INT,  
    Total_Structure INT,  
    Total_Units INT,  
    PRIMARY KEY (Year, Month, CMA)
);

-- Table: Demographics
-- CREATE TABLE Demographics (
--     city VARCHAR(50) PRIMARY KEY,  -- City name (Hamilton or Toronto)
--     population INT,               -- Population of the city
--     family_size_average DECIMAL(3,2),  -- Average family size (e.g., 3.2)
--     single_income_percentage DECIMAL(5,2), -- Percentage of single-income households
--     unemployment_rate DECIMAL(5,2)   -- Unemployment rate in percentage
-- );

-- -- Table: HousingDemand
-- CREATE TABLE HousingDemand (
--     city VARCHAR(50) PRIMARY KEY,        -- City name (Hamilton or Toronto)
--     housing_demand_score INT,            -- A calculated demand score based on factors
--     demand_type VARCHAR(50)              -- Type of demand (Single-income, Family housing, etc.)
-- );




