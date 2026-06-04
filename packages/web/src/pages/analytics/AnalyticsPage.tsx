import React from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { useAnalyticsDashboard, useAnalyticsMetrics } from '../../hooks/useAnalytics';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

function UsersIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" />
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

function ClockIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" /><polyline points="12 6 12 12 16 14" />
    </svg>
  );
}

function PieChartIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21.21 15.89A10 10 0 1 1 8 2.83" /><path d="M22 12A10 10 0 0 0 12 2v10z" />
    </svg>
  );
}

const kpiConfigs = [
  { label: 'Total Headcount', color: 'var(--color-primary)', Icon: UsersIcon, getValue: (d: any) => d?.totalHeadcount ?? '—', getChange: (d: any) => d?.headcountChange, getTrend: (d: any) => d?.headcountTrend },
  { label: 'Turnover Rate', color: 'var(--color-success)', Icon: TrendingDownIcon, getValue: (d: any) => d?.turnoverRate ?? '—', getChange: (d: any) => d?.turnoverChange, getTrend: (d: any) => d?.turnoverTrend },
  { label: 'Avg Tenure', color: 'var(--color-info)', Icon: ClockIcon, getValue: (d: any) => d?.avgTenure ?? '—', getChange: (d: any) => d?.tenureChange, getTrend: (d: any) => d?.tenureTrend },
  { label: 'Diversity Ratio', color: 'var(--color-warning)', Icon: PieChartIcon, getValue: (d: any) => d?.diversityRatio ?? '—', getChange: (d: any) => d?.diversityChange, getTrend: (d: any) => d?.diversityTrend },
];

export default function AnalyticsPage() {
  const { data: dashboardData, isLoading: dashboardLoading, error: dashboardError, refetch: refetchDashboard } = useAnalyticsDashboard();
  const { data: metricsData, isLoading: metricsLoading, error: metricsError, refetch: refetchMetrics } = useAnalyticsMetrics();

  const headcountTrend = dashboardData?.headcountTrend ?? [];
  const departments = dashboardData?.departments ?? [];
  const months = dashboardData?.months ?? [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Analytics & Reports</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Workforce insights, trends, and data-driven reports</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline">Export Report</Button>
          <Button>Generate Report</Button>
        </div>
      </div>
      {dashboardLoading ? (
        <LoadingTable rows={4} cols={4} />
      ) : dashboardError ? (
        <ErrorState message="Failed to load analytics dashboard." onRetry={refetchDashboard} />
      ) : (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
            {kpiConfigs.map((s) => (
              <Card key={s.label} variant="elevated" padding="md" isInteractive>
                <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '12px' }}>
                  <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: `${s.color}18`, display: 'flex', alignItems: 'center', justifyContent: 'center', color: s.color, flexShrink: 0 }}>
                    <s.Icon />
                  </div>
                  <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{s.label}</span>
                </div>
                <div style={{ fontSize: '28px', fontWeight: 700, color: s.color, fontFamily: 'var(--font-family-heading)', lineHeight: 1 }}>{s.getValue(dashboardData)}</div>
                {s.getChange(dashboardData) && (
                  <Badge variant={s.getTrend(dashboardData) === 'up' ? 'success' : 'warning'} size="sm" style={{ marginTop: '8px' }}>{s.getChange(dashboardData)}</Badge>
                )}
              </Card>
            ))}
          </div>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '20px', marginBottom: '20px' }}>
            <Card padding="md" variant="elevated">
              <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Headcount Trend (12 months)</h3>
              {headcountTrend.length > 0 ? (
                <>
                  <div style={{ height: '200px', display: 'flex', alignItems: 'flex-end', gap: '4px', paddingTop: '24px' }}>
                    {headcountTrend.map((v: number, i: number) => {
                      const min = Math.min(...headcountTrend);
                      const max = Math.max(...headcountTrend);
                      const range = max - min || 1;
                      return (
                        <div key={i} style={{ flex: 1, display: 'flex', flexDirection: 'column', alignItems: 'center', height: '100%', justifyContent: 'flex-end' }}>
                          <div style={{ fontSize: '9px', color: 'var(--color-text-tertiary)', marginBottom: '4px' }}>{v}</div>
                          <div style={{
                            width: '100%', background: 'linear-gradient(180deg, var(--color-primary), var(--color-primary-hover))',
                            height: `${((v - min) / range) * 100}%`, minHeight: '10%',
                            borderRadius: '4px 4px 0 0', transition: 'height 0.5s ease', opacity: 0.85,
                          }} />
                        </div>
                      );
                    })}
                  </div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '8px', fontSize: '11px', color: 'var(--color-text-secondary)' }}>
                    {months.map((m: string) => <span key={m}>{m}</span>)}
                  </div>
                </>
              ) : (
                <EmptyState title="No Trend Data" description="Headcount trend data is not available." />
              )}
            </Card>
            <Card padding="md" variant="elevated">
              <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Department Distribution</h3>
              {departments.length > 0 ? (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
                  {departments.map((d: any) => (
                    <div key={d.name || d.department}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '4px', fontSize: '14px' }}>
                        <span style={{ fontWeight: 500, color: 'var(--color-text-primary)' }}>{d.name || d.department || '—'}</span>
                        <span style={{ color: 'var(--color-text-secondary)' }}>{d.count ?? 0} ({d.percentage ?? 0}%)</span>
                      </div>
                      <div style={{ height: '8px', background: 'var(--color-light)', borderRadius: '100px', overflow: 'hidden' }}>
                        <div style={{ height: '100%', width: `${d.percentage ?? 0}%`, background: `linear-gradient(90deg, ${d.color || 'var(--color-primary)'}, ${d.color || 'var(--color-primary)'}dd)`, borderRadius: '100px', transition: 'width 0.6s ease' }} />
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <EmptyState title="No Department Data" description="Department distribution data is not available." />
              )}
            </Card>
          </div>
          <Card padding="md" variant="default">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Recent Reports</h3>
            {metricsLoading ? (
              <LoadingTable rows={3} cols={3} />
            ) : metricsError ? (
              <ErrorState message="Failed to load metrics." onRetry={refetchMetrics} />
            ) : (
              <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)' }}>
                Generate custom reports from the Analytics dashboard. Headcount, attrition, diversity, and compensation reports available.
              </p>
            )}
          </Card>
        </>
      )}
    </div>
  );
}
