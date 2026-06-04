import { useQuery } from '@tanstack/react-query';
import { performanceApi } from '../services/api';

export function useGoals(params?: any) {
  return useQuery({ queryKey: ['goals', params], queryFn: () => performanceApi.goals(params).then(r => r.data) });
}

export function useAppraisals(params?: any) {
  return useQuery({ queryKey: ['appraisals', params], queryFn: () => performanceApi.appraisals(params).then(r => r.data) });
}
