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

// Phase 1.6: in-app notifications
export function useInAppNotifications(userId: string) {
  return useQuery({
    queryKey: ['inAppNotifications', userId],
    queryFn: () => notificationApi.inApp.list(userId).then(r => r.data),
    enabled: !!userId,
    refetchInterval: 30000,
  });
}

export function useUnreadInApp(userId: string) {
  return useQuery({
    queryKey: ['inAppNotifications', 'unread', userId],
    queryFn: () => notificationApi.inApp.unread(userId).then(r => r.data),
    enabled: !!userId,
    refetchInterval: 30000,
  });
}

export function useUnreadInAppCount(userId: string) {
  return useQuery({
    queryKey: ['inAppNotifications', 'unreadCount', userId],
    queryFn: () => notificationApi.inApp.unreadCount(userId).then(r => r.data),
    enabled: !!userId,
    refetchInterval: 30000,
  });
}

export function useMarkInAppRead() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => notificationApi.inApp.markRead(id).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['inAppNotifications'] }),
  });
}

export function useMarkAllInAppRead() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (userId: string) => notificationApi.inApp.markAllRead(userId).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['inAppNotifications'] }),
  });
}

export function useDeleteInApp() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: (id: string) => notificationApi.inApp.delete(id).then(r => r.data),
    onSuccess: () => qc.invalidateQueries({ queryKey: ['inAppNotifications'] }),
  });
}
