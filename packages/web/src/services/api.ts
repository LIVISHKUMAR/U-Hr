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
  // Phase 1.4: regularizations + reports
  regularizations: (params?: any) => api.get('/attendance/regularizations', { params }),
  myRegularizations: (employeeId: string) => api.get('/attendance/regularizations/employee/' + employeeId),
  createRegularization: (data: any) => api.post('/attendance/regularizations', data),
  approveRegularization: (id: string, data: any) => api.put('/attendance/regularizations/' + id + '/approve', data),
  rejectRegularization: (id: string, data: any) => api.put('/attendance/regularizations/' + id + '/reject', data),
  reports: {
    employee: (employeeId: string, params?: any) => api.get('/attendance/reports/employee/' + employeeId, { params }),
    late: (params?: any) => api.get('/attendance/reports/late', { params }),
  },
  // Phase 2.2: rules engine
  rules: {
    shifts:        () => api.get('/attendance/rules/shifts'),
    createShift:   (data: any) => api.post('/attendance/rules/shifts', data),
    updateShift:   (id: string, data: any) => api.put('/attendance/rules/shifts/' + id, data),
    deleteShift:   (id: string) => api.delete('/attendance/rules/shifts/' + id),
    shiftAssignments: (employeeId: string) => api.get('/attendance/rules/shift-assignments/employee/' + employeeId),
    assignShift:   (data: any) => api.post('/attendance/rules/shift-assignments', data),
    revokeAssignment: (id: string) => api.delete('/attendance/rules/shift-assignments/' + id),
    overtime:      () => api.get('/attendance/rules/overtime'),
    createOvertime: (data: any) => api.post('/attendance/rules/overtime', data),
    updateOvertime: (id: string, data: any) => api.put('/attendance/rules/overtime/' + id, data),
    deleteOvertime: (id: string) => api.delete('/attendance/rules/overtime/' + id),
    latePolicies:  () => api.get('/attendance/rules/late-policies'),
    createLatePolicy: (data: any) => api.post('/attendance/rules/late-policies', data),
    updateLatePolicy: (id: string, data: any) => api.put('/attendance/rules/late-policies/' + id, data),
    deleteLatePolicy: (id: string) => api.delete('/attendance/rules/late-policies/' + id),
    previewLate:   (data: any) => api.post('/attendance/rules/preview-late', data),
  },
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
  // Phase 1.4: balances summary, policies, holidays
  balancesSummary: (employeeId: string, year?: number) => api.get('/leave/balances/summary', { params: { employeeId, year } }),
  holidays: (params?: any) => api.get('/leave/holidays', { params }),
  holidayCalendars: () => api.get('/leave/holidays/calendars'),
  policies: (params?: any) => api.get('/leave/policies', { params }),
  policyAssignments: (employeeId: string) => api.get('/leave/policy-assignments/employee/' + employeeId),
  accrual: (employeeId: string) => api.get('/leave/accrual/' + employeeId),
  evaluate: (data: any) => api.post('/leave/evaluate', data),
  reports: {
    summary: (params?: any) => api.get('/leave/reports/summary', { params }),
  },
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
  stats: () => api.get('/performance/stats'),
  cycles: () => api.get('/performance/cycles'),
  cycle: (id: string) => api.get(`/performance/cycles/${id}`),
  createCycle: (data: any) => api.post('/performance/cycles', data),
  updateCycle: (id: string, data: any) => api.put(`/performance/cycles/${id}`, data),
  deleteCycle: (id: string) => api.delete(`/performance/cycles/${id}`),
  goals: () => api.get('/performance/goals'),
  goalsByEmployee: (employeeId: string) => api.get(`/performance/goals/employee/${employeeId}`),
  goalsByCycle: (cycleId: string) => api.get(`/performance/goals/cycle/${cycleId}`),
  goal: (id: string) => api.get(`/performance/goals/${id}`),
  createGoal: (data: any) => api.post('/performance/goals', data),
  updateGoal: (id: string, data: any) => api.put(`/performance/goals/${id}`, data),
  deleteGoal: (id: string) => api.delete(`/performance/goals/${id}`),
  appraisals: () => api.get('/performance/appraisals'),
  appraisalsByEmployee: (employeeId: string) => api.get(`/performance/appraisals/employee/${employeeId}`),
  appraisalsByCycle: (cycleId: string) => api.get(`/performance/appraisals/cycle/${cycleId}`),
  appraisal: (id: string) => api.get(`/performance/appraisals/${id}`),
  createAppraisal: (data: any) => api.post('/performance/appraisals', data),
  updateAppraisal: (id: string, data: any) => api.put(`/performance/appraisals/${id}`, data),
  deleteAppraisal: (id: string) => api.delete(`/performance/appraisals/${id}`),
  calculateAppraisal: (id: string) => api.post(`/performance/appraisals/${id}/calculate`),
  feedbackByEmployee: (employeeId: string) => api.get(`/performance/feedback/employee/${employeeId}`),
  feedbackByAppraisal: (appraisalId: string) => api.get(`/performance/feedback/appraisal/${appraisalId}`),
  feedbackSummary: (employeeId: string, cycleId: string) => api.get('/performance/feedback/summary', { params: { employeeId, cycleId } }),
  submitFeedback: (data: any) => api.post('/performance/feedback', data),
  deleteFeedback: (id: string) => api.delete(`/performance/feedback/${id}`),
  competencies: (companyId: string) => api.get('/performance/competencies', { params: { companyId } }),
  createCompetency: (data: any) => api.post('/performance/competencies', data),
  updateCompetency: (id: string, data: any) => api.put(`/performance/competencies/${id}`, data),
  deleteCompetency: (id: string) => api.delete(`/performance/competencies/${id}`),
  assessmentsByEmployee: (employeeId: string) => api.get(`/performance/assessments/employee/${employeeId}`),
  createAssessment: (data: any) => api.post('/performance/assessments', data),
  updateAssessment: (id: string, data: any) => api.put(`/performance/assessments/${id}`, data),
  deleteAssessment: (id: string) => api.delete(`/performance/assessments/${id}`),
};

