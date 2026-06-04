import React from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { useAttendanceRecords } from '../../hooks/useAttendance';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

const statusVariant: Record<string, 'success' | 'error' | 'warning' | 'info'> = { PRESENT: 'success', ABSENT: 'error', ON_LEAVE: 'warning', WFH: 'info', LATE: 'warning' };
const statusLabel: Record<string, string> = { PRESENT: 'Present', ABSENT: 'Absent', ON_LEAVE: 'On Leave', WFH: 'WFH', LATE: 'Late' };

export default function AttendancePage() {
  const { data: records, isLoading, error, refetch } = useAttendanceRecords();
  const items = Array.isArray(records) ? records : records?.content ?? [];

  const stats = [
    { l: 'Present Today', v: items.filter((r: any) => r.status === 'PRESENT').length, c: 'var(--color-success)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M7 10l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg> },
    { l: 'On Leave', v: items.filter((r: any) => r.status === 'ON_LEAVE').length, c: 'var(--color-warning)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M3 17V4a1 1 0 011-1h5a1 1 0 011 1v13M9 3h6a1 1 0 011 1v12a1 1 0 01-1 1H9" stroke="currentColor" strokeWidth="1.5"/></svg> },
    { l: 'WFH', v: items.filter((r: any) => r.status === 'WFH').length, c: 'var(--color-info)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M10 3L3 9v7a1 1 0 001 1h12a1 1 0 001-1V9l-7-6z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/></svg> },
    { l: 'Late Arrivals', v: items.filter((r: any) => r.isLate).length, c: 'var(--color-error)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M10 6v4l2.5 1.5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg> },
  ];

  return (
    <div style={{ animation: 'slideUp 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Attendance & Time</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Track employee attendance, check-ins, and work hours</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline">Check Out</Button>
          <Button>Check In</Button>
        </div>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '16px' }}>
        {stats.map((s, i) => (
          <div key={s.l} style={{ animation: `slideUp 0.3s ease ${i * 0.05}s both` }}>
            <Card variant="elevated" padding="md">
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                <div style={{ width: 40, height: 40, borderRadius: '12px', backgroundColor: s.c, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#fff' }}>{s.icon}</div>
              </div>
              <div style={{ fontSize: '28px', fontWeight: 700, color: s.c, fontFamily: 'var(--font-family-heading)', lineHeight: 1.1, marginBottom: '4px' }}>{String(s.v)}</div>
              <div style={{ fontSize: '14px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{s.l}</div>
            </Card>
          </div>
        ))}
      </div>
      {isLoading ? (
        <LoadingTable rows={8} cols={7} />
      ) : error ? (
        <ErrorState message="Failed to load attendance records." onRetry={refetch} />
      ) : items.length === 0 ? (
        <EmptyState title="No attendance records" description="No attendance data found for today." icon={<svg width="24" height="24" viewBox="0 0 20 20" fill="none"><rect x="2" y="3" width="16" height="15" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 7h16" stroke="currentColor" strokeWidth="1.5"/></svg>} />
      ) : (
        <Card padding="none" variant="default">
          <div style={{ overflowX: 'auto', borderRadius: '12px' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid var(--color-border)', background: 'var(--color-light)' }}>
                  {['Employee', 'Date', 'Check In', 'Check Out', 'Hours', 'OT', 'Status'].map(h => (
                    <th key={h} style={{ padding: '11px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {items.map((r: any, i: number) => (
                  <tr key={r.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                    onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-primary-light)' }}
                    onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent' }}
                  >
                    <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{r.employeeName || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-secondary)' }}>{r.attendanceDate || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: r.isLate ? 'var(--color-error)' : 'var(--color-text-primary)' }}>
                      {r.checkInTime || '—'}{r.isLate ? ' (Late)' : ''}
                    </td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{r.checkOutTime || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{r.workingHours ? r.workingHours + 'h' : '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px' }}>{r.overtimeHours ? <Badge variant="info">{r.overtimeHours}h</Badge> : <span style={{ color: 'var(--color-text-tertiary)' }}>—</span>}</td>
                    <td style={{ padding: '12px 16px' }}><Badge variant={statusVariant[r.status] || 'info'} dot>{statusLabel[r.status] || r.status}</Badge></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Card>
      )}
    </div>
  );
}
