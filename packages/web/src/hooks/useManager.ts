import { useQuery } from '@tanstack/react-query';
import { api } from '../services/api';

export function useTeamSummary(managerId: string) {
  return useQuery({
    queryKey: ['manager', 'team-summary', managerId],
    queryFn: () => api.get('/manager/team-summary', { params: { managerId } }).then(r => r.data),
    enabled: !!managerId,
  });
}
export function useDirectReports(managerId: string) {
  return useQuery({
    queryKey: ['manager', 'direct-reports', managerId],
    queryFn: () => api.get('/manager/team/' + managerId + '/direct-reports').then(r => r.data),
    enabled: !!managerId,
  });
}
