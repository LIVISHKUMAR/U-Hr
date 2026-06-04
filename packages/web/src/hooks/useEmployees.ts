import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { employeeApi } from '../services/api';

export function useEmployees(params?: any) {
  return useQuery({ queryKey: ['employees', params], queryFn: () => employeeApi.list(params).then(r => r.data) });
}

export function useEmployee(id: string) {
  return useQuery({ queryKey: ['employee', id], queryFn: () => employeeApi.get(id).then(r => r.data), enabled: !!id });
}

export function useCreateEmployee() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => employeeApi.create(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['employees'] }) });
}

export function useUpdateEmployee(id: string) {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => employeeApi.update(id, data).then(r => r.data), onSuccess: () => { qc.invalidateQueries({ queryKey: ['employees'] }); qc.invalidateQueries({ queryKey: ['employee', id] }); } });
}

export function useDeleteEmployee() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => employeeApi.delete(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['employees'] }) });
}
