import { useQuery } from '@tanstack/react-query';
import { separationApi } from '../services/api';

export function useSeparationRequests(params?: any) {
  return useQuery({ queryKey: ['separationRequests', params], queryFn: () => separationApi.requests(params).then(r => r.data) });
}

export function useSeparationClearance(params?: any) {
  return useQuery({ queryKey: ['separationClearance', params], queryFn: () => separationApi.clearance(params).then(r => r.data) });
}
