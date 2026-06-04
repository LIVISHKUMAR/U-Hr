import { useQuery } from '@tanstack/react-query';
import { benefitsApi } from '../services/api';

export function useBenefitPlans(params?: any) {
  return useQuery({ queryKey: ['benefitPlans', params], queryFn: () => benefitsApi.plans(params).then(r => r.data) });
}

export function useBenefitClaims(params?: any) {
  return useQuery({ queryKey: ['benefitClaims', params], queryFn: () => benefitsApi.claims(params).then(r => r.data) });
}
