import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { separationApi } from '../services/api';

export function useSeparationRequests(companyId: string) {
  return useQuery({ queryKey: ['separation', 'requests', companyId], queryFn: () => separationApi.requests(companyId).then(r => r.data), enabled: !!companyId });
}
export function useSeparationRequest(id: string) {
  return useQuery({ queryKey: ['separation', 'request', id], queryFn: () => separationApi.request(id).then(r => r.data), enabled: !!id });
}
export function useCreateSeparation() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => separationApi.create(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useUpdateSeparation() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => separationApi.update(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useUpdateSeparationStatus() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, status }: any) => separationApi.updateStatus(id, status).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useDeleteSeparation() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => separationApi.delete(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useSeparationStats(companyId: string) {
  return useQuery({ queryKey: ['separation', 'stats', companyId], queryFn: () => separationApi.stats(companyId).then(r => r.data), enabled: !!companyId });
}

export function useSeparationClearance(separationId: string) {
  return useQuery({ queryKey: ['separation', 'clearance', separationId], queryFn: () => separationApi.clearance(separationId).then(r => r.data), enabled: !!separationId });
}
export function useAddClearance() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => separationApi.addClearance(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useUpdateClearance() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ itemId, data }: any) => separationApi.updateClearance(itemId, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useCompleteClearance() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ itemId, userId }: any) => separationApi.completeClearance(itemId, userId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useDeleteClearance() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (itemId: string) => separationApi.deleteClearance(itemId), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}

export function useExitInterviews(separationId: string) {
  return useQuery({ queryKey: ['separation', 'exit-interviews', separationId], queryFn: () => separationApi.exitInterviews(separationId).then(r => r.data), enabled: !!separationId });
}
export function useConductExitInterview() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => separationApi.conductExitInterview(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}

export function useFnF(separationId: string) {
  return useQuery({ queryKey: ['separation', 'fnf', separationId], queryFn: () => separationApi.fnf(separationId).then(r => r.data), enabled: !!separationId });
}
export function useCalculateFnF() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (separationId: string) => separationApi.calculateFnf(separationId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useApproveFnF() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (fnfId: string) => separationApi.approveFnf(fnfId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
export function useMarkFnFPaid() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (fnfId: string) => separationApi.payFnf(fnfId).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['separation'] }) });
}
