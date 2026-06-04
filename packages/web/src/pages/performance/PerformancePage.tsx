import React from 'react';
import { Card, Button, Badge, Table, Thead, Tbody, Tr, Th, Td, Tabs, TabList, Tab, TabPanel } from '@uhr/design-system';
import { useGoals, useAppraisals } from '../../hooks/usePerformance';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

export default function PerformancePage() {
  const { data: goalsData, isLoading: goalsLoading, error: goalsError, refetch: refetchGoals } = useGoals();
  const { data: appData, isLoading: appLoading, error: appError, refetch: refetchApp } = useAppraisals();
  const goals = Array.isArray(goalsData) ? goalsData : goalsData?.content ?? [];
  const appraisals = Array.isArray(appData) ? appData : appData?.content ?? [];

  const onTrackGoals = goals.filter((g: any) => g.status === 'On Track' || g.status === 'on_track').length;
  const completedGoals = goals.filter((g: any) => g.status === 'Achieved' || g.status === 'achieved').length;
  const atRiskGoals = goals.filter((g: any) => g.status === 'At Risk' || g.status === 'at_risk').length;
  const pendingReviews = appraisals.filter((a: any) => a.status === 'Pending' || a.status === 'pending').length;

  const kpis = [
    { l: 'Goals on Track', v: String(onTrackGoals), c: 'var(--color-success)' },
    { l: 'Completed', v: String(completedGoals), c: 'var(--color-info)' },
    { l: 'At Risk', v: String(atRiskGoals), c: 'var(--color-warning)' },
    { l: 'Pending Reviews', v: String(pendingReviews), c: 'var(--color-primary)' },
  ];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Performance Management</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Track goals, appraisals, feedback, and performance improvement</p>
        </div>
        <Button>New Appraisal Cycle</Button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        {kpis.map((s, i) => (
          <Card key={s.l} variant="elevated" padding="md">
            <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)', fontWeight: 500, marginBottom: '8px' }}>{s.l}</div>
            <div style={{ fontSize: '28px', fontWeight: 700, color: s.c, fontFamily: 'var(--font-family-heading)', lineHeight: 1 }}>{s.v}</div>
          </Card>
        ))}
      </div>

      <Tabs defaultTab="goals">
        <TabList>
          <Tab id="goals">Goals & OKRs</Tab>
          <Tab id="appraisals">Appraisals</Tab>
        </TabList>
        <TabPanel id="goals">
          {goalsLoading ? <LoadingTable rows={5} cols={5} /> : goalsError ? (
            <ErrorState message="Failed to load goals." onRetry={refetchGoals} />
          ) : goals.length === 0 ? (
            <EmptyState title="No goals found" description="No goals have been set yet." icon={<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10" /><circle cx="12" cy="12" r="6" /><circle cx="12" cy="12" r="2" /></svg>} />
          ) : (
            <Card padding="none" variant="default">
              <Table variant="striped" isHoverable>
                <Thead><Tr><Th>Employee</Th><Th>Goal</Th><Th>Status</Th></Tr></Thead>
                <Tbody>
                  {goals.map((g: any, i: number) => (
                    <Tr key={g.id || i} isStriped={i % 2 === 0}>
                      <Td><span style={{ fontWeight: 500 }}>{g.employeeName || g.employee || '—'}</span></Td>
                      <Td>{g.title || '—'}</Td>
                      <Td><Badge variant={g.status === 'Achieved' ? 'success' : g.status === 'On Track' ? 'info' : 'warning'} dot>{g.status || '—'}</Badge></Td>
                    </Tr>
                  ))}
                </Tbody>
              </Table>
            </Card>
          )}
        </TabPanel>
        <TabPanel id="appraisals">
          {appLoading ? <LoadingTable rows={5} cols={6} /> : appError ? (
            <ErrorState message="Failed to load appraisals." onRetry={refetchApp} />
          ) : appraisals.length === 0 ? (
            <EmptyState title="No appraisals found" description="No appraisal records found." icon={<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><polyline points="14 2 14 8 20 8" /></svg>} />
          ) : (
            <Card padding="none" variant="default">
              <Table variant="striped" isHoverable>
                <Thead><Tr><Th>Employee</Th><Th>Cycle</Th><Th>Rating</Th><Th>Status</Th></Tr></Thead>
                <Tbody>
                  {appraisals.map((a: any, i: number) => (
                    <Tr key={a.id || i} isStriped={i % 2 === 0}>
                      <Td><span style={{ fontWeight: 500 }}>{a.employeeName || a.employee || '—'}</span></Td>
                      <Td>{a.cycle || '—'}</Td>
                      <Td><Badge variant="primary">{a.rating ?? a.finalRating ?? '—'}</Badge></Td>
                      <Td><Badge variant={a.status === 'Approved' ? 'success' : 'warning'}>{a.status || '—'}</Badge></Td>
                    </Tr>
                  ))}
                </Tbody>
              </Table>
            </Card>
          )}
        </TabPanel>
      </Tabs>
    </div>
  );
}