export const trainingApi = {
  stats: (companyId: string) => api.get('/training/stats', { params: { companyId } }),
  programs: () => api.get('/training/programs'),
  program: (id: string) => api.get(`/training/programs/${id}`),
  createProgram: (data: any) => api.post('/training/programs', data),
  updateProgram: (id: string, data: any) => api.put(`/training/programs/${id}`, data),
  deleteProgram: (id: string) => api.delete(`/training/programs/${id}`),
  programsByCompany: (companyId: string) => api.get(`/training/programs/company/${companyId}`),
  nominations: () => api.get('/training/nominations'),
  nomination: (id: string) => api.get(`/training/nominations/${id}`),
  createNomination: (data: any) => api.post('/training/nominations', data),
  approveNomination: (id: string) => api.put(`/training/nominations/${id}/approve`),
  completeNomination: (id: string, score?: number, certUrl?: string) =>
    api.put(`/training/nominations/${id}/complete`, null, { params: { score, certificateUrl: certUrl } }),
  dropNomination: (id: string) => api.put(`/training/nominations/${id}/drop`),
  nominationsByProgram: (programId: string) => api.get(`/training/nominations/program/${programId}`),
  nominationsByEmployee: (employeeId: string) => api.get(`/training/nominations/employee/${employeeId}`),
  nominationsSummary: (companyId: string) => api.get('/training/nominations/summary', { params: { companyId } }),
  courses: () => api.get('/training/courses'),
  course: (id: string) => api.get(`/training/courses/${id}`),
  createCourse: (data: any) => api.post('/training/courses', data),
  updateCourse: (id: string, data: any) => api.put(`/training/courses/${id}`, data),
  deleteCourse: (id: string) => api.delete(`/training/courses/${id}`),
  coursesByCompany: (companyId: string) => api.get(`/training/courses/company/${companyId}`),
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
  requests: (companyId: string) => api.get('/separation/requests', { params: { companyId } }),
  request: (id: string) => api.get(`/separation/requests/${id}`),
  create: (data: any) => api.post('/separation/requests', data),
  update: (id: string, data: any) => api.put(`/separation/requests/${id}`, data),
  updateStatus: (id: string, status: string) => api.put(`/separation/requests/${id}/status`, { status }),
  delete: (id: string) => api.delete(`/separation/requests/${id}`),
  stats: (companyId: string) => api.get('/separation/stats', { params: { companyId } }),
  clearance: (separationId: string) => api.get('/separation/clearance', { params: { separationId } }),
  addClearance: (data: any) => api.post('/separation/clearance', data),
  updateClearance: (itemId: string, data: any) => api.put(`/separation/clearance/${itemId}`, data),
  completeClearance: (itemId: string, userId: string) => api.put(`/separation/clearance/${itemId}/complete`, { userId }),
  deleteClearance: (itemId: string) => api.delete(`/separation/clearance/${itemId}`),
  exitInterviews: (separationId: string) => api.get('/separation/exit-interviews', { params: { separationId } }),
  conductExitInterview: (data: any) => api.post('/separation/exit-interviews', data),
  fnf: (separationId: string) => api.get(`/separation/fnf/${separationId}`),
  calculateFnf: (separationId: string) => api.post(`/separation/fnf/${separationId}/calculate`),
  approveFnf: (fnfId: string) => api.put(`/separation/fnf/${fnfId}/approve`),
  payFnf: (fnfId: string) => api.put(`/separation/fnf/${fnfId}/pay`),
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
  update: (id: string, data: any) => api.put(`/onboarding/${id}`, data),
  updateStage: (id: string, stage: string) => api.put(`/onboarding/${id}/stage`, null, { params: { stage } }),
  complete: (id: string) => api.put(`/onboarding/${id}/complete`),
  delete: (id: string) => api.delete(`/onboarding/${id}`),
  stats: (companyId: string) => api.get('/onboarding/stats', { params: { companyId } }),
  tasks: (recordId: string) => api.get(`/onboarding/${recordId}/tasks`),
  createTask: (recordId: string, data: any) => api.post(`/onboarding/${recordId}/tasks`, data),
  updateTask: (taskId: string, data: any) => api.put(`/onboarding/tasks/${taskId}`, data),
  completeTask: (taskId: string) => api.put(`/onboarding/tasks/${taskId}/complete`),
  deleteTask: (taskId: string) => api.delete(`/onboarding/tasks/${taskId}`),
  checklist: (recordId: string) => api.get(`/onboarding/${recordId}/checklist`),
  documents: (recordId: string) => api.get(`/onboarding/${recordId}/documents`),
  uploadDocument: (recordId: string, data: any) => api.post(`/onboarding/${recordId}/documents`, data),
  verifyDocument: (docId: string, verifiedBy: string, status: string, remarks?: string) =>
    api.put(`/onboarding/documents/${docId}/verify`, null, { params: { verifiedBy, status, remarks } }),
  templates: (companyId: string) => api.get('/onboarding/templates', { params: { companyId } }),
  templatesByStage: (companyId: string, stage: string) =>
    api.get('/onboarding/templates/by-stage', { params: { companyId, stage } }),
  createTemplate: (data: any) => api.post('/onboarding/templates', data),
  updateTemplate: (id: string, data: any) => api.put(`/onboarding/templates/${id}`, data),
  deleteTemplate: (id: string) => api.delete(`/onboarding/templates/${id}`),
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
  // Phase 1.5: history, comments, delegation, escalation
  history: (id: string) => api.get(`/approvals/${id}/history`),
  comments: (stepId: string) => api.get(`/approvals/steps/${stepId}/comments`),
  addComment: (stepId: string, data: any) => api.post(`/approvals/steps/${stepId}/comments`, data),
  open: (params?: any) => api.get('/approvals/open', { params }),
  byEntity: (entityType: string, entityId: string) => api.get(`/approvals/entity/${entityType}/${entityId}`),
  seedWorkflows: () => api.post('/approvals/workflows/seed'),
  // Delegations
  delegations: () => api.get('/approvals/delegations'),
  createDelegation: (data: any) => api.post('/approvals/delegations', data),
  revokeDelegation: (id: string) => api.put(`/approvals/delegations/${id}/revoke`),
  myDelegations: (userId: string) => api.get('/approvals/delegations/mine', { params: { delegatorId: userId } }),
};

