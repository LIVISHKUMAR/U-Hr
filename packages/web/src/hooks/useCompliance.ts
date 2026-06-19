import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../services/api';

export function useExports(status?: string) {
  return useQuery({
    queryKey: ['compliance', 'exports', status],
    queryFn: () => api.get('/compliance/data/exports', { params: { status } }).then(r => r.data),
  });
}
export function useMyExports() {
  return useQuery({
    queryKey: ['compliance', 'exports', 'mine'],
    queryFn: () => api.get('/compliance/data/exports/mine').then(r => r.data),
  });
}
export function useSubmitExport() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => api.post('/compliance/data/exports', data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['compliance'] }); },
  });
}
export function useApproveExport() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, comments }: any) => api.post('/compliance/data/exports/' + id + '/approve', { comments }).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['compliance'] }); },
  });
}
export function useRejectExport() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, comments }: any) => api.post('/compliance/data/exports/' + id + '/reject', { comments }).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['compliance'] }); },
  });
}

export function useDsr(status?: string) {
  return useQuery({
    queryKey: ['compliance', 'dsr', status],
    queryFn: () => api.get('/compliance/data/dsr', { params: { status } }).then(r => r.data),
  });
}
export function useDsrForEmployee(subjectId: string) {
  return useQuery({
    queryKey: ['compliance', 'dsr', 'subject', subjectId],
    queryFn: () => api.get('/compliance/data/dsr/subject/' + subjectId).then(r => r.data),
    enabled: !!subjectId,
  });
}
export function useOpenDsr() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => api.post('/compliance/data/dsr', data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['compliance'] }); },
  });
}
export function useUpdateDsrStatus() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status, notes }: any) => api.post('/compliance/data/dsr/' + id + '/status', { status, notes }).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['compliance'] }); },
  });
}
