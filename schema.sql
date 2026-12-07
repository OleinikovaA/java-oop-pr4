CREATE TABLE IF NOT EXISTS employees (
                                         id SERIAL PRIMARY KEY,
                                         type VARCHAR(50) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    position VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    experience_years INT NOT NULL,
    salary DOUBLE PRECISION NOT NULL,
    annual_bonus_percent DOUBLE PRECISION,
    has_medical_insurance BOOLEAN,
    team_size INT,
    management_allowance DOUBLE PRECISION,
    contract_months INT,
    hourly_rate DOUBLE PRECISION,
    mentor_name VARCHAR(150),
    university VARCHAR(150),
    quantity INT NOT NULL DEFAULT 1
    );