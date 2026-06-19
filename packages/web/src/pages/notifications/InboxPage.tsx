import React, { useState } from 'react';
import { Card, Badge, Button } from '@uhr/design-system';
import { useInAppNotifications, useUnreadInAppCount, useMarkInAppRead, useMarkAllInAppRead, useDeleteInApp } from '../../hooks/useNotifications';
import { useAuthStore } from '../../store/authStore';

function BellIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
    </svg>
  );
}

const cardStyle: React.CSSProperties = { padding: '12px 16px', borderBottom: '1px solid var(--color-border)', display: 'flex', alignItems: 'flex-start', gap: '10px' };

export default function InboxPage() {
  const user = useAuthStore(s => s.user);
  const userId = user?.id || 'me';
  const { data: notifications } = useInAppNotifications(userId);
  const { data: unread } = useUnreadInAppCount(userId);
  const markRead = useMarkInAppRead();
  const markAllRead = useMarkAllInAppRead();
  const del = useDeleteInApp();

  const [filter, setFilter] = useState<'ALL' | 'UNREAD'>('ALL');
  const list = (notifications || []).filter((n: any) => filter === 'ALL' || !n.isRead);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0, display: 'flex', alignItems: 'center', gap: '8px' }}>
            <BellIcon /> Inbox
            {unread?.count > 0 && <Badge variant="error" dot>{unread.count} unread</Badge>}
          </h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>In-app notifications, alerts, and system messages</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button size="sm" variant={filter === 'ALL' ? 'primary' : 'outline'} onClick={() => setFilter('ALL')}>All</Button>
          <Button size="sm" variant={filter === 'UNREAD' ? 'primary' : 'outline'} onClick={() => setFilter('UNREAD')}>Unread</Button>
          <Button size="sm" onClick={() => markAllRead.mutate(userId)} disabled={markAllRead.isPending}>
            Mark All Read
          </Button>
        </div>
      </div>

      <Card padding="none">
        {list.length > 0 ? list.map((n: any) => (
          <div key={n.id} style={{ ...cardStyle, background: n.isRead ? 'transparent' : 'var(--color-bg-secondary, #f5f9ff)' }}>
            <div style={{ flex: 1 }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '4px' }}>
                <Badge variant={n.priority === 'URGENT' ? 'error' : n.priority === 'HIGH' ? 'warning' : n.category === 'APPROVAL_DECIDED' ? 'success' : n.category === 'APPROVAL_REQUESTED' ? 'warning' : 'neutral'}>
                  {n.category || n.type || 'INFO'}
                </Badge>
                <strong style={{ fontSize: '13px' }}>{n.title}</strong>
                {!n.isRead && <span style={{ width: '8px', height: '8px', background: 'var(--color-primary, #3b82f6)', borderRadius: '50%' }} />}
              </div>
              <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>{n.body || n.message}</div>
              <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
                {n.deliveredAt || n.createdAt}
                {n.link && <> • <a href={n.link} style={{ color: 'var(--color-primary)' }}>Open</a></>}
              </div>
            </div>
            <div style={{ display: 'flex', gap: '6px' }}>
              {!n.isRead && (
                <Button size="sm" variant="ghost" onClick={() => markRead.mutate(n.id)}>Mark Read</Button>
              )}
              <Button size="sm" variant="ghost" onClick={() => del.mutate(n.id)}>Delete</Button>
            </div>
          </div>
        )) : (
          <div style={{ padding: '40px', textAlign: 'center', color: 'var(--color-text-secondary)' }}>
            <BellIcon />
            <div style={{ marginTop: '8px', fontSize: '14px' }}>No notifications.</div>
          </div>
        )}
      </Card>
    </div>
  );
}
