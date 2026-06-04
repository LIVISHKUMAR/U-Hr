import React from 'react';
import { Card, Button, Badge } from '@uhr/design-system';

const newHires = [
  { name: 'Lisa Anderson', role: 'Marketing Specialist', joining: '2026-03-15', progress: 30, status: 'In Progress' },
  { name: 'Robert Fox', role: 'Backend Developer', joining: '2026-03-20', progress: 50, status: 'In Progress' },
  { name: 'Emma Wilson', role: 'HR Executive', joining: '2026-04-01', progress: 10, status: 'Pre-Joining' },
];

const stats = [
  { l: 'Active Onboarding', v: '3', c: 'var(--color-info)' },
  { l: 'Completed (This Month)', v: '8', c: 'var(--color-success)' },
  { l: 'Pre-Joining', v: '5', c: 'var(--color-warning)' },
  { l: 'Avg Onboarding Time', v: '12d', c: 'var(--color-primary)' },
];

function PeopleIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" />
    </svg>
  );
}

function BriefcaseIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="2" y="7" width="20" height="14" rx="2" ry="2" /><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16" />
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

function CalendarPlusIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" /><line x1="16" y1="2" x2="16" y2="6" /><line x1="8" y1="2" x2="8" y2="6" /><line x1="3" y1="10" x2="21" y2="10" /><line x1="12" y1="14" x2="12" y2="18" /><line x1="10" y1="16" x2="14" y2="16" />
    </svg>
  );
}

const statIcons = [
  <PeopleIcon />,
  <BriefcaseIcon />,
  <CalendarPlusIcon />,
  <ClockIcon />,
];

export default function OnboardingPage() {
  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Onboarding</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage new hire onboarding, checklists, and 30-60-90 day plans</p>
        </div>
        <Button>Add New Hire</Button>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        {stats.map((s, i) => (
          <Card key={s.l} variant="elevated" padding="md">
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '12px' }}>
              <div style={{ width: '40px', height: '40px', borderRadius: '10px', background: `${s.c}18`, display: 'flex', alignItems: 'center', justifyContent: 'center', color: s.c, flexShrink: 0 }}>
                {statIcons[i]}
              </div>
              <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{s.l}</span>
            </div>
            <div style={{ fontSize: '28px', fontWeight: 700, color: s.c, fontFamily: 'var(--font-family-heading)', lineHeight: 1 }}>{s.v}</div>
          </Card>
        ))}
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(340px, 1fr))', gap: '16px', marginBottom: '20px' }}>
        {newHires.map(h => (
          <Card key={h.name} variant="elevated" padding="md" isInteractive>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
              <div>
                <div style={{ fontWeight: 600, fontSize: '15px', color: 'var(--color-text-primary)' }}>{h.name}</div>
                <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>{h.role}</div>
              </div>
              <Badge variant={h.status === 'In Progress' ? 'info' : 'warning'} dot>{h.status}</Badge>
            </div>
            <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '8px' }}>Joining: {h.joining}</div>
            <div style={{ height: '6px', background: 'var(--color-light)', borderRadius: '100px', overflow: 'hidden', marginBottom: '12px' }}>
              <div style={{ height: '100%', width: h.progress + '%', background: 'linear-gradient(90deg, var(--color-primary), var(--color-primary-hover))', borderRadius: '100px', transition: 'width 0.5s ease' }} />
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', marginBottom: '12px' }}>
              <span style={{ color: 'var(--color-text-secondary)' }}>Progress</span>
              <span style={{ fontWeight: 600, color: 'var(--color-primary)' }}>{h.progress}%</span>
            </div>
            <div style={{ display: 'flex', gap: '8px' }}>
              <Button size="sm" variant="outline">View Checklist</Button>
              <Button size="sm" variant="ghost">Docs</Button>
            </div>
          </Card>
        ))}
      </div>
      <Card padding="md" variant="default">
        <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '12px', color: 'var(--color-text-primary)' }}>30-60-90 Day Plan Template</h3>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '16px' }}>
          <div style={{ padding: '16px', backgroundColor: 'var(--color-primary-light)', borderRadius: '10px' }}>
            <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-primary)', marginBottom: '8px' }}>First 30 Days</h4>
            <ul style={{ marginLeft: '16px', fontSize: '13px', color: 'var(--color-text-secondary)', lineHeight: '1.8' }}>
              <li>Company orientation & culture</li>
              <li>Team introductions</li>
              <li>Setup tools & accounts</li>
              <li>Initial training plan</li>
            </ul>
          </div>
          <div style={{ padding: '16px', backgroundColor: 'var(--color-info-bg)', borderRadius: '10px' }}>
            <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-info)', marginBottom: '8px' }}>Days 31-60</h4>
            <ul style={{ marginLeft: '16px', fontSize: '13px', color: 'var(--color-text-secondary)', lineHeight: '1.8' }}>
              <li>First project assignment</li>
              <li>Stakeholder meetings</li>
              <li>Performance check-in</li>
              <li>Skill development</li>
            </ul>
          </div>
          <div style={{ padding: '16px', backgroundColor: 'var(--color-success-bg)', borderRadius: '10px' }}>
            <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-success)', marginBottom: '8px' }}>Days 61-90</h4>
            <ul style={{ marginLeft: '16px', fontSize: '13px', color: 'var(--color-text-secondary)', lineHeight: '1.8' }}>
              <li>Independent contributions</li>
              <li>Goal setting for next quarter</li>
              <li>Feedback collection</li>
              <li>Probation review</li>
            </ul>
          </div>
        </div>
      </Card>
    </div>
  );
}
