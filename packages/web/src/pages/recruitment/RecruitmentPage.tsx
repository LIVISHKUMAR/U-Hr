import React from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { useRequisitions, useCandidates } from '../../hooks/useRecruitment';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

const stageVariant: Record<string, 'success' | 'warning' | 'info' | 'neutral'> = { Offer: 'success', Interview: 'info', Screening: 'warning', Applied: 'neutral', Hired: 'success', Rejected: 'neutral' };

export default function RecruitmentPage() {
  const { data: reqData, isLoading: reqLoading, error: reqError, refetch: refetchReq } = useRequisitions();
  const { data: candData, isLoading: candLoading, error: candError, refetch: refetchCand } = useCandidates();
  const reqs = Array.isArray(reqData) ? reqData : reqData?.content ?? [];
  const candidates = Array.isArray(candData) ? candData : candData?.content ?? [];

  const openPositions = reqs.filter((r: any) => r.status === 'Open').reduce((s: number, r: any) => s + (r.vacancies ?? 0), 0);
  const interviewsThisWeek = candidates.filter((c: any) => c.status === 'Interview').length;
  const offersExtended = candidates.filter((c: any) => c.status === 'Offer').length;

  const kpis = [
    { l: 'Open Positions', v: String(openPositions), c: 'var(--color-primary)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><rect x="2" y="5" width="16" height="12" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 10h16" stroke="currentColor" strokeWidth="1.5"/></svg> },
    { l: 'Active Candidates', v: String(candidates.length), c: 'var(--color-info)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M1 18v-2a4 4 0 014-4h4a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
    { l: 'Interviews This Week', v: String(interviewsThisWeek), c: 'var(--color-warning)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><rect x="2" y="3" width="16" height="15" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 8h16" stroke="currentColor" strokeWidth="1.5"/></svg> },
    { l: 'Offers Extended', v: String(offersExtended), c: 'var(--color-success)', icon: <svg width="20" height="20" viewBox="0 0 20 20" fill="none"><path d="M10 5v12M4 10h12" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg> },
  ];

  return (
    <div style={{ animation: 'slideUp 0.3s ease', display: 'flex', flexDirection: 'column', gap: '24px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Recruitment & Hiring</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage job requisitions, candidates, and hiring pipelines</p>
        </div>
        <Button>New Job Requisition</Button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(240px, 1fr))', gap: '16px' }}>
        {kpis.map((s, i) => (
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

      <Card padding="md" variant="elevated">
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-heading)' }}>Active Job Requisitions</h3>
        {reqLoading ? <LoadingTable rows={5} cols={6} /> : reqError ? (
          <ErrorState message="Failed to load requisitions." onRetry={refetchReq} />
        ) : reqs.length === 0 ? (
          <EmptyState title="No requisitions" description="No job requisitions found." icon={<svg width="24" height="24" viewBox="0 0 20 20" fill="none"><rect x="2" y="5" width="16" height="12" rx="2" stroke="currentColor" strokeWidth="1.5"/></svg>} />
        ) : (
          <div style={{ overflowX: 'auto', borderRadius: '8px' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid var(--color-border)', background: 'var(--color-light)' }}>
                  {['Position', 'Department', 'Vacancies', 'Applicants', 'Posted', 'Status'].map(h => (
                    <th key={h} style={{ padding: '11px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {reqs.map((r: any, i: number) => (
                  <tr key={r.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                    onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-primary-light)' }}
                    onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent' }}
                  >
                    <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{r.title || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-secondary)' }}>{r.department || r.dept || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{r.vacancies ?? '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{r.applicantsCount ?? r.applicants ?? '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-tertiary)' }}>{r.postedDate || r.posted || '—'}</td>
                    <td style={{ padding: '12px 16px' }}><Badge variant={r.status === 'Open' ? 'success' : 'warning'} dot>{r.status}</Badge></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>

      <Card padding="md" variant="elevated">
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-heading)' }}>Recent Candidates</h3>
        {candLoading ? <LoadingTable rows={5} cols={4} /> : candError ? (
          <ErrorState message="Failed to load candidates." onRetry={refetchCand} />
        ) : candidates.length === 0 ? (
          <EmptyState title="No candidates" description="No candidates found." icon={<svg width="24" height="24" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M1 18v-2a4 4 0 014-4h4a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>} />
        ) : (
          <div style={{ overflowX: 'auto', borderRadius: '8px' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse' }}>
              <thead>
                <tr style={{ borderBottom: '2px solid var(--color-border)', background: 'var(--color-light)' }}>
                  {['Name', 'Role', 'Source', 'Stage'].map(h => (
                    <th key={h} style={{ padding: '11px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {candidates.map((c: any, i: number) => (
                  <tr key={c.id || i} style={{ borderBottom: '1px solid var(--color-border)', transition: 'background 0.1s' }}
                    onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-primary-light)' }}
                    onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent' }}
                  >
                    <td style={{ padding: '12px 16px', fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{c.name || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-secondary)' }}>{c.jobTitle || c.role || '—'}</td>
                    <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{c.source || '—'}</td>
                    <td style={{ padding: '12px 16px' }}><Badge variant={stageVariant[c.status || c.stage] || 'neutral'} size="sm">{c.status || c.stage || '—'}</Badge></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </Card>
    </div>
  );
}
