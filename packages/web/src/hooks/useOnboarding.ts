import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { onboardingApi } from '../services/api';

export function useOnboardingRecords(companyId: string) {
  return useQuery({ queryKey: ['onboarding', 'records', companyId], queryFn: () => onboardingApi.records(companyId).then(r => r.data), enabled: !!companyId });
}
export function useOnboardingRecord(id: string) {
  return useQuery({ queryKey: ['onboarding', 'record', id], queryFn: () => onboardingApi.record(id).then(r => r.data), enabled: !!id });
}
export function useCreateOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => onboardingApi.create(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useUpdateOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => onboardingApi.update(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useUpdateOnboardingStage() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, stage }: any) => onboardingApi.updateStage(id, stage).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useCompleteOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => onboardingApi.complete(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useDeleteOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => onboardingApi.delete(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useOnboardingStats(companyId: string) {
  return useQuery({ queryKey: ['onboarding', 'stats', companyId], queryFn: () => onboardingApi.stats(companyId).then(r => r.data), enabled: !!companyId });
}

export function useOnboardingTasks(recordId: string) {
  return useQuery({ queryKey: ['onboarding', 'tasks', recordId], queryFn: () => onboardingApi.tasks(recordId).then(r => r.data), enabled: !!recordId });
}
export function useCreateOnboardingTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ recordId, data }: any) => onboardingApi.createTask(recordId, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useUpdateOnboardingTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ taskId, data }: any) => onboardingApi.updateTask(taskId, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useCompleteOnboardingTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (taskId: string) => onboardingApi.completeTask(taskId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useDeleteOnboardingTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (taskId: string) => onboardingApi.deleteTask(taskId), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useChecklistProgress(recordId: string) {
  return useQuery({ queryKey: ['onboarding', 'checklist', recordId], queryFn: () => onboardingApi.checklist(recordId).then(r => r.data), enabled: !!recordId });
}

export function useOnboardingDocuments(recordId: string) {
  return useQuery({ queryKey: ['onboarding', 'documents', recordId], queryFn: () => onboardingApi.documents(recordId).then(r => r.data), enabled: !!recordId });
}
export function useUploadOnboardingDocument() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ recordId, data }: any) => onboardingApi.uploadDocument(recordId, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useVerifyOnboardingDocument() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ docId, verifiedBy, status, remarks }: any) => onboardingApi.verifyDocument(docId, verifiedBy, status, remarks).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useOnboardingTemplates(companyId: string) {
  return useQuery({ queryKey: ['onboarding', 'templates', companyId], queryFn: () => onboardingApi.templates(companyId).then(r => r.data), enabled: !!companyId });
}
export function useOnboardingTemplatesByStage(companyId: string, stage: string) {
  return useQuery({ queryKey: ['onboarding', 'templates', companyId, stage], queryFn: () => onboardingApi.templatesByStage(companyId, stage).then(r => r.data), enabled: !!companyId && !!stage });
}
export function useCreateOnboardingTemplate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => onboardingApi.createTemplate(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useUpdateOnboardingTemplate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => onboardingApi.updateTemplate(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
export function useDeleteOnboardingTemplate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => onboardingApi.deleteTemplate(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
