import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { documentsApi } from '../services/api';

export function useDocuments(params?: any) {
  return useQuery({ queryKey: ['documents', params], queryFn: () => documentsApi.list(params).then(r => r.data) });
}
export function useDocumentsByOwner(ownerEmployeeId: string) {
  return useQuery({
    queryKey: ['documents', 'owner', ownerEmployeeId],
    queryFn: () => documentsApi.byOwner(ownerEmployeeId).then(r => r.data),
    enabled: !!ownerEmployeeId,
  });
}
export function useDocument(id: string) {
  return useQuery({ queryKey: ['documents', id], queryFn: () => documentsApi.get(id).then(r => r.data), enabled: !!id });
}
export function useCreateDocument() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (data: any) => documentsApi.create(data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}
export function useUpdateDocument() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: any) => documentsApi.update(id, data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}
export function useArchiveDocument() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => documentsApi.archive(id).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}
export function useDeleteDocument() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => documentsApi.delete(id).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}

export function useDocumentVersions(id: string) {
  return useQuery({
    queryKey: ['documents', id, 'versions'],
    queryFn: () => documentsApi.versions(id).then(r => r.data),
    enabled: !!id,
  });
}
export function useAddDocumentVersion() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: any) => documentsApi.addVersion(id, data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}

export function useDocumentAccess(id: string) {
  return useQuery({
    queryKey: ['documents', id, 'access'],
    queryFn: () => documentsApi.access.list(id).then(r => r.data),
    enabled: !!id,
  });
}
export function useAccessForUser(employeeId: string) {
  return useQuery({
    queryKey: ['documents', 'access', 'user', employeeId],
    queryFn: () => documentsApi.access.forUser(employeeId).then(r => r.data),
    enabled: !!employeeId,
  });
}
export function useGrantDocumentAccess() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, data }: any) => documentsApi.access.grant(id, data).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}
export function useRevokeDocumentAccess() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: ({ id, employeeId }: any) => documentsApi.access.revoke(id, employeeId).then(r => r.data),
    onSuccess: () => { qc.invalidateQueries({ queryKey: ['documents'] }); },
  });
}

export function useDocumentAudit(id: string) {
  return useQuery({
    queryKey: ['documents', id, 'audit'],
    queryFn: () => documentsApi.audit(id).then(r => r.data),
    enabled: !!id,
  });
}
export function useExpiringDocuments(days = 30) {
  return useQuery({
    queryKey: ['documents', 'expiring', days],
    queryFn: () => documentsApi.expiring(days).then(r => r.data),
  });
}
