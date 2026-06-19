import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { api } from '../services/api';

export function useProfileUpdatesForEmployee(employeeId: string) {
  return useQuery({
    queryKey: ['profileUpdates', 'employee', employeeId],
    queryFn: () => api.get('/profile-updates/employee/' + employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}
export function useProfileUpdatesForApprover(approverId: string, status?: string) {
  return useQuery({
    queryKey: ['profileUpdates', 'approver', approverId, status],
    queryFn: () => api.get('/profile-updates/approver/' + approverId, { params: { status } }).then(r => r.data),
    enabled: !!approverId,
  });
}
export function usePendingProfileUpdates() {
  return useQuery({
    queryKey: ['profileUpdates', 'pending'],
    queryFn: () => api.get('/profile-updates/pending').then(r => r.data),
  });
}
export function useSubmitProfileUpdate() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => api.post('/profile-updates', data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['profileUpdates'] }); },
  });
}
export function useApproveProfileUpdate() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, comments }: any) => api.post('/profile-updates/' + id + '/approve', { comments }).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['profileUpdates'] }); },
  });
}
export function useRejectProfileUpdate() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, comments }: any) => api.post('/profile-updates/' + id + '/reject', { comments }).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['profileUpdates'] }); },
  });
}
export function useCancelProfileUpdate() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => api.post('/profile-updates/' + id + '/cancel').then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['profileUpdates'] }); },
  });
}
