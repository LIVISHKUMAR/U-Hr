import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { trainingApi } from '../services/api';

export function useTrainingStats(companyId: string) {
  return useQuery({ queryKey: ['training', 'stats', companyId], queryFn: () => trainingApi.stats(companyId).then(r => r.data), enabled: !!companyId });
}
export function useTrainingPrograms() {
  return useQuery({ queryKey: ['training', 'programs'], queryFn: () => trainingApi.programs().then(r => r.data) });
}
export function useCreateProgram() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => trainingApi.createProgram(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useUpdateProgram() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => trainingApi.updateProgram(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useDeleteProgram() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => trainingApi.deleteProgram(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}

export function useTrainingNominations() {
  return useQuery({ queryKey: ['training', 'nominations'], queryFn: () => trainingApi.nominations().then(r => r.data) });
}
export function useCreateNomination() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => trainingApi.createNomination(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useApproveNomination() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => trainingApi.approveNomination(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useCompleteNomination() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, score, certUrl }: any) => trainingApi.completeNomination(id, score, certUrl).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useDropNomination() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => trainingApi.dropNomination(id).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useNominationsByProgram(programId: string) {
  return useQuery({ queryKey: ['training', 'nominations', programId], queryFn: () => trainingApi.nominationsByProgram(programId).then(r => r.data), enabled: !!programId });
}
export function useNominationsSummary(companyId: string) {
  return useQuery({ queryKey: ['training', 'nominations-summary', companyId], queryFn: () => trainingApi.nominationsSummary(companyId).then(r => r.data), enabled: !!companyId });
}

export function useTrainingCourses() {
  return useQuery({ queryKey: ['training', 'courses'], queryFn: () => trainingApi.courses().then(r => r.data) });
}
export function useCreateCourse() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (d: any) => trainingApi.createCourse(d).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useUpdateCourse() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: ({ id, data }: any) => trainingApi.updateCourse(id, data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
export function useDeleteCourse() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (id: string) => trainingApi.deleteCourse(id), onSuccess: () => qc.invalidateQueries({ queryKey: ['training'] }) });
}
