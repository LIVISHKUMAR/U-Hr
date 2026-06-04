import React from 'react';
import { Card, Button, Badge, Table, Thead, Tbody, Tr, Th, Td, Tabs, TabList, Tab, TabPanel } from '@uhr/design-system';
import { useComplianceItems, useComplianceGrievances } from '../../hooks/useCompliance';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

function CheckCircleIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" /><polyline points="22 4 12 14.01 9 11.01" />
    </svg>
  );
}

function AlertTriangleIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" /><line x1="12" y1="9" x2="12" y2="13" /><line x1="12" y1="17" x2="12.01" y2="17" />
    </svg>
  );
}

function MessageCircleIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
    </svg>
  );
}

const statConfigs = [
  { label: 'PF Compliance', color: 'var(--color-success)', Icon: CheckCircleIcon, getValue: (d: any) => d?.pfCompliance ?? '—' },
  { label: 'ESI Compliance', color: 'var(--color-success)', Icon: CheckCircleIcon, getValue: (d: any) => d?.esiCompliance ?? '—' },
  { label: 'TDS Compliance', color: 'var(--color-warning)', Icon: AlertTriangleIcon, getValue: (d: any) => d?.tdsCompliance ?? '—' },
  { label: 'Open Grievances', color: 'var(--color-info)', Icon: MessageCircleIcon, getValue: (d: any) => d?.openGrievances ?? '—' },
];

export default function CompliancePage() {
  const { data: itemsData, isLoading: itemsLoading, error: itemsError, refetch: refetchItems } = useComplianceItems();
  const { data: grievancesData, isLoading: grievancesLoading, error: grievancesError, refetch: refetchGrievances } = useComplianceGrievances();

  const filings = Array.isArray(itemsData) ? itemsData : itemsData?.content ?? [];
  const grievances = Array.isArray(grievancesData) ? grievancesData : grievancesData?.content ?? [];
  const dashboard = itemsData && !Array.isArray(itemsData) ? itemsData : null;

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Compliance & Legal</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Track statutory filings, grievances, compliance deadlines, and legal actions</p>
        </div>
        <Button>New Filing</Button>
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
      <Tabs defaultTab="filings">
        <TabList>
          <Tab id="filings">Statutory Filings</Tab>
          <Tab id="grievances">Grievances</Tab>
          <Tab id="policies">Policies</Tab>
          <Tab id="posh">POSH</Tab>
        </TabList>
        <TabPanel id="filings">
          <Card padding="none" variant="default">
            {itemsLoading ? (
              <LoadingTable rows={5} cols={5} />
            ) : itemsError ? (
              <ErrorState message="Failed to load compliance filings." onRetry={refetchItems} />
            ) : filings.length === 0 ? (
              <EmptyState title="No Filings Found" description="No statutory filings have been recorded yet." />
            ) : (
              <Table variant="striped" isHoverable>
                <Thead>
                  <Tr>
                    <Th>Filing</Th>
                    <Th>Type</Th>
                    <Th>Due Date</Th>
                    <Th>Status</Th>
                    <Th>Action</Th>
                  </Tr>
                </Thead>
                <Tbody>
                  {filings.map((f: any, i: number) => (
                    <Tr key={f.id ?? i} isStriped={i % 2 === 0}>
                      <Td style={{ fontWeight: 600 }}>{f.name || '—'}</Td>
                      <Td><Badge variant="neutral">{f.type || '—'}</Badge></Td>
                      <Td>{f.dueDate || '—'}</Td>
                      <Td><Badge variant={f.status === 'Filed' ? 'success' : 'warning'} dot>{f.status || '—'}</Badge></Td>
                      <Td><Button size="sm" variant="ghost">{f.status === 'Filed' ? 'View' : 'File Now'}</Button></Td>
                    </Tr>
                  ))}
                </Tbody>
              </Table>
            )}
          </Card>
        </TabPanel>
        <TabPanel id="grievances">
          <Card padding="none" variant="default">
            {grievancesLoading ? (
              <LoadingTable rows={5} cols={5} />
            ) : grievancesError ? (
              <ErrorState message="Failed to load grievances." onRetry={refetchGrievances} />
            ) : grievances.length === 0 ? (
              <EmptyState title="No Grievances" description="No grievances have been filed." />
            ) : (
              <Table variant="striped" isHoverable>
                <Thead>
                  <Tr>
                    <Th>ID</Th>
                    <Th>Type</Th>
                    <Th>Submitted</Th>
                    <Th>Status</Th>
                    <Th>Action</Th>
                  </Tr>
                </Thead>
                <Tbody>
                  {grievances.map((g: any, i: number) => (
                    <Tr key={g.id ?? i} isStriped={i % 2 === 0}>
                      <Td style={{ fontWeight: 600 }}>{g.id || '—'}</Td>
                      <Td>{g.type || '—'}</Td>
                      <Td>{g.submittedDate || '—'}</Td>
                      <Td><Badge variant={g.status === 'Resolved' ? 'success' : g.status === 'Escalated' ? 'error' : 'warning'}>{g.status || '—'}</Badge></Td>
                      <Td><Button size="sm" variant="ghost">View</Button></Td>
                    </Tr>
                  ))}
                </Tbody>
              </Table>
            )}
          </Card>
        </TabPanel>
        <TabPanel id="policies">
          <Card padding="md" variant="default">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '12px', color: 'var(--color-text-primary)' }}>Company Policies</h3>
            <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', lineHeight: '1.6' }}>
              Policy documents are managed through the compliance module. Upload and track versioned policy documents here.
            </p>
          </Card>
        </TabPanel>
        <TabPanel id="posh">
          <Card padding="md" variant="default">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '12px', color: 'var(--color-text-primary)' }}>POSH Committee</h3>
            <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', lineHeight: '1.6' }}>
              Internal Complaints Committee (ICC) members, awareness sessions, training completion rates, and case tracking for prevention of sexual harassment.
            </p>
          </Card>
        </TabPanel>
      </Tabs>
    </div>
  );
}
