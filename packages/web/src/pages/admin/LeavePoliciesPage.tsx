import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useLeavePolicies, useHolidays, useHolidayCalendars } from '../../hooks/useLeave';

const fallbackPolicies = [
  { id: '1', name: 'Standard HR Policy', description: '12 CL / 12 SL / 24 EL', annualEntitlement: 24, accrualMethod: 'MONTHLY', leaveTypeId: 'CL', isActive: true },
  { id: '2', name: 'Probation Policy', description: 'Reduced quota during probation', annualEntitlement: 6, accrualMethod: 'YEARLY', leaveTypeId: 'CL', isActive: true },
];

const fallbackHolidays = [
  { id: '1', name: 'Republic Day', date: '2026-01-26', holidayType: 'NATIONAL', isOptional: false, calendarId: '1' },
  { id: '2', name: 'Independence Day', date: '2026-08-15', holidayType: 'NATIONAL', isOptional: false, calendarId: '1' },
  { id: '3', name: 'Gandhi Jayanti', date: '2026-10-02', holidayType: 'NATIONAL', isOptional: false, calendarId: '1' },
  { id: '4', name: 'Diwali', date: '2026-11-08', holidayType: 'FESTIVAL', isOptional: false, calendarId: '1' },
  { id: '5', name: 'Christmas', date: '2026-12-25', holidayType: 'FESTIVAL', isOptional: false, calendarId: '1' },
];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function LeavePoliciesPage() {
  const [tab, setTab] = useState<'policies' | 'holidays' | 'calendars'>('policies');
  const { data: policies } = useLeavePolicies();
  const { data: holidays } = useHolidays({ year: 2026 });
  const { data: calendars } = useHolidayCalendars();

  const [showPolicy, setShowPolicy] = useState(false);
  const [showHoliday, setShowHoliday] = useState(false);

  const policyList = (policies && policies.length > 0) ? policies : fallbackPolicies;
  const holidayList = (holidays && holidays.length > 0) ? holidays : fallbackHolidays;
  const calendarList = calendars || [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Leave Policy Engine</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Configure leave policies, holiday calendars, and per-employee policy assignments
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
        {(['policies', 'holidays', 'calendars'] as const).map((t) => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'policies' && (
        <>
          <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
            <Button onClick={() => setShowPolicy(true)}>+ New Policy</Button>
          </div>
          <Card padding="none">
            <table style={tableStyle}>
              <thead>
                <tr>
                  <th style={thStyle}>Name</th>
                  <th style={thStyle}>Description</th>
                  <th style={thStyle}>Annual Days</th>
                  <th style={thStyle}>Accrual</th>
                  <th style={thStyle}>Leave Type</th>
                  <th style={thStyle}>Status</th>
                </tr>
              </thead>
              <tbody>
                {policyList.map((p: any, i: number) => (
                  <tr key={p.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                    <td style={tdStyle}><strong>{p.name}</strong></td>
                    <td style={tdStyle}>{p.description}</td>
                    <td style={tdStyle}>{p.annualEntitlement}</td>
                    <td style={tdStyle}><Badge variant="neutral">{p.accrualMethod}</Badge></td>
                    <td style={tdStyle}><code>{p.leaveTypeId}</code></td>
                    <td style={tdStyle}><Badge variant={p.isActive ? 'success' : 'neutral'}>{p.isActive ? 'Active' : 'Inactive'}</Badge></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </Card>
        </>
      )}

      {tab === 'holidays' && (
        <>
          <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
            <Button onClick={() => setShowHoliday(true)}>+ Add Holiday</Button>
          </div>
          <Card padding="none">
            <table style={tableStyle}>
              <thead>
                <tr>
                  <th style={thStyle}>Name</th>
                  <th style={thStyle}>Date</th>
                  <th style={thStyle}>Type</th>
                  <th style={thStyle}>Optional</th>
                  <th style={thStyle}>Calendar</th>
                </tr>
              </thead>
              <tbody>
                {holidayList.map((h: any, i: number) => (
                  <tr key={h.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                    <td style={tdStyle}><strong>{h.name}</strong></td>
                    <td style={tdStyle}>{h.date || h.holidayDate}</td>
                    <td style={tdStyle}><Badge variant="neutral">{h.holidayType}</Badge></td>
                    <td style={tdStyle}>{h.isOptional ? 'Yes' : 'No'}</td>
                    <td style={tdStyle}><code>{(h.calendarId || '').toString().slice(0, 8)}</code></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </Card>
        </>
      )}

      {tab === 'calendars' && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '12px' }}>
          {calendarList.length > 0 ? calendarList.map((c: any) => (
            <Card key={c.id} padding="md">
              <h3 style={{ fontSize: '14px', fontWeight: 600 }}>{c.name}</h3>
              <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>{c.country} • {c.year}</div>
            </Card>
          )) : (
            <Card padding="md" style={{ textAlign: 'center', color: 'var(--color-text-secondary)' }}>
              <div style={{ fontSize: '13px' }}>No calendars configured yet.</div>
              <Button size="sm" style={{ marginTop: '8px' }}>+ Add Calendar</Button>
            </Card>
          )}
        </div>
      )}

      {showPolicy && (
        <Modal isOpen={showPolicy} onClose={() => setShowPolicy(false)}>
          <ModalHeader>New Leave Policy</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" placeholder="e.g. Senior Staff Policy" />
              <Textarea label="Description" rows={2} />
              <Input label="Annual Entitlement (days)" type="number" defaultValue="12" />
              <Select
                label="Accrual Method"
                options={[
                  { value: 'YEARLY', label: 'Yearly (1st January)' },
                  { value: 'MONTHLY', label: 'Monthly' },
                  { value: 'QUARTERLY', label: 'Quarterly' },
                  { value: 'FIXED', label: 'Fixed' },
                ]}
              />
              <Input label="Max Carry Forward (days)" type="number" defaultValue="0" />
              <Input label="Min Days Per Request" type="number" defaultValue="1" />
              <Input label="Max Days Per Request" type="number" />
              <Input label="Advance Notice (days)" type="number" defaultValue="1" />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowPolicy(false)}>Cancel</Button>
            <Button onClick={() => { alert('POST /api/v1/leave/policies — connect mutation'); setShowPolicy(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}

      {showHoliday && (
        <Modal isOpen={showHoliday} onClose={() => setShowHoliday(false)}>
          <ModalHeader>Add Holiday</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" placeholder="e.g. Holi" />
              <Input label="Date" type="date" />
              <Select
                label="Type"
                options={[
                  { value: 'NATIONAL', label: 'National' },
                  { value: 'FESTIVAL', label: 'Festival' },
                  { value: 'REGIONAL', label: 'Regional' },
                  { value: 'COMPANY', label: 'Company' },
                ]}
              />
              <Input label="Calendar ID" placeholder="UUID of the calendar" />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowHoliday(false)}>Cancel</Button>
            <Button onClick={() => { alert('POST /api/v1/leave/holidays — connect mutation'); setShowHoliday(false); }}>Add</Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
