-- V4_0__configurable_payroll.sql
-- Configurable payroll calculation system

-- Payroll Configurations
CREATE TABLE IF NOT EXISTS payroll_configs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    config_version VARCHAR(50) NOT NULL,
    description TEXT,
    is_active BOOLEAN NOT NULL DEFAULT false,
    is_draft BOOLEAN NOT NULL DEFAULT true,
    effective_from TIMESTAMP,
    effective_to TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT uk_payroll_config_version UNIQUE (company_id, config_version)
);
CREATE INDEX IF NOT EXISTS idx_payroll_config_company ON payroll_configs(company_id);
CREATE INDEX IF NOT EXISTS idx_payroll_config_active ON payroll_configs(company_id, is_active);

-- Payroll Components (Allowances, Deductions, Employer Contributions)
CREATE TABLE IF NOT EXISTS payroll_components (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_id UUID NOT NULL REFERENCES payroll_configs(id) ON DELETE CASCADE,
    company_id UUID NOT NULL REFERENCES companies(id),
    component_type VARCHAR(50) NOT NULL, -- EARNING, DEDUCTION, EMPLOYER_CONTRIBUTION
    code VARCHAR(100) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    calculation_type VARCHAR(50) NOT NULL, -- FIXED, PERCENTAGE, FORMULA
    fixed_amount DECIMAL(12,2),
    percentage DECIMAL(5,2),
    formula TEXT, -- JSON-based formula expression
    is_taxable BOOLEAN NOT NULL DEFAULT true,
    is_statutory BOOLEAN NOT NULL DEFAULT false,
    display_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payroll_component UNIQUE (config_id, code)
);
CREATE INDEX IF NOT EXISTS idx_payroll_component_config ON payroll_components(config_id);
CREATE INDEX IF NOT EXISTS idx_payroll_component_type ON payroll_components(component_type);

-- Payroll Rules (Conditional logic)
CREATE TABLE IF NOT EXISTS payroll_rules (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    config_id UUID NOT NULL REFERENCES payroll_configs(id) ON DELETE CASCADE,
    company_id UUID NOT NULL REFERENCES companies(id),
    rule_name VARCHAR(100) NOT NULL,
    description TEXT,
    rule_type VARCHAR(50) NOT NULL, -- CONDITION, FORMULA, OVERRIDE
    condition TEXT NOT NULL, -- JSON condition: {"component": "HRA", "field": "basicSalary", "operator": "GTE", "value": 50000}
    action TEXT NOT NULL, -- JSON action: {"type": "SET_COMPONENT", "componentCode": "HRA", "value": 0.4}
    priority INTEGER NOT NULL DEFAULT 100,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_payroll_rule_config ON payroll_rules(config_id);
CREATE INDEX IF NOT EXISTS idx_payroll_rule_priority ON payroll_rules(config_id, priority);

-- Payroll Audit Logs
CREATE TABLE IF NOT EXISTS payroll_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    employee_id UUID NOT NULL REFERENCES employees(id),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs(id),
    component_code VARCHAR(100) NOT NULL,
    component_type VARCHAR(50) NOT NULL,
    calculated_value DECIMAL(12,2) NOT NULL,
    calculation_details TEXT, -- JSON: how the value was calculated
    applied_rule_id UUID,
    applied_rule_name VARCHAR(100),
    calculation_method VARCHAR(50) NOT NULL, -- FIXED, PERCENTAGE, FORMULA, RULE_ENGINE
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_run ON payroll_audit_logs(payroll_run_id);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_employee ON payroll_audit_logs(employee_id, month, year);
CREATE INDEX IF NOT EXISTS idx_payroll_audit_company ON payroll_audit_logs(company_id, month, year);

-- Payslips
CREATE TABLE IF NOT EXISTS payslips (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id),
    employee_id UUID NOT NULL REFERENCES employees(id),
    payroll_run_id UUID NOT NULL REFERENCES payroll_runs(id),
    config_id UUID NOT NULL REFERENCES payroll_configs(id),
    month INTEGER NOT NULL,
    year INTEGER NOT NULL,
    payslip_data TEXT NOT NULL, -- JSON: complete payslip breakdown
    gross_salary DECIMAL(12,2) NOT NULL,
    total_deductions DECIMAL(12,2) NOT NULL,
    net_salary DECIMAL(12,2) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'GENERATED', -- GENERATED, APPROVED, DISPUTED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_payslip UNIQUE (employee_id, month, year)
);
CREATE INDEX IF NOT EXISTS idx_payslip_company ON payslips(company_id, month, year);
CREATE INDEX IF NOT EXISTS idx_payslip_employee ON payslips(employee_id);
CREATE INDEX IF NOT EXISTS idx_payslip_run ON payslips(payroll_run_id);

