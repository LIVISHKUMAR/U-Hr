## Complete Payroll System Analysis

### **System Architecture Overview**

The U Hr payroll system is a microservices-based application consisting of:

- **Payroll Service** (Port 8085) - Handles all payroll calculations
- **Notification Service** - Sends payslip availability alerts
- **Employee Service** - Maintains employee master data
- **Attendance Service** - Provides working hours/overtime data
- **PostgreSQL Database** - Stores payroll configurations and results
- **React Frontend** - Employee and HR interfaces

---

## **1. HOW PAYROLL WORKS**



### **A. Data Model**


The payroll system uses three main entities:


```

SalaryStructure (Employee Pay Config)
    ↓
PayrollRun (Monthly Calculation Result)
    ↓
Payslip (Generated Document)
```

#### **SalaryStructure** - Employee Pay Configuration
Each employee has a salary structure containing:

**Earnings (10 components):**
- Basic Salary
- HRA (House Rent Allowance)
- Transport Allowance
- Medical Allowance
- Special Allowance
- Performance Bonus
- Overtime Pay
- Shift Allowance
- Other Allowances
- **Gross Salary = Sum of all earnings**

**Deductions (7 components):**
- Provident Fund (PF) - 12% of capped wages
- ESI (Employee State Insurance) - 0.75% on gross ≤ ₹21,000
- Professional Tax - Based on slab
- Income Tax (TDS) - Based on annual income
- Loan Recovery
- Advance Recovery  
- Other Deductions
- **Net Salary = Gross - Total Deductions**

---

### **B. Payroll Calculation Process**

The `PayrollCalculator` component uses **Indian statutory formulas**:

#### **1️⃣ Setup Salary Structure**

```java
// Example: Employee joins with salary
Employee: Rahul
  ↓ Create/Update SalaryStructure
Basic:        ₹50,000
HRA:          ₹10,000
Transport:    ₹5,000
Medical:      ₹2,000
Special:      ₹5,000
Performance:  ₹10,000
Other:        ₹3,000
—————————————————————
Gross:        ₹85,000
```

#### **2️⃣ Calculate Statutory Deductions**

When salary structure is created/updated, `calculator.calculate(salaryStructure)` computes:

**Provident Fund (PF):**
```
PF Wages = min(Basic + DA, ₹15,000)  // Capped at max wage
PF Employee = 12% × PF Wages         // Employee contribution
PF Employer = 3.67% × PF Wages       // Employer contribution (not in payslip)
```
Example: `₹50,000 (Basic) → PF Wages = ₹15,000 → Employee PF = ₹1,800`

**ESI (Employee State Insurance):**
```
if (Gross Salary ≤ ₹21,000) {
    ESI = 0.75% × Gross Salary
    ESI Employer = 3.25% × Gross Salary
} else {
    ESI = 0  // Not applicable
}
```

**Professional Tax:**
```
if (Monthly Gross ≤ ₹7,500)     → ₹0
if (Monthly Gross ≤ ₹10,000)    → ₹175
if (Monthly Gross > ₹10,000)    → ₹200
```

**Income Tax (TDS) - Annual Calculation:**
```
Taxable Income = (Annual Gross × 12) - ₹50,000

Slabs:
₹0 - ₹300,000        → Nil
₹300,001 - ₹600,000  → 5%
₹600,001 - ₹900,000  → 10%
₹900,001 - ₹1,200,000 → 15%
> ₹1,200,000          → 20%

Monthly TDS = Annual Tax ÷ 12
```

#### **3️⃣ Monthly Payroll Run Execution**

**Command:** HR Manager runs payroll for specific month/year

```
Input:  Company ID + Month (e.g., May 2026) + Year
Process:
  1. Fetch all active salary structures for company
  2. For each employee:
     a. Get their SalaryStructure
     b. Create PayrollRun record
     c. Calculate monthly components
     d. Mark as "CALCULATED"
  3. Return list of PayrollRun records
```

