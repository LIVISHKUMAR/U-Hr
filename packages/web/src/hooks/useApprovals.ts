import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { approvalApi } from '../services/api';

export function usePendingApprovals() {
  return useQuery({ queryKey: ['approvals', 'pending'], queryFn: () => approvalApi.pending().then(r => r.data) });
}

export function useMyRequests(requesterId: string) {
  return useQuery({ queryKey: ['approvals', 'mine', requesterId], queryFn: () => approvalApi.myRequests(requesterId).then(r => r.data), enabled: !!requesterId });
}

export function useMyPendingSteps(approverId: string) {
  return useQuery({ queryKey: ['approvals', 'steps', approverId], queryFn: () => approvalApi.myPendingSteps(approverId).then(r => r.data), enabled: !!approverId });
}

export function useDecideApproval() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, decision }: { id: string; decision: { approved: boolean; comment?: string } }) =>
      approvalApi.decide(id, decision).then(r => r.data),
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['approvals'] });
    }
  });
}

export function useSubmitApproval() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => approvalApi.submit(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['approvals'] }) });
}

export function useApprovalWorkflows() {
  return useQuery({ queryKey: ['approvals', 'workflows'], queryFn: () => approvalApi.workflows().then(r => r.data) });
}

export function useCreateWorkflow() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => approvalApi.createWorkflow(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['approvals', 'workflows'] }) });
}
