import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { recruitmentApi } from '../services/api';

export function useRequisitions(params?: any) {
  return useQuery({ queryKey: ['recruitment', 'requisitions', params], queryFn: () => recruitmentApi.requisitions(params).then(r => r.data) });
}
export function useCreateRequisition() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => recruitmentApi.createRequisition(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useUpdateRequisition() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => recruitmentApi.updateRequisition(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useDeleteRequisition() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => recruitmentApi.deleteRequisition(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}

export function useCandidates() {
  return useQuery({ queryKey: ['recruitment', 'candidates'], queryFn: () => recruitmentApi.candidates().then(r => r.data) });
}
export function useCandidatesByReq(reqId: string) {
  return useQuery({ queryKey: ['recruitment', 'candidates', reqId], queryFn: () => recruitmentApi.candidatesByReq(reqId).then(r => r.data), enabled: !!reqId });
}
export function useCreateCandidate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => recruitmentApi.createCandidate(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useUpdateCandidate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => recruitmentApi.updateCandidate(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}

export function useInterviews() {
  return useQuery({ queryKey: ['recruitment', 'interviews'], queryFn: () => recruitmentApi.interviews().then(r => r.data) });
}
export function useCreateInterview() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => recruitmentApi.createInterview(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useUpdateInterview() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => recruitmentApi.updateInterview(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}

export function usePostings(params?: any) {
  return useQuery({ queryKey: ['recruitment', 'postings', params], queryFn: () => recruitmentApi.postings(params).then(r => r.data) });
}
export function useCreatePosting() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => recruitmentApi.createPosting(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function usePublishPosting() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => recruitmentApi.publishPosting(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}

export function usePipelineByReq(reqId: string) {
  return useQuery({ queryKey: ['recruitment', 'pipeline', reqId], queryFn: () => recruitmentApi.pipelineByReq(reqId).then(r => r.data), enabled: !!reqId });
}
export function usePipelineStats(reqId: string) {
  return useQuery({ queryKey: ['recruitment', 'pipeline-stats', reqId], queryFn: () => recruitmentApi.pipelineStats(reqId).then(r => r.data), enabled: !!reqId });
}
export function useEnterStage() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ candidateId, reqId, stage }: any) => recruitmentApi.enterStage(candidateId, reqId, stage).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useRejectStage() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ candidateId, reqId, stage, feedback }: any) => recruitmentApi.rejectStage(candidateId, reqId, stage, feedback).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}

export function useOffers(params?: any) {
  return useQuery({ queryKey: ['recruitment', 'offers', params], queryFn: () => recruitmentApi.offers(params).then(r => r.data) });
}
export function useCreateOffer() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => recruitmentApi.createOffer(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useSendOffer() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => recruitmentApi.sendOffer(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useAcceptOffer() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => recruitmentApi.acceptOffer(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
export function useRejectOffer() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => recruitmentApi.rejectOffer(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['recruitment'] }) });
}
