import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { payrollApi } from '../services/api';

export function usePayrollStructures(params?: any) {
  return useQuery({ queryKey: ['payrollStructures', params], queryFn: () => payrollApi.structures(params).then(r => r.data) });
}

export function usePayrollRuns(params?: any) {
  return useQuery({ queryKey: ['payrollRuns', params], queryFn: () => payrollApi.runs(params).then(r => r.data) });
}

export function useMyPayslips(employeeId: string) {
  return useQuery({ queryKey: ['payrollRuns', 'mine', employeeId], queryFn: () => payrollApi.runs({ employeeId }).then(r => r.data), enabled: !!employeeId });
}

export function useFnf(employeeId: string) {
  return useQuery({ queryKey: ['payroll', 'fnf', employeeId], queryFn: () => payrollApi.fnf(employeeId).then(r => r.data), enabled: !!employeeId });
}

export function useCreateStructure() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => payrollApi.createStructure(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['payrollStructures'] }) });
}

export function useCalculatePayroll() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => payrollApi.calculate(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['payrollRuns'] }) });
}

export function useLockPayroll() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => payrollApi.lock(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['payrollRuns'] }) });
}

export function useUnlockPayroll() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => payrollApi.unlock(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['payrollRuns'] }) });
}