export const notificationApi = {
  send: (data: any) => api.post('/notifications/send', data),
  byRecipient: (recipientId: string) => api.get(`/notifications/recipient/${recipientId}`),
  templates: () => api.get('/notifications/templates'),
  createTemplate: (data: any) => api.post('/notifications/templates', data),
  // Phase 1.6: in-app notifications
  inApp: {
    list: (userId: string) => api.get('/notifications/in-app/recipient/' + userId),
    unread: (userId: string) => api.get('/notifications/in-app/recipient/' + userId + '/unread'),
    unreadCount: (userId: string) => api.get('/notifications/in-app/recipient/' + userId + '/unread-count'),
    markRead: (id: string) => api.put('/notifications/in-app/' + id + '/read'),
    markAllRead: (userId: string) => api.put('/notifications/in-app/recipient/' + userId + '/read-all'),
    delete: (id: string) => api.delete('/notifications/in-app/' + id),
  },
};

// Phase 1.6: analytics reports
export const reportsApi = {
  definitions: () => api.get('/reports/definitions'),
  employees: (params?: any) => api.get('/reports/employees', { params }),
  leave: (params?: any) => api.get('/reports/leave', { params }),
  attendance: (params?: any) => api.get('/reports/attendance', { params }),
  audit: (params?: any) => api.get('/reports/audit', { params }),
  summary: () => api.get('/reports/summary'),
};

