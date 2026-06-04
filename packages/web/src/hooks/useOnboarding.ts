import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { onboardingApi } from '../services/api';

export function useOnboardingRecords(companyId: string) {
  return useQuery({ queryKey: ['onboarding', companyId], queryFn: () => onboardingApi.records(companyId).then(r => r.data), enabled: !!companyId });
}

export function useOnboardingRecord(id: string) {
  return useQuery({ queryKey: ['onboarding', 'record', id], queryFn: () => onboardingApi.record(id).then(r => r.data), enabled: !!id });
}

export function useOnboardingTasks(recordId: string) {
  return useQuery({ queryKey: ['onboarding', 'tasks', recordId], queryFn: () => onboardingApi.tasks(recordId).then(r => r.data), enabled: !!recordId });
}

export function useOnboardingDocuments(recordId: string) {
  return useQuery({ queryKey: ['onboarding', 'documents', recordId], queryFn: () => onboardingApi.documents(recordId).then(r => r.data), enabled: !!recordId });
}

export function useCreateOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => onboardingApi.create(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useUpdateStage() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, stage }: { id: string; stage: string }) => onboardingApi.updateStage(id, stage).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useCompleteOnboarding() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => onboardingApi.complete(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useCompleteTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (taskId: string) => onboardingApi.completeTask(taskId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useCreateTask() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ recordId, data }: { recordId: string; data: any }) => onboardingApi.createTask(recordId, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}

export function useVerifyDocument() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ docId, verifiedBy, status, remarks }: { docId: string; verifiedBy: string; status: string; remarks?: string }) => onboardingApi.verifyDocument(docId, verifiedBy, status, remarks).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['onboarding'] }) });
}
