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

// Phase 1.4 hooks
export function useLeaveBalanceSummary(employeeId: string, year?: number) {
  return useQuery({
    queryKey: ['leaveBalances', 'summary', employeeId, year],
    queryFn: () => leaveApi.balancesSummary(employeeId, year).then(r => r.data),
    enabled: !!employeeId,
  });
}

export function useHolidays(params?: any) {
  return useQuery({ queryKey: ['holidays', params], queryFn: () => leaveApi.holidays(params).then(r => r.data) });
}

export function useHolidayCalendars() {
  return useQuery({ queryKey: ['holidayCalendars'], queryFn: () => leaveApi.holidayCalendars().then(r => r.data) });
}

export function useLeavePolicies(params?: any) {
  return useQuery({ queryKey: ['leavePolicies', params], queryFn: () => leaveApi.policies(params).then(r => r.data) });
}

export function useMyPolicyAssignments(employeeId: string) {
  return useQuery({
    queryKey: ['leavePolicies', 'assignments', employeeId],
    queryFn: () => leaveApi.policyAssignments(employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}

export function useMyAccrual(employeeId: string) {
  return useQuery({
    queryKey: ['leaveAccrual', employeeId],
    queryFn: () => leaveApi.accrual(employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}

export function useEvaluateLeave() {
  return useMutation({ mutationFn: (data: any) => leaveApi.evaluate(data).then(r => r.data) });
}

export function useEmployeeLeaveReport(employeeId: string, params?: any) {
  return useQuery({
    queryKey: ['leaveReports', 'employee', employeeId, params],
    queryFn: () => leaveApi.reports.employee(employeeId, params).then(r => r.data),
    enabled: !!employeeId,
  });
}