// Phase 2.3: document module
export const documentsApi = {
  list: (params?: any) => api.get('/documents', { params }),
  byOwner: (ownerEmployeeId: string) => api.get('/documents/owner/' + ownerEmployeeId),
  get: (id: string) => api.get('/documents/' + id),
  create: (data: any) => api.post('/documents', data),
  update: (id: string, data: any) => api.put('/documents/' + id, data),
  archive: (id: string) => api.post('/documents/' + id + '/archive'),
  delete: (id: string) => api.delete('/documents/' + id),
  versions: (id: string) => api.get('/documents/' + id + '/versions'),
  addVersion: (id: string, data: any) => api.post('/documents/' + id + '/versions', data),
  access: {
    list: (id: string) => api.get('/documents/' + id + '/access'),
    forUser: (employeeId: string) => api.get('/documents/access/user/' + employeeId),
    grant: (id: string, data: any) => api.post('/documents/' + id + '/access', data),
    revoke: (id: string, employeeId: string) => api.delete('/documents/' + id + '/access/' + employeeId),
  },
  audit: (id: string) => api.get('/documents/' + id + '/audit'),
  expiring: (days = 30) => api.get('/documents/expiring', { params: { days } }),
  download: (id: string) => api.get('/documents/' + id + '/download'),
};

// Phase 2.4: workflow templates configurator
export const workflowsApi = {
  list:      () => api.get('/approvals/workflows'),
  active:    () => api.get('/approvals/workflows/active'),
  get:       (id: string) => api.get('/approvals/workflows/' + id),
  create:    (data: any) => api.post('/approvals/workflows', data),
  update:    (id: string, data: any) => api.put('/approvals/workflows/' + id, data),
  delete:    (id: string) => api.delete('/approvals/workflows/' + id),
  listSteps: (workflowKey: string) => api.get('/approvals/workflows/' + workflowKey + '/steps'),
  replaceSteps: (workflowKey: string, data: any) => api.put('/approvals/workflows/' + workflowKey + '/steps', data),
  seed:      () => api.post('/approvals/seed', {}),
};

