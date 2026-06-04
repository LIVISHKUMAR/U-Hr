import axios from 'axios';

const api = axios.create({ baseURL: '/api/v1', timeout: 30000, headers: { 'Content-Type': 'application/json' } });

api.interceptors.request.use(config => {
  const token = localStorage.getItem('uhr-token');
  if (token) config.headers.Authorization = 'Bearer ' + token;
  return config;
});

api.interceptors.response.use(r => r, error => {
  if (error.response?.status === 401) {
    localStorage.removeItem('uhr-token');
    window.location.href = '/login';
  }
  return Promise.reject(error);
});

export default api;

export const employeeApi = {
  list: (params?: any) => api.get('/employees', { params }),
  get: (id: string) => api.get('/employees/' + id),
  create: (data: any) => api.post('/employees', data),
  update: (id: string, data: any) => api.put('/employees/' + id, data),
  delete: (id: string) => api.delete('/employees/' + id),
};

export const attendanceApi = {
  list: (params?: any) => api.get('/attendance', { params }),
  checkIn: (data: any) => api.post('/attendance/check-in', data),
  checkOut: (data: any) => api.post('/attendance/check-out', data),
  shifts: () => api.get('/attendance/shifts'),
  createShift: (data: any) => api.post('/attendance/shifts', data),
  listByEmployee: (id: string) => api.get('/attendance/employee/' + id),
};

export const leaveApi = {
  types: () => api.get('/leave/types'),
  balances: (params?: any) => api.get('/leave/balances', { params }),
  list: (params?: any) => api.get('/leave/applications', { params }),
  get: (id: string) => api.get('/leave/applications/' + id),
  apply: (data: any) => api.post('/leave/applications', data),
  approve: (id: string) => api.put('/leave/applications/' + id + '/approve'),
  reject: (id: string, data: any) => api.put('/leave/applications/' + id + '/reject', data),
  cancel: (id: string) => api.put('/leave/applications/' + id + '/cancel'),
};

export const payrollApi = {
  structures: (params?: any) => api.get('/payroll/structures', { params }),
  createStructure: (data: any) => api.post('/payroll/structures', data),
  runs: (params?: any) => api.get('/payroll/runs', { params }),
  calculate: (data: any) => api.post('/payroll/runs/calculate', data),
  lock: (id: string) => api.put('/payroll/runs/' + id + '/lock'),
  unlock: (id: string) => api.put('/payroll/runs/' + id + '/unlock'),
  fnf: (employeeId: string) => api.get('/payroll/fnf/' + employeeId),
};

export const recruitmentApi = {
  requisitions: (params?: any) => api.get('/recruitment/requisitions', { params }),
  createRequisition: (data: any) => api.post('/recruitment/requisitions', data),
  candidates: (params?: any) => api.get('/recruitment/candidates', { params }),
  createCandidate: (data: any) => api.post('/recruitment/candidates', data),
  interviews: (params?: any) => api.get('/recruitment/interviews', { params }),
};

export const performanceApi = {
  cycles: (params?: any) => api.get('/performance/cycles', { params }),
  goals: (params?: any) => api.get('/performance/goals', { params }),
  createGoal: (data: any) => api.post('/performance/goals', data),
  appraisals: (params?: any) => api.get('/performance/appraisals', { params }),
  calculateAppraisal: (id: string) => api.post('/performance/appraisals/' + id + '/calculate'),
};

export const trainingApi = {
  programs: (params?: any) => api.get('/training/programs', { params }),
  nominations: (params?: any) => api.get('/training/nominations', { params }),
  courses: (params?: any) => api.get('/training/courses', { params }),
};

export const benefitsApi = {
  plans: (params?: any) => api.get('/benefits/plans', { params }),
  enrollments: (params?: any) => api.get('/benefits/enrollments', { params }),
  claims: (params?: any) => api.get('/benefits/claims', { params }),
};

export const complianceApi = {
  items: (params?: any) => api.get('/compliance/items', { params }),
  grievances: (params?: any) => api.get('/compliance/grievances', { params }),
  policies: (params?: any) => api.get('/compliance/policies', { params }),
};

export const separationApi = {
  requests: (params?: any) => api.get('/separation/requests', { params }),
  clearance: (params?: any) => api.get('/separation/clearance', { params }),
  exitInterviews: (params?: any) => api.get('/separation/exit-interviews', { params }),
};

export const analyticsApi = {
  headcount: () => api.get('/analytics/headcount'),
  turnover: (params?: any) => api.get('/analytics/turnover', { params }),
  dashboard: () => api.get('/analytics/dashboard'),
  metrics: {
    all: () => api.get('/analytics/metrics/all'),
    headcount: () => api.get('/analytics/metrics/headcount'),
    turnover: () => api.get('/analytics/metrics/turnover'),
    costPerHire: () => api.get('/analytics/metrics/cost-per-hire'),
    timeToHire: () => api.get('/analytics/metrics/time-to-hire'),
    genderPayGap: () => api.get('/analytics/metrics/gender-pay-gap'),
    absenteeism: () => api.get('/analytics/metrics/absenteeism'),
    trainingHours: () => api.get('/analytics/metrics/training-hours'),
    performanceDistribution: () => api.get('/analytics/metrics/performance-distribution'),
    engagementScore: () => api.get('/analytics/metrics/engagement-score'),
    successionReadiness: () => api.get('/analytics/metrics/succession-readiness'),
    skillsCoverage: () => api.get('/analytics/metrics/skills-coverage'),
  },
};

export const onboardingApi = {
  records: (companyId: string) => api.get('/onboarding', { params: { companyId } }),
  record: (id: string) => api.get(`/onboarding/${id}`),
  create: (data: any) => api.post('/onboarding', data),
  updateStage: (id: string, stage: string) => api.put(`/onboarding/${id}/stage`, null, { params: { stage } }),
  complete: (id: string) => api.put(`/onboarding/${id}/complete`),
  tasks: (recordId: string) => api.get(`/onboarding/${recordId}/tasks`),
  createTask: (recordId: string, data: any) => api.post(`/onboarding/${recordId}/tasks`, data),
  completeTask: (taskId: string) => api.put(`/onboarding/tasks/${taskId}/complete`),
  documents: (recordId: string) => api.get(`/onboarding/${recordId}/documents`),
  uploadDocument: (recordId: string, data: any) => api.post(`/onboarding/${recordId}/documents`, data),
  verifyDocument: (docId: string, verifiedBy: string, status: string, remarks?: string) =>
    api.put(`/onboarding/documents/${docId}/verify`, null, { params: { verifiedBy, status, remarks } }),
};

export const approvalApi = {
  submit: (data: any) => api.post('/approvals/submit', data),
  decide: (id: string, data: any) => api.post(`/approvals/${id}/decide`, data),
  pending: () => api.get('/approvals/pending'),
  myRequests: (requesterId: string) => api.get(`/approvals/requester/${requesterId}`),
  entityHistory: (entityType: string, entityId: string) => api.get(`/approvals/entity/${entityType}/${entityId}`),
  steps: (id: string) => api.get(`/approvals/${id}/steps`),
  myPendingSteps: (approverId: string) => api.get(`/approvals/approver/${approverId}/pending`),
  workflows: () => api.get('/approvals/workflows'),
  createWorkflow: (data: any) => api.post('/approvals/workflows', data),
};

export const notificationApi = {
  send: (data: any) => api.post('/notifications/send', data),
  byRecipient: (recipientId: string) => api.get(`/notifications/recipient/${recipientId}`),
  templates: () => api.get('/notifications/templates'),
  createTemplate: (data: any) => api.post('/notifications/templates', data),
};
