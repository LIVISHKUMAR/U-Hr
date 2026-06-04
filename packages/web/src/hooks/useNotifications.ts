import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { notificationApi } from '../services/api';

export function useMyNotifications(recipientId: string) {
  return useQuery({ queryKey: ['notifications', recipientId], queryFn: () => notificationApi.byRecipient(recipientId).then(r => r.data), enabled: !!recipientId, refetchInterval: 30000 });
}

export function useNotificationTemplates() {
  return useQuery({ queryKey: ['notification-templates'], queryFn: () => notificationApi.templates().then(r => r.data) });
}

export function useSendNotification() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => notificationApi.send(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['notifications'] }) });
}

export function useCreateTemplate() {
  const qc = useQueryClient();
  return useMutation({ mutationFn: (data: any) => notificationApi.createTemplate(data).then(r => r.data), onSuccess: () => qc.invalidateQueries({ queryKey: ['notification-templates'] }) });
}
