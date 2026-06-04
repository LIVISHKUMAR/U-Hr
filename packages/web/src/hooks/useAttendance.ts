import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { attendanceApi } from '../services/api';

export function useAttendanceRecords(params?: any) {
  return useQuery({ queryKey: ['attendance', params], queryFn: () => attendanceApi.list(params).then(r => r.data) });
}

export function useCheckIn() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.checkIn(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['attendance'] }) });
}

export function useCheckOut() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => attendanceApi.checkOut(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['attendance'] }) });
}
