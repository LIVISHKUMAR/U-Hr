import React from 'react';
import { Card, Button, Avatar, Badge, Table, Thead, Tbody, Tr, Th, Td } from '@uhr/design-system';

const org = [
  { dept: 'Engineering', head: 'Alex Johnson', employees: 342, headcount: { lead: 24, senior: 85, mid: 120, junior: 113 }, costCenter: 'CC-001' },
  { dept: 'Sales', head: 'James Wilson', employees: 198, headcount: { lead: 8, senior: 32, mid: 78, junior: 80 }, costCenter: 'CC-002' },
  { dept: 'Marketing', head: 'Maria Garcia', employees: 156, headcount: { lead: 6, senior: 24, mid: 56, junior: 70 }, costCenter: 'CC-003' },
  { dept: 'HR', head: 'David Kim', employees: 89, headcount: { lead: 3, senior: 18, mid: 32, junior: 36 }, costCenter: 'CC-004' },
  { dept: 'Finance', head: 'Emily Brown', employees: 124, headcount: { lead: 4, senior: 22, mid: 48, junior: 50 }, costCenter: 'CC-005' },
  { dept: 'Operations', head: 'Priya Patel', employees: 218, headcount: { lead: 7, senior: 34, mid: 82, junior: 95 }, costCenter: 'CC-006' },
];

function UsersIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" />
    </svg>
  );
}

export default function OrgStructurePage() {
  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Organization Structure</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>View departments, hierarchy, headcount distribution, and reporting lines</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline">Export Org Chart</Button>
          <Button>Add Department</Button>
        </div>
      </div>
      <Card padding="md" style={{ marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '12px', color: 'var(--color-text-primary)' }}>Org Chart</h3>
        <div style={{ textAlign: 'center', padding: '20px' }}>
          <div style={{ display: 'inline-flex', alignItems: 'center', gap: '8px', padding: '12px 20px', background: 'var(--color-primary)', color: '#fff', borderRadius: '10px', fontWeight: 600, marginBottom: '20px' }}>
            <UsersIcon />
            CEO - Sarah Thompson
          </div>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '10px', flexWrap: 'wrap' }}>
            {org.map(d => {
              const colors = ['#FF6B35', '#4ECDC4', '#2563EB', '#8B5CF6', '#06D6A0', '#EF476F'];
              const idx = org.indexOf(d);
              return (
                <div key={d.dept} style={{
                  padding: '10px 16px', background: 'var(--color-surface,#fff)', border: `2px solid ${colors[idx % colors.length]}`,
                  borderRadius: '10px', minWidth: '120px', fontWeight: 500, color: 'var(--color-text-primary)', fontSize: '13px',
                  transition: 'transform 0.15s ease', cursor: 'default',
                }}
                  onMouseEnter={e => { e.currentTarget.style.transform = 'translateY(-2px)'; e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.1)'; }}
                  onMouseLeave={e => { e.currentTarget.style.transform = 'none'; e.currentTarget.style.boxShadow = 'none'; }}
                >
                  {d.dept}
                </div>
              );
            })}
          </div>
          <div style={{ display: 'flex', justifyContent: 'center', gap: '4px', marginTop: '8px', fontSize: '11px', color: 'var(--color-text-secondary)' }}>
            <span style={{ width: 0, height: 0, borderLeft: '8px solid transparent', borderRight: '8px solid transparent', borderTop: '8px solid var(--color-primary)', display: 'block', marginBottom: '4px' }} />
          </div>
        </div>
      </Card>
      <Card padding="none">
        <Table variant="striped" isHoverable>
          <Thead>
            <Tr>
              <Th>Department</Th>
              <Th>Department Head</Th>
              <Th>Head Count</Th>
              <Th>Cost Center</Th>
              <Th>Structure</Th>
            </Tr>
          </Thead>
          <Tbody>
            {org.map((d, i) => (
              <Tr key={d.dept} isStriped={i % 2 === 0}>
                <Td style={{ fontWeight: 600 }}>{d.dept}</Td>
                <Td>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
                    <Avatar name={d.head} size="sm" />
                    <span>{d.head}</span>
                  </div>
                </Td>
                <Td><Badge variant="info">{d.employees}</Badge></Td>
                <Td><code style={{ fontSize: '12px', padding: '2px 6px', background: 'var(--color-light)', borderRadius: '4px' }}>{d.costCenter}</code></Td>
                <Td style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>
                  {d.headcount.lead}L &middot; {d.headcount.senior}S &middot; {d.headcount.mid}M &middot; {d.headcount.junior}J
                </Td>
              </Tr>
            ))}
          </Tbody>
        </Table>
      </Card>
    </div>
  );
}
