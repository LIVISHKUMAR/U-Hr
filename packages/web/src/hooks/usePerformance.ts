import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { performanceApi } from '../services/api';

export function usePerformanceStats() {
  return useQuery({ queryKey: ['performance', 'stats'], queryFn: () => performanceApi.stats().then(r => r.data) });
}
export function useCycles() {
  return useQuery({ queryKey: ['performance', 'cycles'], queryFn: () => performanceApi.cycles().then(r => r.data) });
}
export function useCreateCycle() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.createCycle(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useUpdateCycle() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => performanceApi.updateCycle(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useDeleteCycle() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => performanceApi.deleteCycle(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}

export function useGoals() {
  return useQuery({ queryKey: ['performance', 'goals'], queryFn: () => performanceApi.goals().then(r => r.data) });
}
export function useGoalsByEmployee(employeeId: string) {
  return useQuery({ queryKey: ['performance', 'goals', employeeId], queryFn: () => performanceApi.goalsByEmployee(employeeId).then(r => r.data), enabled: !!employeeId });
}
export function useGoalsByCycle(cycleId: string) {
  return useQuery({ queryKey: ['performance', 'goals', cycleId], queryFn: () => performanceApi.goalsByCycle(cycleId).then(r => r.data), enabled: !!cycleId });
}
export function useCreateGoal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.createGoal(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useUpdateGoal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => performanceApi.updateGoal(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useDeleteGoal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => performanceApi.deleteGoal(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}

export function useAppraisals() {
  return useQuery({ queryKey: ['performance', 'appraisals'], queryFn: () => performanceApi.appraisals().then(r => r.data) });
}
export function useCreateAppraisal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.createAppraisal(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useUpdateAppraisal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => performanceApi.updateAppraisal(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useDeleteAppraisal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => performanceApi.deleteAppraisal(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useCalculateAppraisal() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => performanceApi.calculateAppraisal(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}

export function useFeedbackByEmployee(employeeId: string) {
  return useQuery({ queryKey: ['performance', 'feedback', employeeId], queryFn: () => performanceApi.feedbackByEmployee(employeeId).then(r => r.data), enabled: !!employeeId });
}
export function useFeedbackSummary(employeeId: string, cycleId: string) {
  return useQuery({ queryKey: ['performance', 'feedback-summary', employeeId, cycleId], queryFn: () => performanceApi.feedbackSummary(employeeId, cycleId).then(r => r.data), enabled: !!employeeId && !!cycleId });
}
export function useSubmitFeedback() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.submitFeedback(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}

export function useCompetencies(companyId: string) {
  return useQuery({ queryKey: ['performance', 'competencies', companyId], queryFn: () => performanceApi.competencies(companyId).then(r => r.data), enabled: !!companyId });
}
export function useCreateCompetency() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.createCompetency(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useDeleteCompetency() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => performanceApi.deleteCompetency(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
export function useAssessmentsByEmployee(employeeId: string) {
  return useQuery({ queryKey: ['performance', 'assessments', employeeId], queryFn: () => performanceApi.assessmentsByEmployee(employeeId).then(r => r.data), enabled: !!employeeId });
}
export function useCreateAssessment() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => performanceApi.createAssessment(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['performance'] }) });
}