**Java Code Flow:**
```java
public List<PayrollRun> calculatePayroll(UUID companyId, Integer month, Integer year) {
    List<SalaryStructure> structures = 
        salaryRepo.findByCompanyId(companyId);
    
    for (SalaryStructure s : structures) {
        PayrollRun run = new PayrollRun();
        run.setCompanyId(companyId);
        run.setEmployeeId(s.getEmployeeId());
        run.setMonth(month);
        run.setYear(year);
        
        // Core calculation
        calculator.calculatePayrollRun(s, run, month, year);
        
        payrollRepo.save(run);
    }
    
    return payrollRepo.findByCompanyIdAndMonthAndYear(
        companyId, month, year);
}
```

#### **4️⃣ Calculation Within Payroll Run**

```java
public void calculatePayrollRun(SalaryStructure s, 
                                PayrollRun run, 
                                int month, int year) {
    // Step 1: Gross Earnings
    double grossEarnings = 
        Basic + HRA + Transport + Medical + 
        Special + Bonus + Overtime + Shift + Other;
    
    // Step 2: Deductions
    double pfEmployee = 12% × min(Basic, 15000);
    double esiEmployee = 0.75% × grossEarnings 
                        (if ≤ 21,000);
    double professionalTax = calculateProfessionalTax(gross);
    double tds = calculateTds(annualGross);
    
    // Step 3: Net Pay
    double totalDeductions = 
        pfEmployee + esiEmployee + 
        professionalTax + tds + 
        loanRecovery + advanceRecovery;
    
    double netPay = grossEarnings - totalDeductions;
    
    // Step 4: Save to database
    run.setGrossPay(grossEarnings);
    run.setPf(pfEmployee);
    run.setEsi(esiEmployee);
    run.setProfessionalTax(professionalTax);
    run.setTds(tds);
    run.setTotalDeductions(totalDeductions);
    run.setNetPay(netPay);
    run.setStatus("CALCULATED");
    
    payrollRepo.save(run);
}
```

#### **5️⃣ Lock Payroll (Finalization)**

Once calculations are verified:
- HR Manager clicks "Lock Payroll"
- Status changes from `CALCULATED` → `LOCKED`
- Prevents accidental modification
- Triggers payslip generation & notifications

---

## **2. HOW PAYSLIP IS GENERATED**

### **A. Payslip Generation Workflow**

```
Payroll Locked
    ↓
Trigger Payslip Generation
    ↓
Query PayrollRun from database
    ↓
Generate PDF/HTML document
    ↓
Store document reference
    ↓
Send Email Notification "Payslip Ready"
    ↓
Employee downloads from ESS portal
```

### **B. Payslip Document Structure**

**Example Payslip for Employee "Rahul":**

```
╔════════════════════════════════════════════════════════════════╗
║                         PAYSLIP                                ║
║                  For the month of May 2026                     ║
╠════════════════════════════════════════════════════════════════╣
║ Employee Details                    ║                          ║
║ Name: Rahul Kumar                   ║ Emp ID: EMP-001         ║
║ Department: Engineering             ║ Designation: Software   ║
║                                     ║ Engineer                 ║
╠════════════════════════════════════════════════════════════════╣
║                         EARNINGS                               ║
├─────────────────────────────────────────────────────────────── ║
║ Basic Salary                                    ₹50,000.00     ║
║ House Rent Allowance (HRA)                      ₹10,000.00     ║
║ Transport Allowance                             ₹5,000.00      ║
║ Medical Allowance                               ₹2,000.00      ║
║ Special Allowance                               ₹5,000.00      ║
║ Performance Bonus                               ₹10,000.00     ║
║ Overtime Pay                                    ₹3,000.00      ║
├─────────────────────────────────────────────────────────────── ║
║ GROSS SALARY (Total Earnings)                   ₹85,000.00     ║
╠════════════════════════════════════════════════════════════════╣
║                       DEDUCTIONS                               ║
├─────────────────────────────────────────────────────────────── ║
║ Provident Fund (PF) @ 12%                       ₹1,800.00      ║
║ ESI @ 0.75%                                     ₹637.50        ║
║ Professional Tax                                ₹200.00        ║
║ Income Tax (TDS)                                ₹2,100.00      ║
║ Loan Recovery                                   ₹500.00        ║
║ Advance Recovery                                ₹250.00        ║
├─────────────────────────────────────────────────────────────── ║
║ TOTAL DEDUCTIONS                                ₹5,487.50      ║
╠════════════════════════════════════════════════════════════════╣
║                    PAYMENT SUMMARY                             ║
├─────────────────────────────────────────────────────────────── ║
║ Gross Salary                                    ₹85,000.00     ║
║ Less: Total Deductions                          ₹5,487.50      ║
║                                                                ║
║ NET PAY (Take Home)                             ₹79,512.50     ║
╠════════════════════════════════════════════════════════════════╣
║ Payment Mode: Bank Transfer to A/c: ****4567                  ║
║ Date Generated: 2026-05-31                                     ║
╚════════════════════════════════════════════════════════════════╝
```

