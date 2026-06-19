import { useQuery } from '@tanstack/react-query';
import { reportsApi } from '../services/api';

export function useReportDefinitions() {
  return useQuery({ queryKey: ['reports', 'definitions'], queryFn: () => reportsApi.definitions().then(r => r.data) });
}

export function useEmployeeReport(params?: any) {
  return useQuery({ queryKey: ['reports', 'employees', params], queryFn: () => reportsApi.employees(params).then(r => r.data) });
}

export function useLeaveReport(params?: any) {
  return useQuery({ queryKey: ['reports', 'leave', params], queryFn: () => reportsApi.leave(params).then(r => r.data) });
}

export function useAttendanceReport(params?: any) {
  return useQuery({ queryKey: ['reports', 'attendance', params], queryFn: () => reportsApi.attendance(params).then(r => r.data) });
}

export function useAuditReport(params?: any) {
  return useQuery({ queryKey: ['reports', 'audit', params], queryFn: () => reportsApi.audit(params).then(r => r.data) });
}

export function useReportSummary() {
  return useQuery({ queryKey: ['reports', 'summary'], queryFn: () => reportsApi.summary().then(r => r.data) });
}