// Phase 3.1: Recruitment module
export const recruitmentApi = {
  requisitions: (params?: any) => api.get('/recruitment/requisitions', { params }),
  getRequisition: (id: string) => api.get('/recruitment/requisitions/' + id),
  createRequisition: (data: any) => api.post('/recruitment/requisitions', data),
  updateRequisition: (id: string, data: any) => api.put('/recruitment/requisitions/' + id, data),
  deleteRequisition: (id: string) => api.delete('/recruitment/requisitions/' + id),

  candidates: () => api.get('/recruitment/candidates'),
  candidatesByReq: (reqId: string) => api.get('/recruitment/candidates/requisition/' + reqId),
  getCandidate: (id: string) => api.get('/recruitment/candidates/' + id),
  createCandidate: (data: any) => api.post('/recruitment/candidates', data),
  updateCandidate: (id: string, data: any) => api.put('/recruitment/candidates/' + id, data),
  deleteCandidate: (id: string) => api.delete('/recruitment/candidates/' + id),

  interviews: () => api.get('/recruitment/interviews'),
  interviewsByCandidate: (candidateId: string) => api.get('/recruitment/interviews/candidate/' + candidateId),
  createInterview: (data: any) => api.post('/recruitment/interviews', data),
  updateInterview: (id: string, data: any) => api.put('/recruitment/interviews/' + id, data),

  postings: (params?: any) => api.get('/recruitment/postings', { params }),
  createPosting: (data: any) => api.post('/recruitment/postings', data),
  updatePosting: (id: string, data: any) => api.put('/recruitment/postings/' + id, data),
  publishPosting: (id: string) => api.post('/recruitment/postings/' + id + '/publish'),
  closePosting: (id: string) => api.post('/recruitment/postings/' + id + '/close'),

  pipelineByCandidate: (candidateId: string) => api.get('/recruitment/pipeline/candidate/' + candidateId),
  pipelineByReq: (reqId: string) => api.get('/recruitment/pipeline/requisition/' + reqId),
  pipelineStats: (reqId: string) => api.get('/recruitment/pipeline/requisition/' + reqId + '/stats'),
  enterStage: (candidateId: string, reqId: string, stage: string) => api.post('/recruitment/pipeline/candidate/' + candidateId + '/requisition/' + reqId + '/enter/' + stage),
  rejectStage: (candidateId: string, reqId: string, stage: string, feedback?: string) => api.post('/recruitment/pipeline/candidate/' + candidateId + '/requisition/' + reqId + '/reject/' + stage, { feedback }),

  offers: (params?: any) => api.get('/recruitment/offers', { params }),
  createOffer: (data: any) => api.post('/recruitment/offers', data),
  sendOffer: (id: string) => api.post('/recruitment/offers/' + id + '/send'),
  acceptOffer: (id: string) => api.post('/recruitment/offers/' + id + '/accept'),
  rejectOffer: (id: string) => api.post('/recruitment/offers/' + id + '/reject'),
};

