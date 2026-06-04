import React from 'react';
import { Card, Button, Badge, Table, Thead, Tbody, Tr, Th, Td } from '@uhr/design-system';
import { useSeparationRequests, useSeparationClearance } from '../../hooks/useSeparation';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

function LogOutIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" /><polyline points="16 17 21 12 16 7" /><line x1="21" y1="12" x2="9" y2="12" />
    </svg>
  );
}

function CalendarIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" /><line x1="16" y1="2" x2="16" y2="6" /><line x1="8" y1="2" x2="8" y2="6" /><line x1="3" y1="10" x2="21" y2="10" />
    </svg>
  );
}

function ClockIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" />
    </svg>
  );
}

function TrendingDownIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="23 18 13.5 8.5 8.5 13.5 1 6" /><polyline points="17 18 23 18 23 12" />
    </svg>
  );
}

const statConfigs = [
  { label: 'Active Separations', color: 'var(--color-warning)', Icon: LogOutIcon, getValue: (d: any) => d?.activeSeparations ?? '—' },
  { label: 'This Quarter', color: 'var(--color-info)', Icon: CalendarIcon, getValue: (d: any) => d?.thisQuarter ?? '—' },
  { label: 'Avg Notice Period', color: 'var(--color-primary)', Icon: ClockIcon, getValue: (d: any) => d?.avgNoticePeriod ?? '—' },
  { label: 'Attrition Rate', color: 'var(--color-error)', Icon: TrendingDownIcon, getValue: (d: any) => d?.attritionRate ?? '—' },
];

const statusBadgeVariant: Record<string, 'success' | 'warning' | 'info' | 'error'> = {
  'Cleared': 'success',
  'Notice Period': 'warning',
  'Approved': 'info',
};

const typeBadgeVariant: Record<string, 'info' | 'neutral' | 'error'> = {
  Resignation: 'info',
  Retirement: 'neutral',
  Termination: 'error',
  'End of Contract': 'neutral',
};

export default function SeparationPage() {
  const { data: requestsData, isLoading: requestsLoading, error: requestsError, refetch: refetchRequests } = useSeparationRequests();
  const { data: clearanceData, isLoading: clearanceLoading, error: clearanceError, refetch: refetchClearance } = useSeparationClearance();

  const separations = Array.isArray(requestsData) ? requestsData : requestsData?.content ?? [];
  const clearance = Array.isArray(clearanceData) ? clearanceData : clearanceData?.content ?? [];
  const dashboard = requestsData && !Array.isArray(requestsData) ? requestsData : null;

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Separation & Offboarding</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage resignations, terminations, retirements, and full-and-final settlements</p>
        </div>
        <Button>Initiate Separation</Button>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        {statConfigs.map((s) => (
          <Card key={s.label} variant="elevated" padding="md">
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '12px' }}>
              <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: `${s.color}18`, display: 'flex', alignItems: 'center', justifyContent: 'center', color: s.color, flexShrink: 0 }}>
                <s.Icon />
              </div>
              <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{s.label}</span>
            </div>
            <div style={{ fontSize: '28px', fontWeight: 700, color: s.color, fontFamily: 'var(--font-family-heading)', lineHeight: 1 }}>{s.getValue(dashboard)}</div>
          </Card>
        ))}
      </div>
      <Card padding="none" variant="default" style={{ marginBottom: '16px' }}>
        {requestsLoading ? (
          <LoadingTable rows={5} cols={5} />
        ) : requestsError ? (
          <ErrorState message="Failed to load separation requests." onRetry={refetchRequests} />
        ) : separations.length === 0 ? (
          <EmptyState title="No Separation Requests" description="No active separation requests found." />
        ) : (
          <Table variant="striped" isHoverable>
            <Thead>
              <Tr>
                <Th>Employee</Th>
                <Th>Type</Th>
                <Th>Last Working Day</Th>
                <Th>Status</Th>
                <Th>Actions</Th>
              </Tr>
            </Thead>
            <Tbody>
              {separations.map((s: any, i: number) => (
                <Tr key={s.id ?? i} isStriped={i % 2 === 0}>
                  <Td style={{ fontWeight: 600 }}>{s.employeeName || '—'}</Td>
                  <Td><Badge variant={typeBadgeVariant[s.type] || 'neutral'}>{s.type || '—'}</Badge></Td>
                  <Td>{s.lastWorkingDay || '—'}</Td>
                  <Td><Badge variant={statusBadgeVariant[s.status] || 'info'} dot>{s.status || '—'}</Badge></Td>
                  <Td><div style={{ display: 'flex', gap: '4px' }}><Button size="sm" variant="ghost">FnF</Button><Button size="sm" variant="ghost">Clearance</Button></div></Td>
                </Tr>
              ))}
            </Tbody>
          </Table>
        )}
      </Card>
      <Card padding="md" variant="elevated">
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Clearance Process</h3>
        {clearanceLoading ? (
          <LoadingTable rows={5} cols={2} />
        ) : clearanceError ? (
          <ErrorState message="Failed to load clearance data." onRetry={refetchClearance} />
        ) : clearance.length === 0 ? (
          <EmptyState title="No Clearance Items" description="No clearance processes are currently active." />
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: `repeat(${Math.min(clearance.length, 5)}, 1fr)`, gap: '12px', fontSize: '13px' }}>
            {clearance.map((c: any) => (
              <div key={c.id || c.department} style={{ padding: '12px', border: '1px solid var(--color-border)', borderRadius: '8px', textAlign: 'center' }}>
                <div style={{ fontWeight: 600, marginBottom: '4px', color: 'var(--color-text-primary)' }}>{c.department || '—'}</div>
                <Badge variant={c.status === 'Cleared' ? 'success' : 'warning'} dot>{c.status || '—'}</Badge>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
