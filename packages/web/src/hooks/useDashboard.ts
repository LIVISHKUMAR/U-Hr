import { useQuery } from '@tanstack/react-query';
import { analyticsApi, employeeApi, leaveApi } from '../services/api';

export function useDashboardStats() {
  return useQuery({
    queryKey: ['dashboard', 'stats'],
    queryFn: async () => {
      const [empRes, leaveRes] = await Promise.allSettled([
        employeeApi.list({ pageSize: 1 }),
        leaveApi.list({ status: 'Pending' }),
      ]);
      const totalEmployees = empRes.status === 'fulfilled' ? (empRes.value.data?.totalElements ?? empRes.value.data?.length ?? 0) : 0;
      const pendingLeaves = leaveRes.status === 'fulfilled' ? (Array.isArray(leaveRes.value.data) ? leaveRes.value.data.length : leaveRes.value.data?.totalElements ?? 0) : 0;
      return { totalEmployees, pendingLeaves };
    },
    staleTime: 60000,
  });
}

export function useDashboardAnalytics() {
  return useQuery({
    queryKey: ['dashboard', 'analytics'],
    queryFn: () => analyticsApi.dashboard().then(r => r.data),
    staleTime: 60000,
  });
}

export function useRecentLeaves() {
  return useQuery({
    queryKey: ['dashboard', 'recentLeaves'],
    queryFn: () => leaveApi.list({ page: 0, size: 5, sort: 'createdAt,desc' }).then(r => {
      const d = r.data;
      return Array.isArray(d) ? d : d?.content ?? [];
    }),
    staleTime: 30000,
  });
}
