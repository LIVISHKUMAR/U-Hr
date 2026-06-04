import React from 'react';
import { Card, Button, Badge, Table, Thead, Tbody, Tr, Th, Td, Tabs, TabList, Tab, TabPanel } from '@uhr/design-system';
import { useBenefitPlans, useBenefitClaims } from '../../hooks/useBenefits';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

function ShieldIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" />
    </svg>
  );
}

function ClipboardIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="18" height="18" rx="2" ry="2" /><line x1="3" y1="9" x2="21" y2="9" /><line x1="9" y1="21" x2="9" y2="9" />
    </svg>
  );
}

const statusVariant: Record<string, 'success' | 'warning' | 'info' | 'neutral'> = { Approved: 'success', Pending: 'warning', Processing: 'info' };

export default function BenefitsPage() {
  const { data: plansData, isLoading: plansLoading, error: plansError, refetch: refetchPlans } = useBenefitPlans();
  const { data: claimsData, isLoading: claimsLoading, error: claimsError, refetch: refetchClaims } = useBenefitClaims();

  const plans = Array.isArray(plansData) ? plansData : plansData?.content ?? [];
  const claims = Array.isArray(claimsData) ? claimsData : claimsData?.content ?? [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Benefits Management</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage benefit plans, claims, and open enrollment</p>
        </div>
        <Button>Configure Plan</Button>
      </div>
      <Tabs defaultTab="plans">
        <TabList>
          <Tab id="plans">Benefit Plans</Tab>
          <Tab id="claims">Claims</Tab>
          <Tab id="enrollment">Open Enrollment</Tab>
        </TabList>
        <TabPanel id="plans">
          {plansLoading ? (
            <LoadingTable rows={4} cols={4} />
          ) : plansError ? (
            <ErrorState message="Failed to load benefit plans." onRetry={refetchPlans} />
          ) : plans.length === 0 ? (
            <EmptyState title="No Benefit Plans" description="Configure benefit plans for your organization." />
          ) : (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
              {plans.map((b: any) => (
                <Card key={b.id || b.name} variant="elevated" padding="md" isInteractive>
                  <div style={{ display: 'flex', alignItems: 'flex-start', gap: '12px', marginBottom: '12px' }}>
                    <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: 'var(--color-primary-light)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--color-primary)', flexShrink: 0 }}>
                      <ShieldIcon />
                    </div>
                    <div style={{ flex: 1 }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                        <h4 style={{ fontSize: '15px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>{b.name || '—'}</h4>
                        <Badge variant="info">{b.type || '—'}</Badge>
                      </div>
                      <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginTop: '2px' }}>Provider: {b.provider || '—'}</div>
                    </div>
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '13px', paddingTop: '12px', borderTop: '1px solid var(--color-border)' }}>
                    <div>
                      <span style={{ color: 'var(--color-text-secondary)' }}>Enrolled</span>
                      <div style={{ fontWeight: 600, color: 'var(--color-text-primary)' }}>{b.enrolled?.toLocaleString() ?? '—'}</div>
                    </div>
                    <div style={{ textAlign: 'right' }}>
                      <span style={{ color: 'var(--color-text-secondary)' }}>Premium</span>
                      <div style={{ fontWeight: 600, color: 'var(--color-primary)' }}>{b.premium || '—'}</div>
                    </div>
                  </div>
                </Card>
              ))}
            </div>
          )}
        </TabPanel>
        <TabPanel id="claims">
          <Card padding="none" variant="default">
            {claimsLoading ? (
              <LoadingTable rows={5} cols={5} />
            ) : claimsError ? (
              <ErrorState message="Failed to load benefit claims." onRetry={refetchClaims} />
            ) : claims.length === 0 ? (
              <EmptyState title="No Claims Found" description="No benefit claims have been submitted yet." />
            ) : (
              <Table variant="striped" isHoverable>
                <Thead>
                  <Tr>
                    <Th>Employee</Th>
                    <Th>Type</Th>
                    <Th>Amount</Th>
                    <Th>Submitted</Th>
                    <Th>Status</Th>
                  </Tr>
                </Thead>
                <Tbody>
                  {claims.map((c: any, i: number) => (
                    <Tr key={c.id ?? i} isStriped={i % 2 === 0}>
                      <Td><span style={{ fontWeight: 500 }}>{c.employeeName || '—'}</span></Td>
                      <Td>{c.type || '—'}</Td>
                      <Td style={{ fontWeight: 600 }}>{c.amount || '—'}</Td>
                      <Td>{c.submittedDate || '—'}</Td>
                      <Td><Badge variant={statusVariant[c.status] || 'neutral'} dot>{c.status || '—'}</Badge></Td>
                    </Tr>
                  ))}
                </Tbody>
              </Table>
            )}
          </Card>
        </TabPanel>
        <TabPanel id="enrollment">
          <Card padding="md" variant="default">
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '12px' }}>
              <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: 'var(--color-info-bg)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--color-info)' }}>
                <ClipboardIcon />
              </div>
              <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Open Enrollment</h3>
            </div>
            <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', lineHeight: '1.6' }}>
              Open enrollment period management. Configure enrollment windows, plan changes, and employee elections for the upcoming benefit year.
            </p>
          </Card>
        </TabPanel>
      </Tabs>
    </div>
  );
}
