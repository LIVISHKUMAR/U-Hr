import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { leaveApi } from '../services/api';

export function useLeaveTypes() {
  return useQuery({ queryKey: ['leaveTypes'], queryFn: () => leaveApi.types().then(r => r.data) });
}

export function useLeaveBalances(employeeId?: string) {
  return useQuery({ queryKey: ['leaveBalances', employeeId], queryFn: () => leaveApi.balances(employeeId ? { employeeId } : undefined).then(r => r.data) });
}

export function useLeaveApplications(params?: any) {
  return useQuery({ queryKey: ['leaveApplications', params], queryFn: () => leaveApi.list(params).then(r => r.data) });
}

export function useMyLeaves(employeeId: string) {
  return useQuery({ queryKey: ['leaveApplications', 'mine', employeeId], queryFn: () => leaveApi.list({ employeeId }).then(r => r.data), enabled: !!employeeId });
}

export function useLeaveApplication(id: string) {
  return useQuery({ queryKey: ['leaveApplication', id], queryFn: () => leaveApi.get(id).then(r => r.data), enabled: !!id });
}

export function useCreateLeave() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => leaveApi.apply(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['leaveApplications'] }) });
}

export function useApproveLeave() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => leaveApi.approve(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['leaveApplications'] }) });
}

export function useRejectLeave() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: { id: string; data: any }) => leaveApi.reject(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['leaveApplications'] }) });
}

export function useCancelLeave() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => leaveApi.cancel(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['leaveApplications'] }) });
}
