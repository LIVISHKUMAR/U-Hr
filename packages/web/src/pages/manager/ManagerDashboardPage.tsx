import React, { useMemo } from 'react';
import { Card, Badge } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import { useTeamSummary } from '../../hooks/useManager';
import { useOpenApprovals, useMyDelegations } from '../../hooks/useApprovals';
import { useExpiringDocuments } from '../../hooks/useDocuments';

const cardStyle: React.CSSProperties = { padding: '20px', borderRadius: '10px', background: 'var(--color-bg-primary, #fff)', border: '1px solid var(--color-border)', display: 'flex', flexDirection: 'column', gap: '4px' };
const gridStyle: React.CSSProperties = { display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: '16px' };
const bigNum: React.CSSProperties = { fontSize: '32px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)' };
const sub: React.CSSProperties = { fontSize: '12px', color: 'var(--color-text-secondary)', textTransform: 'uppercase', fontWeight: 600, letterSpacing: '0.05em' };

export default function ManagerDashboardPage() {
  const user = useAuthStore(s => s.user);
  const managerId = (user as any)?.employeeId || '00000000-0000-0000-0000-000000000000';

  const { data: summary } = useTeamSummary(managerId);
  const { data: openApprovals } = useOpenApprovals();
  const { data: delegations } = useMyDelegations();
  const { data: expiringDocs } = useExpiringDocuments(30);

  const team = summary?.team || [];
  const todayStr = new Date().toISOString().slice(0, 10);

  const upcomingBirthdays = useMemo(() => team.filter((m: any) => {
    if (!m.dateOfBirth) return false;
    return false; // not included in current Employee response; reserved for future
  }), [team]);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Manager Dashboard</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Team KPIs, pending approvals, and alerts — {todayStr}
        </p>
      </div>

      <div style={gridStyle}>
        <KpiCard label="Team Size"        value={summary?.teamSize ?? '—'} accent="var(--color-primary, #335)" />
        <KpiCard label="Active"           value={summary?.activeHeadcount ?? '—'} accent="var(--color-success, #3a3)" />
        <KpiCard label="Pending Approvals" value={openApprovals?.length ?? 0} accent="var(--color-warning, #ea3)" link="/team/approvals" />
        <KpiCard label="Active Delegations" value={delegations?.filter((d: any) => d.revoked !== true && (!d.expiresAt || new Date(d.expiresAt) > new Date())).length ?? 0} accent="var(--color-primary, #335)" link="/team/approvals" />
        <KpiCard label="On Leave Today"   value={summary?.onLeaveToday ?? 0} accent="var(--color-info, #38c)" />
        <KpiCard label="Late Today"       value={summary?.lateToday ?? 0} accent="var(--color-error, #c33)" />
        <KpiCard label="OT Alerts"        value={summary?.otAlerts ?? 0} accent="var(--color-warning, #ea3)" />
        <KpiCard label="Expiring Docs (30d)" value={expiringDocs?.length ?? 0} accent="var(--color-error, #c33)" link="/admin/documents" />
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '16px', marginTop: '24px' }}>
        <Card padding="md">
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Team Roster</h3>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr>
                <th style={th}>Name</th>
                <th style={th}>Status</th>
                <th style={th}>Joined</th>
              </tr>
            </thead>
            <tbody>
              {team.length === 0 && <tr><td colSpan={3} style={{ ...td, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No direct reports.</td></tr>}
              {team.map((m: any, i: number) => (
                <tr key={m.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={td}><strong>{m.name || '—'}</strong></td>
                  <td style={td}><Badge variant={m.status === 'ACTIVE' ? 'success' : 'neutral'}>{m.status || '—'}</Badge></td>
                  <td style={td}>{m.joinedOn || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>

        <Card padding="md">
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Quick Actions</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
            <a href="/team/approvals" style={quickLink}>📥  Review pending approvals →</a>
            <a href="/admin/leave-policies" style={quickLink}>📅  Manage leave policies →</a>
            <a href="/admin/attendance-rules" style={quickLink}>⏰  Configure attendance rules →</a>
            <a href="/admin/documents" style={quickLink}>📄  View document expiry list →</a>
            <a href="/admin/workflows" style={quickLink}>🔁  Edit approval workflows →</a>
          </div>
        </Card>
      </div>

      {openApprovals && openApprovals.length > 0 && (
        <Card padding="md" style={{ marginTop: '24px' }}>
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Top 5 Pending Approvals</h3>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr>
                <th style={th}>Request</th>
                <th style={th}>Requester</th>
                <th style={th}>Entity</th>
                <th style={th}>Submitted</th>
              </tr>
            </thead>
            <tbody>
              {openApprovals.slice(0, 5).map((a: any, i: number) => (
                <tr key={a.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={td}><code>{a.workflowKey}</code></td>
                  <td style={td}><code>{(a.requesterId || '').toString().slice(0, 8)}</code></td>
                  <td style={td}><Badge variant="neutral">{a.entityType}</Badge></td>
                  <td style={td}>{a.createdAt ? new Date(a.createdAt).toLocaleString() : '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
    </div>
  );
}

function KpiCard({ label, value, accent, link }: { label: string; value: any; accent: string; link?: string }) {
  const inner = (
    <div style={cardStyle}>
      <div style={sub}>{label}</div>
      <div style={{ ...bigNum, color: accent }}>{value}</div>
    </div>
  );
  if (link) return <a href={link} style={{ textDecoration: 'none' }}>{inner}</a>;
  return inner;
}

const th: React.CSSProperties = { padding: '8px 10px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)' };
const td: React.CSSProperties = { padding: '8px 10px', fontSize: '13px' };
const quickLink: React.CSSProperties = { display: 'block', padding: '10px 12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '6px', textDecoration: 'none', color: 'var(--color-text-primary)', fontSize: '13px' };