### **C. Data Sources for Payslip**

Each payslip pulls from:

| Field | Source | Table |
|-------|--------|-------|
| Employee Name, ID, Dept | Employee Master | `employees` |
| Basic, HRA, Allowances | Salary Structure | `salary_structures` |
| Calculated amounts | Payroll Run | `payroll_runs` |
| Period (Month/Year) | Payroll Run metadata | `payroll_runs` |

### **D. Frontend Display**

**Employee's "My Payslips" Page:**
```
YTD Summary Cards:
├─ YTD Gross (2026): ₹425,000
├─ YTD Deductions: ₹92,437.50
└─ YTD Net: ₹397,500

Payslip History Table:
┌──────────────────────────────────────────────────────────────┐
│ Month      │ Gross    │ Deductions  │ Net Pay    │ Actions    │
├──────────────────────────────────────────────────────────────┤
│ May 2026   │ ₹85,000  │ ₹5,487.50   │ ₹79,512.50 │ Download ✓ │
│ April 2026 │ ₹85,000  │ ₹5,450.00   │ ₹79,550.00 │ Download ✓ │
│ March 2026 │ ₹85,000  │ ₹5,450.00   │ ₹79,550.00 │ Download ✓ │
└──────────────────────────────────────────────────────────────┘

Actions: Download Payslip | Form 16 | Tax Computation
```

### **E. Notification Workflow**

When payroll is locked:

1. **Event Triggered:** Payroll status → `LOCKED`
2. **Notification Service** receives message
3. **Template Used:** `PAYSLIP_READY`
   ```
   Subject: Payslip for May 2026 is now available
   Body: Hi Rahul,
         Your payslip for May 2026 is now available.
         Net Pay: ₹79,512.50
         Log in to view and download your payslip.
   ```
4. **Email Sent** to employee
5. **Payslip Accessible** in ESS portal

---

## **3. SPECIAL CALCULATIONS**

### **A. FnF (Full and Final) Settlement**

Used when employee separates from company:

```java
public FnFResponse calculateFnF(UUID employeeId) {
    // Gratuity = (Last Basic × 15 × Years of Service) / 26
    // Only if yearsOfService ≥ 5 years
    
    double gratuity = 
        (lastBasic × 15 × yearsOfService) / 26;
    
    // Leave Encashment: Unused leave × Daily Rate
    double leaveEncashment = 0;
    
    // Notice Pay Buyout (if applicable)
    double noticePayBuyout = 0;
    
    // Bonus (pro-rata for years served)
    double bonusProrata = 
        (performanceBonus / 12) × yearsOfService;
    
    // Deductions
    double deductions = 
        loanRecovery + advanceRecovery;
    
    // Final Amount
    double netSettlement = 
        gratuity + leaveEncashment + 
        noticePayBuyout + bonusProrata - 
        deductions;
}
```

Example:
```
Employee: Priya
Service: 7 years
Last Basic: ₹60,000

Gratuity = (60,000 × 15 × 7) / 26 = ₹241,154
Bonus (7 months) = (10,000 / 12) × 7 = ₹5,833
Leave Encashment = ₹15,000
—————————————————————————
Total Earnings: ₹262,000
Less: Loan Recovery: ₹5,000
—————————————————————————
NET SETTLEMENT: ₹257,000
```

