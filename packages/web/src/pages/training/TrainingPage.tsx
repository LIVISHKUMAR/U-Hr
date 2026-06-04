import React from 'react';
import { Card, Button, Badge, Table, Thead, Tbody, Tr, Th, Td } from '@uhr/design-system';
import { useTrainingPrograms, useTrainingCourses } from '../../hooks/useTraining';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

function BookOpenIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z" /><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z" />
    </svg>
  );
}

function UsersIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" />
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

function AwardIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="8" r="7" /><polyline points="8.21 13.89 7 23 12 20 17 23 15.79 13.88" />
    </svg>
  );
}

const statConfigs = [
  { label: 'Active Programs', color: 'var(--color-primary)', Icon: BookOpenIcon, getValue: (d: any) => d?.activePrograms ?? '—' },
  { label: 'Total Enrolled', color: 'var(--color-info)', Icon: UsersIcon, getValue: (d: any) => d?.totalEnrolled ?? '—' },
  { label: 'Hours Completed', color: 'var(--color-success)', Icon: ClockIcon, getValue: (d: any) => d?.hoursCompleted ?? '—' },
  { label: 'Certificates Issued', color: 'var(--color-warning)', Icon: AwardIcon, getValue: (d: any) => d?.certificatesIssued ?? '—' },
];

export default function TrainingPage() {
  const { data: programsData, isLoading: programsLoading, error: programsError, refetch: refetchPrograms } = useTrainingPrograms();
  const { data: coursesData, isLoading: coursesLoading, error: coursesError, refetch: refetchCourses } = useTrainingCourses();

  const programs = Array.isArray(programsData) ? programsData : programsData?.content ?? [];
  const courses = Array.isArray(coursesData) ? coursesData : coursesData?.content ?? [];
  const dashboard = programsData && !Array.isArray(programsData) ? programsData : null;

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Training & Development</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage training programs, LMS courses, and certifications</p>
        </div>
        <Button>New Training Program</Button>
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
      <Card padding="none" variant="default" style={{ marginBottom: '20px' }}>
        {programsLoading ? (
          <LoadingTable rows={5} cols={6} />
        ) : programsError ? (
          <ErrorState message="Failed to load training programs." onRetry={refetchPrograms} />
        ) : programs.length === 0 ? (
          <EmptyState title="No Training Programs" description="Create your first training program to get started." />
        ) : (
          <Table variant="striped" isHoverable>
            <Thead>
              <Tr>
                <Th>Program</Th>
                <Th>Trainer</Th>
                <Th>Mode</Th>
                <Th>Schedule</Th>
                <Th>Enrolled</Th>
                <Th>Status</Th>
              </Tr>
            </Thead>
            <Tbody>
              {programs.map((p: any, i: number) => (
                <Tr key={p.id ?? i} isStriped={i % 2 === 0}>
                  <Td><span style={{ fontWeight: 500 }}>{p.name || '—'}</span></Td>
                  <Td>{p.trainer || '—'}</Td>
                  <Td>{p.mode || '—'}</Td>
                  <Td>{p.startDate || '—'} - {p.endDate || '—'}</Td>
                  <Td>{p.enrolled ?? 0}/{p.maxEnrolled ?? '—'}</Td>
                  <Td><Badge variant={p.status === 'Active' ? 'success' : p.status === 'Upcoming' ? 'info' : 'neutral'} dot>{p.status || '—'}</Badge></Td>
                </Tr>
              ))}
            </Tbody>
          </Table>
        )}
      </Card>
      <Card padding="md" variant="elevated">
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>LMS - Course Library</h3>
        {coursesLoading ? (
          <LoadingTable rows={5} cols={3} />
        ) : coursesError ? (
          <ErrorState message="Failed to load courses." onRetry={refetchCourses} />
        ) : courses.length === 0 ? (
          <EmptyState title="No Courses Available" description="Add courses to your LMS library." />
        ) : (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '12px' }}>
            {courses.map((c: any) => (
              <div key={c.id || c.title} style={{
                padding: '16px', border: '1px solid var(--color-border)', borderRadius: '10px',
                transition: 'all 0.2s ease', cursor: 'pointer',
              }}
                onMouseEnter={e => { e.currentTarget.style.borderColor = 'var(--color-primary)'; e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.08)'; e.currentTarget.style.transform = 'translateY(-2px)'; }}
                onMouseLeave={e => { e.currentTarget.style.borderColor = 'var(--color-border)'; e.currentTarget.style.boxShadow = 'none'; e.currentTarget.style.transform = 'none'; }}
              >
                <div style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', marginBottom: '4px' }}>{c.title || '—'}</div>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', color: 'var(--color-text-secondary)' }}>
                  <Badge variant="neutral" size="sm">{c.category || '—'}</Badge>
                  <span>{c.duration || '—'}</span>
                </div>
              </div>
            ))}
          </div>
        )}
      </Card>
    </div>
  );
}