// Phase 3.7: Integration module
export const integrationApi = {
  webhooks: {
    list: (companyId: string) => api.get('/integrations/webhooks', { params: { companyId } }),
    get: (id: string) => api.get('/integrations/webhooks/' + id),
    create: (data: any) => api.post('/integrations/webhooks', data),
    update: (id: string, data: any) => api.put('/integrations/webhooks/' + id, data),
    delete: (id: string) => api.delete('/integrations/webhooks/' + id),
    events: (subscriptionId: string) => api.get('/integrations/webhooks/' + subscriptionId + '/events'),
    dispatch: (subscriptionId: string, eventType: string, payload: string) =>
      api.post('/integrations/webhooks/' + subscriptionId + '/dispatch', payload, { params: { eventType } }),
    retry: (eventId: string) => api.post('/integrations/webhooks/events/' + eventId + '/retry'),
  },
  apiKeys: {
    list: (companyId: string) => api.get('/integrations/api-keys', { params: { companyId } }),
    get: (id: string) => api.get('/integrations/api-keys/' + id),
    create: (data: any) => api.post('/integrations/api-keys', data),
    revoke: (id: string) => api.delete('/integrations/api-keys/' + id),
    validate: (key: string) => api.post('/integrations/api-keys/validate', { key }),
  },
  erp: {
    export: (companyId: string, format = 'json') => api.get('/integrations/erp/export', { params: { companyId, format } }),
  },
  payroll: {
    exportCsv: (companyId: string, month: number, year: number) =>
      api.get('/integrations/payroll/export-csv', { params: { companyId, month, year } }),
  },
};

// Phase 3.8: SSO / MFA
export const ssoMfaApi = {
  sso: {
    listProviders: (companyId: string) => api.get('/auth/sso/providers', { params: { companyId } }),
    getProvider: (id: string) => api.get('/auth/sso/providers/' + id),
    createProvider: (data: any) => api.post('/auth/sso/providers', data),
    updateProvider: (id: string, data: any) => api.put('/auth/sso/providers/' + id, data),
    deleteProvider: (id: string) => api.delete('/auth/sso/providers/' + id),
    resolveByEmail: (email: string) => api.get('/auth/sso/resolve', { params: { email } }),
  },
  mfa: {
    status: (userId: string) => api.get('/auth/sso/mfa/status', { params: { userId } }),
    enable: (userId: string, type = 'TOTP') => api.post('/auth/sso/mfa/enable', null, { params: { userId, type } }),
    verify: (userId: string, code: string) => api.post('/auth/sso/mfa/verify', { code }, { params: { userId } }),
    disable: (userId: string) => api.post('/auth/sso/mfa/disable', null, { params: { userId } }),
    validate: (userId: string, code: string) => api.post('/auth/sso/mfa/validate', { code }, { params: { userId } }),
    totpUri: (userId: string) => api.get('/auth/sso/mfa/totp-uri', { params: { userId } }),
  },
};

// Phase 3.10: Advanced Reporting
export const advancedReportingApi = {
  templates: {
    list: (companyId: string) => api.get('/reports/templates', { params: { companyId } }),
    get: (id: string) => api.get('/reports/templates/' + id),
    create: (data: any) => api.post('/reports/templates', data),
    update: (id: string, data: any) => api.put('/reports/templates/' + id, data),
    delete: (id: string) => api.delete('/reports/templates/' + id),
    run: (id: string, companyId: string, format = 'CSV') =>
      api.post('/reports/templates/' + id + '/run', null, { params: { companyId, format } }),
    runs: (id: string) => api.get('/reports/templates/' + id + '/runs'),
  },
  export: {
    csv: (companyId: string, dataSource: string, filters?: string, columns?: string) =>
      api.get('/reports/export/csv', { params: { companyId, dataSource, filters, columns } }),
    pdf: (companyId: string, dataSource: string, filters?: string, columns?: string) =>
      api.get('/reports/export/pdf', { params: { companyId, dataSource, filters, columns } }),
  },
  scheduled: {
    list: (companyId: string) => api.get('/reports/scheduled', { params: { companyId } }),
    get: (id: string) => api.get('/reports/scheduled/' + id),
    create: (data: any) => api.post('/reports/scheduled', data),
    update: (id: string, data: any) => api.put('/reports/scheduled/' + id, data),
    delete: (id: string) => api.delete('/reports/scheduled/' + id),
  },
  runs: {
    list: (companyId: string) => api.get('/reports/runs', { params: { companyId } }),
  },
};

