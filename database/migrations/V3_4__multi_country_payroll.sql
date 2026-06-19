-- V3_4__multi_country_payroll.sql
-- Multi-country payroll configuration: country profiles, tax rules, benefits.
-- All additive; idempotent with IF NOT EXISTS.
-- Feature flags: feature.payroll.multi_country, feature.payroll.tax_engine

CREATE TABLE IF NOT EXISTS country_payroll_profiles (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code        VARCHAR(3) NOT NULL UNIQUE, -- ISO 3166-1 alpha-3
    country_name        VARCHAR(100) NOT NULL,
    currency_code       VARCHAR(3) NOT NULL, -- ISO 4217
    currency_symbol     VARCHAR(5),
    fiscal_year_start   INTEGER DEFAULT 1, -- Month (1=Jan)
    fiscal_year_end     INTEGER DEFAULT 12,
    min_wage_hourly     DECIMAL(10,2),
    max_insurable       DECIMAL(12,2), -- Max insurable salary for social security
    work_week_days      INTEGER DEFAULT 5,
    work_week_hours     INTEGER DEFAULT 40,
    overtime_multiplier DECIMAL(4,2) DEFAULT 1.5,
    night_shift_premium DECIMAL(4,2) DEFAULT 0.25,
    holiday_premium     DECIMAL(4,2) DEFAULT 2.0,
    enabled             BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS country_tax_rules (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code        VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    tax_year            INTEGER NOT NULL,
    bracket_name        VARCHAR(100) NOT NULL,
    min_amount          DECIMAL(12,2) NOT NULL,
    max_amount          DECIMAL(12,2), -- NULL = no upper limit
    tax_rate            DECIMAL(6,4) NOT NULL, -- e.g., 0.2500 = 25%
    fixed_amount        DECIMAL(10,2) DEFAULT 0, -- Fixed deduction per bracket
    deduction_rules     TEXT, -- JSON: standard deductions, exemptions
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_country_tax_rules_country ON country_tax_rules(country_code);
CREATE INDEX IF NOT EXISTS idx_country_tax_rules_year ON country_tax_rules(tax_year);

CREATE TABLE IF NOT EXISTS country_social_contributions (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code        VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    contribution_year   INTEGER NOT NULL,
    contribution_name   VARCHAR(100) NOT NULL, -- e.g., "Social Security", "Health Insurance"
    employer_rate       DECIMAL(6,4) NOT NULL DEFAULT 0,
    employee_rate       DECIMAL(6,4) NOT NULL DEFAULT 0,
    max_base            DECIMAL(12,2), -- Max salary base for calculation
    min_base            DECIMAL(12,2) DEFAULT 0,
    is_active           BOOLEAN NOT NULL DEFAULT TRUE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_country_social_contributions_country ON country_social_contributions(country_code);

CREATE TABLE IF NOT EXISTS country_public_holidays (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    country_code        VARCHAR(3) NOT NULL REFERENCES country_payroll_profiles(country_code),
    holiday_year        INTEGER NOT NULL,
    holiday_name        VARCHAR(200) NOT NULL,
    holiday_date        DATE NOT NULL,
    is_recurring        BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_country_holidays_country ON country_public_holidays(country_code);
CREATE INDEX IF NOT EXISTS idx_country_holidays_year ON country_public_holidays(holiday_year);

-- ============================================================================
-- Seed data: UAE, USA, India (starter countries)
-- ============================================================================
INSERT INTO country_payroll_profiles (country_code, country_name, currency_code, currency_symbol, fiscal_year_start, fiscal_year_end, min_wage_hourly, overtime_multiplier, night_shift_premium, holiday_premium)
VALUES
    ('UAE', 'United Arab Emirates', 'AED', 'د.إ', 1, 12, NULL, 1.5, 0.25, 2.0),
    ('USA', 'United States', 'USD', '$', 1, 12, 7.25, 1.5, 0.0, 2.0),
    ('IND', 'India', 'INR', '₹', 4, 3, NULL, 2.0, 0.0, 2.0)
ON CONFLICT (country_code) DO NOTHING;

-- Feature flags
INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.payroll.multi_country', 'Enable multi-country payroll configuration', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;

INSERT INTO feature_flags (flag_key, description, enabled, created_at)
VALUES ('feature.payroll.tax_engine', 'Enable automated tax calculation engine', FALSE, NOW())
ON CONFLICT (flag_key) DO NOTHING;
