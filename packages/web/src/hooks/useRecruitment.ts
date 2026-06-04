import { useQuery } from '@tanstack/react-query';
import { recruitmentApi } from '../services/api';

export function useRequisitions(params?: any) {
  return useQuery({ queryKey: ['requisitions', params], queryFn: () => recruitmentApi.requisitions(params).then(r => r.data) });
}

export function useCandidates(params?: any) {
  return useQuery({ queryKey: ['candidates', params], queryFn: () => recruitmentApi.candidates(params).then(r => r.data) });
}