// Phase 4: Succession Planning
export const successionApi = {
  listPlans: () => api.get('/api/v1/succession/plans'),
  getPlan: (id: string) => api.get(`/api/v1/succession/plans/${id}`),
  createPlan: (data: any) => api.post('/api/v1/succession/plans', data),
  updatePlan: (id: string, data: any) => api.put(`/api/v1/succession/plans/${id}`, data),
  deletePlan: (id: string) => api.delete(`/api/v1/succession/plans/${id}`),
  listCandidates: (planId: string) => api.get(`/api/v1/succession/plans/${planId}/candidates`),
  addCandidate: (planId: string, data: any) => api.post(`/api/v1/succession/plans/${planId}/candidates`, data),
  updateCandidate: (planId: string, candidateId: string, data: any) => api.put(`/api/v1/succession/plans/${planId}/candidates/${candidateId}`, data),
  removeCandidate: (planId: string, candidateId: string) => api.delete(`/api/v1/succession/plans/${planId}/candidates/${candidateId}`),
  listReviews: (planId: string) => api.get(`/api/v1/succession/plans/${planId}/reviews`),
  addReview: (planId: string, data: any) => api.post(`/api/v1/succession/plans/${planId}/reviews`, data),
};

// Phase 4: Employee Engagement
export const engagementApi = {
  listSurveys: () => api.get('/api/v1/engagement/surveys'),
  getSurvey: (id: string) => api.get(`/api/v1/engagement/surveys/${id}`),
  createSurvey: (data: any) => api.post('/api/v1/engagement/surveys', data),
  updateSurvey: (id: string, data: any) => api.put(`/api/v1/engagement/surveys/${id}`, data),
  deleteSurvey: (id: string) => api.delete(`/api/v1/engagement/surveys/${id}`),
  activateSurvey: (id: string) => api.post(`/api/v1/engagement/surveys/${id}/activate`),
  closeSurvey: (id: string) => api.post(`/api/v1/engagement/surveys/${id}/close`),
  getResults: (id: string) => api.get(`/api/v1/engagement/surveys/${id}/results`),
  listQuestions: (surveyId: string) => api.get(`/api/v1/engagement/surveys/${surveyId}/questions`),
  addQuestion: (surveyId: string, data: any) => api.post(`/api/v1/engagement/surveys/${surveyId}/questions`, data),
  submitResponse: (surveyId: string, data: any) => api.post(`/api/v1/engagement/surveys/${surveyId}/responses`, data),
};

// Phase 4: Data Retention
export const retentionApi = {
  listPolicies: () => api.get('/api/v1/admin/retention/policies'),
  createPolicy: (data: any) => api.post('/api/v1/admin/retention/policies', data),
  updatePolicy: (id: string, data: any) => api.put(`/api/v1/admin/retention/policies/${id}`, data),
  deletePolicy: (id: string) => api.delete(`/api/v1/admin/retention/policies/${id}`),
  triggerPurge: () => api.post('/api/v1/admin/retention/purge'),
  listLogs: () => api.get('/api/v1/admin/retention/logs'),
};

// Phase 4: AI Recommendations
export const aiRecommendationsApi = {
  listRules: () => api.get('/api/v1/ai/recommendations/rules'),
  createRule: (data: any) => api.post('/api/v1/ai/recommendations/rules', data),
  updateRule: (id: string, data: any) => api.put(`/api/v1/ai/recommendations/rules/${id}`, data),
  deleteRule: (id: string) => api.delete(`/api/v1/ai/recommendations/rules/${id}`),
  evaluate: () => api.post('/api/v1/ai/recommendations/evaluate'),
  listRecommendations: (employeeId?: string) => api.get('/api/v1/ai/recommendations', { params: { employeeId } }),
  acknowledge: (id: string) => api.post(`/api/v1/ai/recommendations/${id}/acknowledge`),
  dismiss: (id: string) => api.post(`/api/v1/ai/recommendations/${id}/dismiss`),
};

