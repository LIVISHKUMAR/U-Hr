Design a configurable payroll calculation system where all salary, deductions, and contributions are not hardcoded but defined per company.

The system must support multiple companies, and each company should be able to define its own payroll rules via configuration.

Requirements:
Company-based configuration
Each company has its own payroll configuration set.
No default global calculation logic should be hardcoded.
Configurable components
Each company should be able to define:
Basic salary structure
Allowances (e.g., HRA, travel, food)
Deductions (e.g., tax, insurance, loans, PF)
Employer contributions (if applicable)
Bonus and overtime rules
Rule engine support
Calculations must be rule-driven (not code-driven).
Rules should support:
Percentage-based calculations
Fixed amount calculations
Conditional logic (IF/ELSE based on salary range, role, department, etc.)
Flexibility
Companies can add, edit, or remove payroll components without code changes.
Support versioning of payroll rules (old payroll should not break when rules change).
Output
Generate monthly payslip with breakdown:
Gross salary
Deductions
Net salary
Auditability
Store which rule was applied for each calculation.
Maintain history of payroll calculations.
Goal:

Remove all default calculation logic and make payroll fully configurable per company through a rule-based system or configuration layer.