-- Insert default configuration for existing companies
DO $$
DECLARE
    v_company_id UUID;
    v_config_id UUID;
BEGIN
    FOR v_company_id IN SELECT id FROM companies LOOP
        INSERT INTO payroll_configs (id, company_id, config_version, description, is_active, is_draft, effective_from)
        VALUES (gen_random_uuid(), v_company_id, '1.0.0', 'Default payroll configuration', true, false, CURRENT_TIMESTAMP)
        RETURNING id INTO v_config_id;

        -- Basic Salary
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'BASIC', 'Basic Salary', 'FIXED', 0, true, true, 1);

        -- HRA
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'HRA', 'House Rent Allowance', 'PERCENTAGE', 40, '{basicSalary} * 0.4', true, false, 2);

        -- Transport Allowance
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'TRANSPORT', 'Transport Allowance', 'FIXED', 1600, true, false, 3);

        -- Medical Allowance
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'MEDICAL', 'Medical Allowance', 'FIXED', 1250, true, false, 4);

        -- Special Allowance
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'SPECIAL', 'Special Allowance', 'PERCENTAGE', 10, '{basicSalary} * 0.1', true, false, 5);

        -- Performance Bonus
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'PERFORMANCE_BONUS', 'Performance Bonus', 'FIXED', 0, true, false, 6);

        -- Overtime Pay
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EARNING', 'OVERTIME_PAY', 'Overtime Pay', 'FIXED', 0, true, false, 7);

        -- PF Employee
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'PF_EMPLOYEE', 'Provident Fund (Employee)', 'PERCENTAGE', 12, 'LEAST({basicSalary}, 15000) * 0.12', false, true, 10);

        -- PF Employer
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EMPLOYER_CONTRIBUTION', 'PF_EMPLOYER', 'Provident Fund (Employer)', 'PERCENTAGE', 3.67, 'LEAST({basicSalary}, 15000) * 0.0367', false, true, 11);

        -- ESI Employee
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'ESI_EMPLOYEE', 'ESI (Employee)', 'PERCENTAGE', 0.75, 'CASE WHEN {grossSalary} <= 21000 THEN {grossSalary} * 0.0075 ELSE 0 END', false, true, 12);

        -- ESI Employer
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, percentage, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'EMPLOYER_CONTRIBUTION', 'ESI_EMPLOYER', 'ESI (Employer)', 'PERCENTAGE', 3.25, 'CASE WHEN {grossSalary} <= 21000 THEN {grossSalary} * 0.0325 ELSE 0 END', false, true, 13);

        -- Professional Tax
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'PROFESSIONAL_TAX', 'Professional Tax', 'FORMULA', 'CASE WHEN {grossSalary} <= 7500 THEN 0 WHEN {grossSalary} <= 10000 THEN 175 ELSE 200 END', false, true, 14);

        -- TDS
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, formula, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'TDS', 'Tax Deducted at Source', 'FORMULA', '0', false, true, 15);

        -- Loan Recovery
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'LOAN_RECOVERY', 'Loan Recovery', 'FIXED', 0, false, false, 16);

        -- Advance Recovery
        INSERT INTO payroll_components (config_id, company_id, component_type, code, name, calculation_type, fixed_amount, is_taxable, is_statutory, display_order)
        VALUES (v_config_id, v_company_id, 'DEDUCTION', 'ADVANCE_RECOVERY', 'Advance Recovery', 'FIXED', 0, false, false, 17);

    END LOOP;
END$$;
