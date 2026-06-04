import React from 'react';
import { Card, Badge, useTheme } from '@uhr/design-system';
import { useNavigate } from 'react-router-dom';
import { useDashboardStats, useRecentLeaves } from '../../hooks/useDashboard';
import { LoadingCard } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

const bgColors = ['#FF6B35', '#4ECDC4', '#2563EB', '#8B5CF6', '#06D6A0', '#F59E0B', '#118AB2', '#EC4899', '#14B8A6', '#FF6B35'];

export default function DashboardPage() {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const navigate = useNavigate();
  const { data: stats, isLoading: statsLoading, error: statsError, refetch: refetchStats } = useDashboardStats();
  const { data: leaves, isLoading: leavesLoading, error: leavesError, refetch: refetchLeaves } = useRecentLeaves();

  const statCards = [
    { label: 'Total Employees', value: stats?.totalEmployees ?? '—', change: 'All time', trend: 'up' as const, color: 'var(--color-primary)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M1 18v-2a4 4 0 014-4h4a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><circle cx="14" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M19 18v-2a4 4 0 00-3-3.87" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { label: 'Pending Leaves', value: stats?.pendingLeaves ?? '—', change: 'Awaiting approval', trend: 'down' as const, color: 'var(--color-warning)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M16 2H4a2 2 0 00-2 2v12a2 2 0 002 2h12a2 2 0 002-2V4a2 2 0 00-2-2z" stroke="currentColor" strokeWidth="1.5"/><path d="M8 7v6M12 7v6M6 10h8" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
  ];

  if (statsLoading) return <LoadingCard />;
  if (statsError) return <ErrorState message="Failed to load dashboard data." onRetry={refetchStats} />;

  const leaveList = Array.isArray(leaves) ? leaves : [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '16px' }}>
        {statCards.map((s, i) => (
          <div key={s.label} style={{ animation: `slideUp 0.3s ease ${i * 0.05}s both` }}>
            <Card variant="elevated" padding="md" isInteractive>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                <div style={{
                  width: 40, height: 40, borderRadius: isNeo ? '8px' : '12px',
                  backgroundColor: s.color, display: 'flex', alignItems: 'center',
                  justifyContent: 'center', color: '#fff',
                  boxShadow: isNeo ? '2px 2px 0px #000' : 'none',
                }}>
                  {s.icon}
                </div>
                <Badge variant={s.trend === 'up' ? 'success' : 'warning'} size="sm">
                  {s.change}
                </Badge>
              </div>
              <div style={{ fontSize: '28px', fontWeight: 700, color: s.color, fontFamily: 'var(--font-family-heading)', lineHeight: 1.1, marginBottom: '4px' }}>
                {s.value}
              </div>
              <div style={{ fontSize: '14px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>
                {s.label}
              </div>
            </Card>
          </div>
        ))}
      </div>

      <Card padding="md" variant="elevated">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
          <div>
            <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-heading)', margin: 0 }}>Recent Leave Applications</h3>
            <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginTop: '2px' }}>Latest requests from employees</p>
          </div>
          <button
            onClick={() => navigate('/leave')}
            style={{
              background: 'none', border: 'none', color: 'var(--color-primary)',
              cursor: 'pointer', fontSize: '13px', fontWeight: 600, padding: '6px 12px',
              borderRadius: '6px', transition: 'background 0.15s',
            }}
            onMouseEnter={e => e.currentTarget.style.background = 'var(--color-primary-light)'}
            onMouseLeave={e => e.currentTarget.style.background = 'transparent'}
          >
            View all →
          </button>
        </div>
        {leavesLoading ? (
          <LoadingCard />
        ) : leavesError ? (
          <ErrorState message="Failed to load leave data." onRetry={refetchLeaves} />
        ) : leaveList.length === 0 ? (
          <EmptyState title="No recent leaves" description="No leave applications found." />
        ) : (
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ borderBottom: '2px solid var(--color-border)' }}>
                {['Employee', 'Type', 'Dates', 'Status'].map(h => (
                  <th key={h} style={{ padding: '10px 12px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {leaveList.slice(0, 5).map((l: any, i: number) => (
                <tr key={l.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                  onMouseEnter={e => e.currentTarget.style.backgroundColor = 'var(--color-light)'}
                  onMouseLeave={e => e.currentTarget.style.backgroundColor = 'transparent'}
                >
                  <td style={{ padding: '10px 12px' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                      <div style={{ width: 28, height: 28, borderRadius: '50%', backgroundColor: bgColors[i % bgColors.length], color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '11px', fontWeight: 600 }}>
                        {l.employeeName ? l.employeeName.split(' ').map((n: string) => n[0]).join('') : '—'}
                      </div>
                      <div>
                        <div style={{ fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{l.employeeName || 'Unknown'}</div>
                        <div style={{ fontSize: '11px', color: 'var(--color-text-tertiary)' }}>{l.department || ''}</div>
                      </div>
                    </div>
                  </td>
                  <td style={{ fontSize: '14px', padding: '10px 12px' }}>{l.leaveType || '—'}</td>
                  <td style={{ fontSize: '14px', padding: '10px 12px', color: 'var(--color-text-secondary)' }}>{l.startDate ? `${l.startDate}${l.endDate ? ' - ' + l.endDate : ''}` : '—'}</td>
                  <td style={{ padding: '10px 12px' }}>
                    <Badge variant={l.status === 'Approved' ? 'success' : l.status === 'Rejected' ? 'error' : 'warning'} size="sm" dot>{l.status || 'Pending'}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>
    </div>
  );
}