### **B. Statutory Compliance**

The system enforces:

| Rule | Value | Enforcement |
|------|-------|-------------|
| PF Ceiling | ₹15,000 | Capped wages |
| PF Rate | 12% + 3.67% | Auto-calculated |
| ESI Limit | ₹21,000 | Conditional |
| Professional Tax Slabs | Regional | Configured |
| Income Tax Slabs | Annual | India FY rules |

---

## **4. SYSTEM FLOW DIAGRAM**

```
┌─────────────────────────────────────────────────────────────┐
│                    PAYROLL LIFECYCLE                        │
└─────────────────────────────────────────────────────────────┘

Phase 1: CONFIGURATION
├─ HR creates Employee Master
├─ HR defines Salary Structure (Earnings/Deductions)
└─ System auto-calculates Gross & Net Salary

           ↓

Phase 2: MONTHLY PROCESSING
├─ Get all active salary structures
├─ For each employee:
│  ├─ Calculate Gross Earnings
│  ├─ Apply PF (12%)
│  ├─ Apply ESI (0.75%)
│  ├─ Apply Professional Tax
│  ├─ Apply Income Tax (TDS)
│  ├─ Apply other deductions
│  └─ Calculate Net Pay
├─ Save as PayrollRun (CALCULATED status)
└─ HR reviews calculations

           ↓

Phase 3: VALIDATION & LOCKING
├─ HR verifies totals match attendance
├─ HR corrects any errors (unlock → recalculate → lock)
├─ HR locks payroll run (LOCKED status)
└─ System prevents further changes

           ↓

Phase 4: PAYSLIP GENERATION
├─ Generate payslip document (PDF/HTML)
├─ Populate from PayrollRun data
└─ Store reference in system

           ↓

Phase 5: DISTRIBUTION
├─ Send "Payslip Ready" email notification
├─ Employee receives alert
├─ Employee logs into ESS portal
└─ Employee downloads & views payslip

           ↓

Phase 6: PAYMENT
├─ Finance transfers net pay to bank accounts
├─ Mark payroll run as PAID
└─ Archive for audit trail
```

---

## **5. KEY ENDPOINTS**

```
REST API Endpoints (Port 8085):

POST   /api/v1/payroll/structures
       Create salary structure for employee

PUT    /api/v1/payroll/structures/{id}
       Update salary structure

GET    /api/v1/payroll/runs
       Fetch payroll runs for period

POST   /api/v1/payroll/runs/calculate
       Execute monthly payroll calculation

PUT    /api/v1/payroll/runs/{id}/lock
       Lock payroll (finalize)

PUT    /api/v1/payroll/runs/{id}/unlock
       Unlock payroll (revise)

GET    /api/v1/payroll/fnf/{employeeId}
       Calculate FnF settlement
```

---

## **6. Security & Access Control**

```
Payroll endpoints require roles:
├─ POST/PUT operations     → SUPER_ADMIN, PAYROLL_MANAGER
├─ GET structures/runs     → HR_MANAGER, PAYROLL_MANAGER
└─ Employee payslips view  → EMPLOYEE (own only)

Authorization enforced via:
├─ JWT token validation
├─ Spring Security @PreAuthorize
└─ API Gateway rate limiting
```

---

## **Summary**

| Aspect | Details |
|--------|---------|
| **Frequency** | Monthly |
| **Processing** | Batch (all employees at once) |
| **Calculations** | Earnings + Deductions = Net |
| **Statutory** | PF (12%), ESI (0.75%), Prof Tax, TDS |
| **Document** | PDF/HTML payslip with breakdown |
| **Delivery** | Email notification + Portal access |
| **Audit** | All changes logged with timestamps |

The system is **fully automated**, **compliant with Indian labor law**, and **provides real-time visibility** to employees through the ESS (Employee Self Service) portal.