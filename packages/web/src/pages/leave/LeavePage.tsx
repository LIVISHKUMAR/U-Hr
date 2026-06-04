import React, { useState } from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { useLeaveBalances, useLeaveApplications } from '../../hooks/useLeave';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

const tabs = ['All', 'Pending', 'Approved', 'Rejected'];

export default function LeavePage() {
  const { data: balances, isLoading: balLoading, error: balError, refetch: refetchBal } = useLeaveBalances();
  const { data: apps, isLoading: appLoading, error: appError, refetch: refetchApp } = useLeaveApplications();
  const leaveTypes = Array.isArray(balances) ? balances : balances?.content ?? [];
  const applications = Array.isArray(apps) ? apps : apps?.content ?? [];
  const [activeTab, setActiveTab] = useState('All');

  const filteredApps = activeTab === 'All' ? applications : applications.filter((a: any) => a.status === activeTab);

  const totalAvailable = leaveTypes.reduce((s: number, l: any) => s + (l.available ?? 0), 0);
  const pendingCount = applications.filter((a: any) => a.status === 'Pending').length;
  const approvedCount = applications.filter((a: any) => a.status === 'Approved').length;
  const rejectedCount = applications.filter((a: any) => a.status === 'Rejected').length;

  const kpis = [
    { l: 'Pending Requests', v: pendingCount, c: 'var(--color-warning)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M5 2h10v3l-4 5 4 5v3H5v-3l4-5-4-5V2z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/></svg> },
    { l: 'Approved', v: approvedCount, c: 'var(--color-success)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M7 10l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg> },
    { l: 'Rejected', v: rejectedCount, c: 'var(--color-error)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M7 7l6 6M13 7l-6 6" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { l: 'Total Balance', v: totalAvailable, c: 'var(--color-info)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M2 5a2 2 0 012-2h12a2 2 0 012 2v10a2 2 0 01-2 2H4a2 2 0 01-2-2V5z" stroke="currentColor" strokeWidth="1.5"/></svg> },
  ];

  const isLoading = balLoading || appLoading;
  const hasError = balError || appError;

  return (
    <div style={{ animation: 'slideUp 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Leave Management</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage employee leave requests and balances</p>
        </div>
        <Button>Apply Leave</Button>
      </div>

      {isLoading ? <LoadingTable rows={3} cols={4} /> : hasError ? (
        <ErrorState message="Failed to load leave data." onRetry={() => { refetchBal(); refetchApp(); }} />
      ) : (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '16px' }}>
            {kpis.map((s, i) => (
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

          {leaveTypes.length > 0 && (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '16px' }}>
              {leaveTypes.map((l: any, i: number) => (
                <div key={l.leaveType || l.type || i} style={{ animation: `slideUp 0.3s ease ${i * 0.03}s both` }}>
                  <Card variant="elevated" padding="md">
                    <div style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px', color: 'var(--color-text-primary)' }}>{l.leaveType || l.type}</div>
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline', marginBottom: '8px' }}>
                      <span style={{ fontSize: '28px', fontWeight: 700, color: 'var(--color-primary)', fontFamily: 'var(--font-family-heading)' }}>{l.available}</span>
                      <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>/ {l.total} total</span>
                    </div>
                    <div style={{ height: '6px', background: 'var(--color-light)', borderRadius: '100px', overflow: 'hidden' }}>
                      <div style={{ height: '100%', width: ((l.taken / l.total) * 100) + '%', background: 'var(--color-primary)', borderRadius: '100px', transition: 'width 0.5s ease' }} />
                    </div>
                  </Card>
                </div>
              ))}
            </div>
          )}

          <Card padding="md" variant="elevated">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
              <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-heading)', margin: 0 }}>Leave Applications</h3>
              <div style={{ display: 'flex', gap: '4px', background: 'var(--color-light)', borderRadius: '8px', padding: '2px' }}>
                {tabs.map(tab => (
                  <button key={tab} onClick={() => setActiveTab(tab)}
                    style={{
                      padding: '6px 14px', borderRadius: '6px', border: 'none', cursor: 'pointer',
                      fontSize: '13px', fontWeight: 600,
                      background: activeTab === tab ? 'var(--color-surface)' : 'transparent',
                      color: activeTab === tab ? 'var(--color-text-primary)' : 'var(--color-text-secondary)',
                      boxShadow: activeTab === tab ? '0 1px 3px rgba(0,0,0,0.08)' : 'none',
                      transition: 'all 0.15s',
                    }}
                  >{tab}</button>
                ))}
              </div>
            </div>
            {filteredApps.length === 0 ? (
              <EmptyState title="No applications found" description={activeTab === 'All' ? "No leave applications yet." : `No ${activeTab.toLowerCase()} applications.`} />
            ) : (
              <div style={{ overflowX: 'auto', borderRadius: '8px' }}>
                <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                  <thead>
                    <tr style={{ borderBottom: '2px solid var(--color-border)', background: 'var(--color-light)' }}>
                      {['Employee', 'Type', 'Dates', 'Days', 'Status'].map(h => (
                        <th key={h} style={{ padding: '11px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {filteredApps.map((a: any, i: number) => (
                      <tr key={a.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                        onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-primary-light)' }}
                        onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent' }}
                      >
                        <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{a.employeeName || a.name || '—'}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{a.leaveType || a.type || '—'}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-secondary)' }}>{a.startDate ? `${a.startDate}${a.endDate ? ' - ' + a.endDate : ''}` : a.dates || '—'}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{a.days || '—'}</td>
                        <td style={{ padding: '12px 16px' }}><Badge variant={a.status === 'Approved' ? 'success' : a.status === 'Rejected' ? 'error' : 'warning'} dot>{a.status}</Badge></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </Card>
        </>
      )}
    </div>
  );
}