// Phase 5: Expense Claims
export const expenseClaimApi = {
  list: (params: { employeeId?: string; managerId?: string; companyId?: string; status?: string }) =>
    api.get('/api/v1/expense-claims', { params }),
  get: (id: string) => api.get(`/api/v1/expense-claims/${id}`),
  create: (data: any) => api.post('/api/v1/expense-claims', data),
  update: (id: string, data: any) => api.put(`/api/v1/expense-claims/${id}`, data),
  submit: (id: string) => api.post(`/api/v1/expense-claims/${id}/submit`),
  managerApprove: (id: string, managerId: string, comments?: string) =>
    api.post(`/api/v1/expense-claims/${id}/manager-approve?managerId=${managerId}`, { comments }),
  financeApprove: (id: string, financeId: string, comments?: string) =>
    api.post(`/api/v1/expense-claims/${id}/finance-approve?financeId=${financeId}`, { comments }),
  reimburse: (id: string, reference: string) =>
    api.post(`/api/v1/expense-claims/${id}/reimburse`, { reference }),
  reject: (id: string, userId: string, comments?: string) =>
    api.post(`/api/v1/expense-claims/${id}/reject?userId=${userId}`, { comments }),
  delete: (id: string) => api.delete(`/api/v1/expense-claims/${id}`),
  listAttachments: (id: string) => api.get(`/api/v1/expense-claims/${id}/attachments`),
  addAttachment: (id: string, data: any) => api.post(`/api/v1/expense-claims/${id}/attachments`, data),
  removeAttachment: (attId: string) => api.delete(`/api/v1/expense-claims/attachments/${attId}`),
};

// Phase 4: Multi-Country Payroll
export const countryPayrollApi = {
  listProfiles: () => api.get('/api/v1/payroll/countries'),
  getProfile: (code: string) => api.get(`/api/v1/payroll/countries/${code}`),
  createProfile: (data: any) => api.post('/api/v1/payroll/countries', data),
  updateProfile: (code: string, data: any) => api.put(`/api/v1/payroll/countries/${code}`, data),
  listTaxRules: (code: string, year?: number) => api.get(`/api/v1/payroll/countries/${code}/tax-rules`, { params: { year } }),
  createTaxRule: (code: string, data: any) => api.post(`/api/v1/payroll/countries/${code}/tax-rules`, data),
  listContributions: (code: string, year?: number) => api.get(`/api/v1/payroll/countries/${code}/contributions`, { params: { year } }),
  createContribution: (code: string, data: any) => api.post(`/api/v1/payroll/countries/${code}/contributions`, data),
  listHolidays: (code: string, year?: number) => api.get(`/api/v1/payroll/countries/${code}/holidays`, { params: { year } }),
  createHoliday: (code: string, data: any) => api.post(`/api/v1/payroll/countries/${code}/holidays`, data),
};

// Phase 5: Training Nomination Workflow
export const trainingNominationApi = {
  list: (params: { employeeId?: string; programId?: string; managerId?: string }) =>
    api.get('/api/v1/training/nominations', { params }),
  get: (id: string) => api.get(`/api/v1/training/nominations/${id}`),
  create: (data: any) => api.post('/api/v1/training/nominations', data),
  managerApprove: (id: string, managerId: string, comments?: string) =>
    api.post(`/api/v1/training/nominations/${id}/manager-approve?managerId=${managerId}`, { comments }),
  lndApprove: (id: string, lndId: string, comments?: string) =>
    api.post(`/api/v1/training/nominations/${id}/lnd-approve?lndId=${lndId}`, { comments }),
  enroll: (id: string) => api.post(`/api/v1/training/nominations/${id}/enroll`),
  complete: (id: string, score?: number, certificateUrl?: string) =>
    api.post(`/api/v1/training/nominations/${id}/complete`, { score, certificateUrl }),
  reject: (id: string, comments?: string) =>
    api.post(`/api/v1/training/nominations/${id}/reject`, { comments }),
  cancel: (id: string) => api.post(`/api/v1/training/nominations/${id}/cancel`),
  delete: (id: string) => api.delete(`/api/v1/training/nominations/${id}`),
};
