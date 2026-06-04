import React from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { usePayrollRuns } from '../../hooks/usePayroll';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

export default function PayrollPage() {
  const { data, isLoading, error, refetch } = usePayrollRuns();
  const payroll = Array.isArray(data) ? data : data?.content ?? [];

  const totalGross = payroll.reduce((s: number, p: any) => s + (p.grossSalary ?? 0), 0);
  const totalDed = payroll.reduce((s: number, p: any) => s + (p.totalDeductions ?? 0), 0);
  const totalNet = payroll.reduce((s: number, p: any) => s + (p.netPay ?? 0), 0);
  const avgSalary = payroll.length ? Math.round(totalNet / payroll.length) : 0;
  const processingCount = payroll.filter((p: any) => p.status === 'Draft' || p.status === 'Processed').length;

  const stats = [
    { l: 'Total Payroll', v: `$${totalNet.toLocaleString()}`, c: 'var(--color-primary)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M10 6v8M7 9c0-1.1.7-2 3-2s3 .9 3 2-1.3 2-3 2-3 .9-3 2 1.3 2 3 2 3-.9 3-2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { l: 'Avg Salary', v: `$${avgSalary.toLocaleString()}`, c: 'var(--color-info)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M2 17h16" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><path d="M5 13V9M10 13V5M15 13v-3" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { l: 'Processing', v: String(processingCount), c: 'var(--color-warning)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="2.5" stroke="currentColor" strokeWidth="1.5"/><path d="M10 1.5v2M10 16.5v2M1.5 10h2M16.5 10h2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { l: 'YTD Total', v: `$${totalGross.toLocaleString()}`, c: 'var(--color-success)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><rect x="2" y="3" width="16" height="15" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 7h16" stroke="currentColor" strokeWidth="1.5"/></svg> },
  ];

  return (
    <div style={{ animation: 'slideUp 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Payroll Management</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage salary processing, payslips, and deductions</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline">Generate Payslips</Button>
          <Button>Run Payroll</Button>
        </div>
      </div>

      {isLoading ? <LoadingTable rows={3} cols={4} /> : error ? (
        <ErrorState message="Failed to load payroll data." onRetry={refetch} />
      ) : (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '16px' }}>
            {stats.map((s, i) => (
              <div key={s.l} style={{ animation: `slideUp 0.3s ease ${i * 0.05}s both` }}>
                <Card variant="elevated" padding="md">
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '12px' }}>
                    <div style={{ width: 40, height: 40, borderRadius: '12px', backgroundColor: s.c, display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#fff' }}>{s.icon}</div>
                  </div>
                  <div style={{ fontSize: '28px', fontWeight: 700, color: s.c, fontFamily: 'var(--font-family-heading)', lineHeight: 1.1, marginBottom: '4px' }}>{s.v}</div>
                  <div style={{ fontSize: '14px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{s.l}</div>
                </Card>
              </div>
            ))}
          </div>

          {payroll.length === 0 ? (
            <EmptyState title="No payroll records" description="No payroll runs have been processed yet." icon={<svg width="24" height="24" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="7" stroke="currentColor" strokeWidth="1.5"/><path d="M10 6v8" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>} />
          ) : (
            <Card padding="none" variant="default">
              <div style={{ overflowX: 'auto', borderRadius: '12px' }}>
                <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                  <thead>
                    <tr style={{ borderBottom: '2px solid var(--color-border)', background: 'var(--color-light)' }}>
                      {['Employee', 'Period', 'Gross Salary', 'Deductions', 'Net Pay', 'Status'].map(h => (
                        <th key={h} style={{ padding: '11px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                      ))}
                    </tr>
                  </thead>
                  <tbody>
                    {payroll.map((p: any, i: number) => (
                      <tr key={p.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                        onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-primary-light)' }}
                        onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent' }}
                      >
                        <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{p.employeeName || p.name || '—'}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-secondary)' }}>{p.period || '—'}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>${(p.grossSalary || p.gross || 0).toLocaleString()}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-error)' }}>${(p.totalDeductions || p.deductions || 0).toLocaleString()}</td>
                        <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 600, color: 'var(--color-success)' }}>${(p.netPay || p.net || 0).toLocaleString()}</td>
                        <td style={{ padding: '12px 16px' }}><Badge variant={p.status === 'Paid' ? 'success' : p.status === 'Processed' ? 'info' : 'neutral'} dot>{p.status}</Badge></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </Card>
          )}
        </>
      )}
    </div>
  );
}
