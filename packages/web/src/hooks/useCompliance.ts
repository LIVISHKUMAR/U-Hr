import { useQuery } from '@tanstack/react-query';
import { complianceApi } from '../services/api';

export function useComplianceItems(params?: any) {
  return useQuery({ queryKey: ['complianceItems', params], queryFn: () => complianceApi.items(params).then(r => r.data) });
}

export function useComplianceGrievances(params?: any) {
  return useQuery({ queryKey: ['complianceGrievances', params], queryFn: () => complianceApi.grievances(params).then(r => r.data) });
}
