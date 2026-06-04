import { useQuery } from '@tanstack/react-query';
import { analyticsApi } from '../services/api';

export function useAnalyticsDashboard() {
  return useQuery({ queryKey: ['analytics', 'dashboard'], queryFn: () => analyticsApi.dashboard().then(r => r.data) });
}

export function useAnalyticsMetrics() {
  return useQuery({ queryKey: ['analytics', 'metrics'], queryFn: () => analyticsApi.metrics.all().then(r => r.data) });
}
