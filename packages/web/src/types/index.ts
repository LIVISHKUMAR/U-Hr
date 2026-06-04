export interface Employee{id:string;employeeId:string;firstName:string;lastName:string;email:string;phone?:string;department?:string;designation?:string;dateOfJoining?:string;status:'Active'|'Inactive'|'Resigned'|'Terminated';avatar?:string;reportingManager?:string;employmentType?:string;workLocation?:string;}
export interface AttendanceRecord{id:string;employeeId:string;date:string;checkIn?:string;checkOut?:string;workHours:number;overtimeHours:number;status:'Present'|'Absent'|'Half Day'|'Leave'|'Holiday'|'WFH';lateMinutes:number;}
export interface LeaveApplication{id:string;employeeId:string;leaveType:string;startDate:string;endDate:string;days:number;reason:string;status:'Pending'|'Approved'|'Rejected';approverId?:string;}
export interface LeaveBalance{leaveType:string;total:number;taken:number;pending:number;available:number;}
export interface PayrollRecord{id:string;employeeId:string;period:string;grossSalary:number;totalDeductions:number;netPay:number;status:'Draft'|'Processed'|'Locked'|'Paid';}
export interface JobRequisition{id:string;title:string;department?:string;vacancies:number;status:'Open'|'Closed'|'Hold';postedDate:string;applicantsCount:number;}
export interface Candidate{id:string;name:string;email:string;jobTitle:string;status:'Applied'|'Screening'|'Interview'|'Offer'|'Hired'|'Rejected';source:string;}
export interface Goal{id:string;employeeId:string;title:string;kpi?:string;targetValue?:number;achievementValue?:number;status:string;dueDate?:string;}
export interface DashboardStats{totalEmployees:number;activeToday:number;pendingLeaves:number;openPositions:number;turnoverRate:number;trainingHours:number;}
export type UserRole='super_admin'|'hr_manager'|'hr_executive'|'department_manager'|'team_leader'|'employee'|'payroll_manager';
