import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { attendanceApi } from '../services/api';

export function useAttendanceRecords(params?: any) {
  return useQuery({ queryKey: ['attendance', params], queryFn: () => attendanceApi.list(params).then(r => r.data) });
}

export function useCheckIn() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.checkIn(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['attendance'] }) });
}

export function useCheckOut() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.checkOut(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['attendance'] }) });
}

// Phase 1.4: regularizations + reports
export function useMyRegularizations(employeeId: string) {
  return useQuery({
    queryKey: ['regularizations', 'mine', employeeId],
    queryFn: () => attendanceApi.myRegularizations(employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}

export function useRegularizations(params?: any) {
  return useQuery({ queryKey: ['regularizations', params], queryFn: () => attendanceApi.regularizations(params).then(r => r.data) });
}

export function useCreateRegularization() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => attendanceApi.createRegularization(data).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['regularizations'] }),
  });
}

export function useApproveRegularization() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: string; data: any }) => attendanceApi.approveRegularization(id, data).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['regularizations'] }),
  });
}

export function useRejectRegularization() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: { id: string; data: any }) => attendanceApi.rejectRegularization(id, data).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['regularizations'] }),
  });
}

export function useEmployeeAttendanceReport(employeeId: string, params?: any) {
  return useQuery({
    queryKey: ['attendanceReports', 'employee', employeeId, params],
    queryFn: () => attendanceApi.reports.employee(employeeId, params).then(r => r.data),
    enabled: !!employeeId,
  });
}

// ===== Phase 2.2 Attendance Rules Engine =====
export function useShifts() {
  return useQuery({ queryKey: ['shifts'], queryFn: () => attendanceApi.rules.shifts().then(r => r.data) });
}
export function useCreateShift() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.rules.createShift(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['shifts'] }) });
}
export function useUpdateShift() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => attendanceApi.rules.updateShift(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['shifts'] }) });
}
export function useDeleteShift() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => attendanceApi.rules.deleteShift(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['shifts'] }) });
}

export function useShiftAssignments(employeeId: string) {
  return useQuery({
    queryKey: ['shiftAssignments', employeeId],
    queryFn: () => attendanceApi.rules.shiftAssignments(employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}
export function useAssignShift() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.rules.assignShift(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['shiftAssignments'] }) });
}
export function useRevokeAssignment() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => attendanceApi.rules.revokeAssignment(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['shiftAssignments'] }) });
}

export function useOvertimeRules() {
  return useQuery({ queryKey: ['overtimeRules'], queryFn: () => attendanceApi.rules.overtime().then(r => r.data) });
}
export function useCreateOvertime() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.rules.createOvertime(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['overtimeRules'] }) });
}
export function useUpdateOvertime() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => attendanceApi.rules.updateOvertime(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['overtimeRules'] }) });
}
export function useDeleteOvertime() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => attendanceApi.rules.deleteOvertime(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['overtimeRules'] }) });
}

export function useLatePolicies() {
  return useQuery({ queryKey: ['latePolicies'], queryFn: () => attendanceApi.rules.latePolicies().then(r => r.data) });
}
export function useCreateLatePolicy() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.rules.createLatePolicy(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['latePolicies'] }) });
}
export function useUpdateLatePolicy() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => attendanceApi.rules.updateLatePolicy(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['latePolicies'] }) });
}
export function useDeleteLatePolicy() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => attendanceApi.rules.deleteLatePolicy(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['latePolicies'] }) });
}

export function usePreviewLate() {
  return useMutation({ mutationFn: (data: any) => attendanceApi.rules.previewLate(data).then(r => r.data) });
}
