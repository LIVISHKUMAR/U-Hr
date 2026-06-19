import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { workflowsApi } from '../services/api';

export function useWorkflows() {
  return useQuery({ queryKey: ['workflows'], queryFn: () => workflowsApi.list().then(r => r.data) });
}
export function useActiveWorkflows() {
  return useQuery({ queryKey: ['workflows', 'active'], queryFn: () => workflowsApi.active().then(r => r.data) });
}
export function useCreateWorkflow() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => workflowsApi.create(data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflows'] }); },
  });
}
export function useUpdateWorkflow() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: any) => workflowsApi.update(id, data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflows'] }); },
  });
}
export function useDeleteWorkflow() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => workflowsApi.delete(id).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflows'] }); },
  });
}
export function useWorkflowSteps(workflowKey: string) {
  return useQuery({
    queryKey: ['workflows', workflowKey, 'steps'],
    queryFn: () => workflowsApi.listSteps(workflowKey).then(r => r.data),
    enabled: !!workflowKey,
  });
}
export function useReplaceWorkflowSteps(workflowKey: string) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => workflowsApi.replaceSteps(workflowKey, data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflows', workflowKey, 'steps'] }); qc.invalidateQueries({ queryKey: ['workflows'] }); },
  });
}
export function useSeedWorkflows() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: () => workflowsApi.seed().then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['workflows'] }); },
  });
}
