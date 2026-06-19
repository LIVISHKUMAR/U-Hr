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

// Phase 1.5 hooks: history, comments, delegation
export function useApprovalHistory(id: string) {
  return useQuery({ queryKey: ['approvals', 'history', id], queryFn: () => approvalApi.history(id).then(r => r.data), enabled: !!id });
}

export function useApprovalComments(id: string) {
  return useQuery({ queryKey: ['approvals', 'comments', id], queryFn: () => approvalApi.comments(id).then(r => r.data), enabled: !!id });
}

export function useAddApprovalComment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: string; data: any }) => approvalApi.addComment(id, data).then(r => r.data),
    onSuccess: (_d, vars) => qc.invalidateQueries({ queryKey: ['approvals', 'comments', vars.id] }),
  });
}

export function useOpenApprovals(params?: any) {
  return useQuery({ queryKey: ['approvals', 'open', params], queryFn: () => approvalApi.open(params).then(r => r.data) });
}

export function useEntityApprovals(entityType: string, entityId: string) {
  return useQuery({
    queryKey: ['approvals', 'byEntity', entityType, entityId],
    queryFn: () => approvalApi.byEntity(entityType, entityId).then(r => r.data),
    enabled: !!entityType && !!entityId,
  });
}

export function useSeedWorkflows() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: () => approvalApi.seedWorkflows().then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['approvals', 'workflows'] }),
  });
}

// Delegations
export function useDelegations(params?: any) {
  return useQuery({ queryKey: ['approvals', 'delegations', params], queryFn: () => approvalApi.delegations(params).then(r => r.data) });
}

export function useMyDelegations(userId: string) {
  return useQuery({ queryKey: ['approvals', 'delegations', 'delegate', userId], queryFn: () => approvalApi.myDelegations(userId).then(r => r.data), enabled: !!userId });
}

export function useCreateDelegation() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => approvalApi.createDelegation(data).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['approvals', 'delegations'] }),
  });
}

export function useRevokeDelegation() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => approvalApi.revokeDelegation(id).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['approvals', 'delegations'] }),
  });
}
