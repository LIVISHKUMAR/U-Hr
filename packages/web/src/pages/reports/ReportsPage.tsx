import React, { useState } from 'react';
import { Card, Badge, Select, Input, Button } from '@uhr/design-system';
import { useReportSummary, useReportDefinitions, useEmployeeReport, useLeaveReport, useAttendanceReport, useAuditReport } from '../../hooks/useReports';

function Card2({ title, value, sub }: { title: string; value: any; sub?: string }) {
  return (
    <Card padding="md">
      <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '4px' }}>{title}</div>
      <div style={{ fontSize: '26px', fontWeight: 700, color: 'var(--color-text-primary)' }}>{value ?? '-'}</div>
      {sub && <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>{sub}</div>}
    </Card>
  );
}

function BarChart({ data }: { data: Array<{ label: string; value: number }> }) {
  if (!data || data.length === 0) return <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>No data.</div>;
  const max = Math.max(...data.map(d => d.value), 1);
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
      {data.map((d, i) => (
        <div key={i} style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '12px' }}>
          <div style={{ width: '120px', color: 'var(--color-text-secondary)' }}>{d.label}</div>
          <div style={{ flex: 1, background: 'var(--color-bg-secondary, #f5f5f5)', height: '16px', borderRadius: '3px', overflow: 'hidden' }}>
            <div style={{ width: ((d.value / max) * 100) + '%', background: 'var(--color-primary, #3b82f6)', height: '100%' }} />
          </div>
          <div style={{ width: '40px', textAlign: 'right', fontWeight: 600 }}>{d.value}</div>
        </div>
      ))}
    </div>
  );
}

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function ReportsPage() {
  const [module, setModule] = useState('summary');
  const [fromDate, setFromDate] = useState(new Date(new Date().getFullYear(), 0, 1).toISOString().slice(0, 10));
  const [toDate, setToDate] = useState(new Date().toISOString().slice(0, 10));
  const params = { fromDate, toDate };

  const { data: summary, isLoading: loadingSummary, dataUpdatedAt } = useReportSummary();
  const { data: definitions } = useReportDefinitions();
  const { data: empReport } = useEmployeeReport(module === 'employees' ? params : undefined);
  const { data: leaveReport } = useLeaveReport(module === 'leave' ? params : undefined);
  const { data: attReport } = useAttendanceReport(module === 'attendance' ? params : undefined);
  const { data: auditReport } = useAuditReport(module === 'audit' ? params : undefined);

  const source = (summary as any)?.source || 'fallback';
  const defs = (definitions as any) || [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Reports & Analytics</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
            Cross-module reports aggregating live data from all HRIS services
          </p>
        </div>
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
          <Badge variant={source === 'live' ? 'success' : 'warning'}>Source: {source}</Badge>
          <span style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>
            Updated: {dataUpdatedAt ? new Date(dataUpdatedAt).toLocaleTimeString() : '-'}
          </span>
        </div>
      </div>

      <Card padding="md" style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', gap: '8px', alignItems: 'center', flexWrap: 'wrap' }}>
          <Select
            value={module}
            onChange={(e: any) => setModule(e.target.value)}
            options={[
              { value: 'summary', label: 'Executive Summary' },
              { value: 'employees', label: 'Employees' },
              { value: 'leave', label: 'Leave' },
              { value: 'attendance', label: 'Attendance' },
              { value: 'audit', label: 'Audit Log' },
            ]}
          />
          {module !== 'summary' && (
            <>
              <Input type="date" value={fromDate} onChange={(e: any) => setFromDate(e.target.value)} />
              <Input type="date" value={toDate} onChange={(e: any) => setToDate(e.target.value)} />
              <Button size="sm" variant="outline" onClick={() => window.location.reload()}>Refresh</Button>
            </>
          )}
        </div>
      </Card>

      {module === 'summary' && (
        <div>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '12px', marginBottom: '16px' }}>
            <Card2 title="Total Employees" value={(summary as any)?.employees?.total} sub="Active workforce" />
            <Card2 title="On Leave Today" value={(summary as any)?.leave?.onLeaveToday} sub="Approved today" />
            <Card2 title="Present Today" value={(summary as any)?.attendance?.presentToday} sub="Checked in" />
            <Card2 title="Open Approvals" value={(summary as any)?.approvals?.open} sub="Awaiting decision" />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
            <Card padding="md">
              <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Leave Distribution by Type</h3>
              <BarChart data={(summary as any)?.leave?.byType || []} />
            </Card>
            <Card padding="md">
              <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Attendance Status</h3>
              <BarChart data={(summary as any)?.attendance?.byStatus || []} />
            </Card>
          </div>

          <Card padding="md" style={{ marginTop: '16px' }}>
            <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Available Report Definitions</h3>
            {defs.length > 0 ? (
              <table style={tableStyle}>
                <thead>
                  <tr>
                    <th style={thStyle}>Code</th>
                    <th style={thStyle}>Name</th>
                    <th style={thStyle}>Module</th>
                    <th style={thStyle}>Format</th>
                  </tr>
                </thead>
                <tbody>
                  {defs.map((d: any) => (
                    <tr key={d.code} style={{ borderTop: '1px solid var(--color-border)' }}>
                      <td style={tdStyle}><code>{d.code}</code></td>
                      <td style={tdStyle}>{d.name}</td>
                      <td style={tdStyle}><Badge variant="neutral">{d.module}</Badge></td>
                      <td style={tdStyle}>{d.format}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            ) : (
              <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>No report definitions configured.</div>
            )}
          </Card>
        </div>
      )}

      {module === 'employees' && empReport && (
        <Card padding="none">
          <div style={{ padding: '14px', borderBottom: '1px solid var(--color-border)' }}>
            <h3 style={{ fontSize: '14px', fontWeight: 600 }}>Employee Report</h3>
          </div>
          <pre style={{ padding: '14px', margin: 0, fontSize: '12px', overflow: 'auto', maxHeight: '500px' }}>
            {JSON.stringify(empReport, null, 2)}
          </pre>
        </Card>
      )}
      {module === 'leave' && leaveReport && (
        <Card padding="none">
          <div style={{ padding: '14px', borderBottom: '1px solid var(--color-border)' }}>
            <h3 style={{ fontSize: '14px', fontWeight: 600 }}>Leave Report</h3>
          </div>
          <pre style={{ padding: '14px', margin: 0, fontSize: '12px', overflow: 'auto', maxHeight: '500px' }}>
            {JSON.stringify(leaveReport, null, 2)}
          </pre>
        </Card>
      )}
      {module === 'attendance' && attReport && (
        <Card padding="none">
          <div style={{ padding: '14px', borderBottom: '1px solid var(--color-border)' }}>
            <h3 style={{ fontSize: '14px', fontWeight: 600 }}>Attendance Report</h3>
          </div>
          <pre style={{ padding: '14px', margin: 0, fontSize: '12px', overflow: 'auto', maxHeight: '500px' }}>
            {JSON.stringify(attReport, null, 2)}
          </pre>
        </Card>
      )}
      {module === 'audit' && auditReport && (
        <Card padding="none">
          <div style={{ padding: '14px', borderBottom: '1px solid var(--color-border)' }}>
            <h3 style={{ fontSize: '14px', fontWeight: 600 }}>Audit Report</h3>
          </div>
          <pre style={{ padding: '14px', margin: 0, fontSize: '12px', overflow: 'auto', maxHeight: '500px' }}>
            {JSON.stringify(auditReport, null, 2)}
          </pre>
        </Card>
      )}
    </div>
  );
}
