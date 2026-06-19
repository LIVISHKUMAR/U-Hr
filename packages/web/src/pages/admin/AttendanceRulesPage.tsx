import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select } from '@uhr/design-system';
import {
  useShifts, useCreateShift, useUpdateShift, useDeleteShift,
  useShiftAssignments, useAssignShift, useRevokeAssignment,
  useOvertimeRules, useCreateOvertime, useUpdateOvertime, useDeleteOvertime,
  useLatePolicies, useCreateLatePolicy, useUpdateLatePolicy, useDeleteLatePolicy,
  usePreviewLate,
} from '../../hooks/useAttendance';

const fallbackShifts = [
  { id: '1', name: 'General Shift',   startTime: '09:00:00', endTime: '18:00:00', gracePeriodMinutes: 15, breakDurationMinutes: 60, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true },
  { id: '2', name: 'Morning Shift',   startTime: '06:00:00', endTime: '14:00:00', gracePeriodMinutes: 10, breakDurationMinutes: 30, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true },
  { id: '3', name: 'Evening Shift',   startTime: '14:00:00', endTime: '22:00:00', gracePeriodMinutes: 10, breakDurationMinutes: 30, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true },
  { id: '4', name: 'Night Shift',     startTime: '22:00:00', endTime: '06:00:00', gracePeriodMinutes: 10, breakDurationMinutes: 30, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true },
];

const fallbackOvertime = [
  { id: '1', name: 'Standard OT',  ruleType: 'MULTIPLIER', multiplier: 1.50, flatRatePerHr: null, dailyCapMinutes: 240, weeklyCapMinutes: 1200, requiresApproval: true, isActive: true },
  { id: '2', name: 'Weekend OT',   ruleType: 'MULTIPLIER', multiplier: 2.00, flatRatePerHr: null, dailyCapMinutes: 480, weeklyCapMinutes: 2400, requiresApproval: true, isActive: true },
];

const fallbackLatePolicies = [
  { id: '1', name: 'Default 15-min Grace', graceMinutes: 15, penaltyPerOccurrence: 0,  maxOccurrencesPerMonth: 3, isActive: true },
  { id: '2', name: 'Strict 5-min Grace',   graceMinutes: 5,  penaltyPerOccurrence: 50, maxOccurrencesPerMonth: 2, isActive: true },
];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function AttendanceRulesPage() {
  const [tab, setTab] = useState<'shifts' | 'assign' | 'overtime' | 'late' | 'preview'>('shifts');
  const [selectedEmployeeId, setSelectedEmployeeId] = useState<string>('');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Attendance Rules Engine</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Configure shifts, overtime, late policies, and per-employee shift assignments
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['shifts', 'assign', 'overtime', 'late', 'preview'] as const).map((t) => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'assign' ? 'Assign Shift' : t === 'preview' ? 'Preview Late' : t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'shifts' && <ShiftsTab />}
      {tab === 'assign'  && <AssignTab employeeId={selectedEmployeeId} setEmployeeId={setSelectedEmployeeId} />}
      {tab === 'overtime'&& <OvertimeTab />}
      {tab === 'late'    && <LateTab />}
      {tab === 'preview' && <PreviewTab />}
    </div>
  );
}

function ShiftsTab() {
  const { data } = useShifts();
  const create = useCreateShift();
  const update = useUpdateShift();
  const del = useDeleteShift();
  const list = (data && data.length > 0) ? data : fallbackShifts;
  const [show, setShow] = useState(false);
  const [editId, setEditId] = useState<string | null>(null);
  const [form, setForm] = useState({ name: '', startTime: '09:00:00', endTime: '18:00:00', gracePeriodMinutes: 15, breakDurationMinutes: 60, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => { setEditId(null); setForm({ name: '', startTime: '09:00:00', endTime: '18:00:00', gracePeriodMinutes: 15, breakDurationMinutes: 60, minimumWorkingHours: 8, halfDayThreshold: 4, isActive: true }); setShow(true); }}>+ New Shift</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Start</th>
            <th style={thStyle}>End</th>
            <th style={thStyle}>Grace (min)</th>
            <th style={thStyle}>Break (min)</th>
            <th style={thStyle}>Min Hours</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((s: any, i: number) => (
              <tr key={s.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{s.name}</strong></td>
                <td style={tdStyle}>{s.startTime}</td>
                <td style={tdStyle}>{s.endTime}</td>
                <td style={tdStyle}>{s.gracePeriodMinutes}</td>
                <td style={tdStyle}>{s.breakDurationMinutes}</td>
                <td style={tdStyle}>{s.minimumWorkingHours}</td>
                <td style={tdStyle}><Badge variant={s.isActive ? 'success' : 'neutral'}>{s.isActive ? 'Active' : 'Inactive'}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="outline" onClick={() => { setEditId(s.id); setForm(s); setShow(true); }} style={{ marginRight: 4 }}>Edit</Button>
                  <Button size="sm" variant="outline" onClick={() => { if (confirm('Delete this shift?')) del.mutate(s.id); }}>Delete</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>{editId ? 'Edit Shift' : 'New Shift'}</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Input label="Start Time" type="time" value={form.startTime} onChange={(e: any) => setForm({ ...form, startTime: e.target.value })} />
              <Input label="End Time" type="time" value={form.endTime} onChange={(e: any) => setForm({ ...form, endTime: e.target.value })} />
              <Input label="Grace (min)" type="number" value={form.gracePeriodMinutes} onChange={(e: any) => setForm({ ...form, gracePeriodMinutes: +e.target.value })} />
              <Input label="Break (min)" type="number" value={form.breakDurationMinutes} onChange={(e: any) => setForm({ ...form, breakDurationMinutes: +e.target.value })} />
              <Input label="Min Working Hours" type="number" value={form.minimumWorkingHours} onChange={(e: any) => setForm({ ...form, minimumWorkingHours: +e.target.value })} />
              <Input label="Half-day Threshold" type="number" value={form.halfDayThreshold} onChange={(e: any) => setForm({ ...form, halfDayThreshold: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { (editId ? update.mutate({ id: editId, data: form }) : create.mutate(form)); setShow(false); }}>{editId ? 'Update' : 'Create'}</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function AssignTab({ employeeId, setEmployeeId }: { employeeId: string; setEmployeeId: (s: string) => void }) {
  const { data: shifts } = useShifts();
  const { data: assignments } = useShiftAssignments(employeeId);
  const assign = useAssignShift();
  const revoke = useRevokeAssignment();
  const [shiftId, setShiftId] = useState<string>('');
  const [from, setFrom] = useState<string>(new Date().toISOString().slice(0, 10));

  return (
    <Card padding="md">
      <div style={{ display: 'flex', gap: '12px', alignItems: 'flex-end', flexWrap: 'wrap', marginBottom: '20px' }}>
        <Input label="Employee ID (UUID)" value={employeeId} onChange={(e: any) => setEmployeeId(e.target.value)} style={{ minWidth: '320px' }} />
        <Select
          label="Shift"
          value={shiftId}
          onChange={(e: any) => setShiftId(e.target.value)}
          options={(shifts || []).map((s: any) => ({ value: s.id, label: `${s.name} (${s.startTime}-${s.endTime})` }))}
        />
        <Input label="Effective From" type="date" value={from} onChange={(e: any) => setFrom(e.target.value)} />
        <Button onClick={() => { if (employeeId && shiftId) assign.mutate({ employeeId, shiftId, effectiveFrom: from }); }}>Assign</Button>
      </div>
      <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Current Assignments</h3>
      <table style={tableStyle}>
        <thead><tr>
          <th style={thStyle}>Effective From</th>
          <th style={thStyle}>Effective To</th>
          <th style={thStyle}>Shift ID</th>
          <th style={thStyle}>Reason</th>
          <th style={thStyle}></th>
        </tr></thead>
        <tbody>
          {(assignments || []).map((a: any, i: number) => (
            <tr key={a.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
              <td style={tdStyle}>{a.effectiveFrom}</td>
              <td style={tdStyle}>{a.effectiveTo || '(open)'}</td>
              <td style={tdStyle}><code>{(a.shiftId || '').toString().slice(0, 8)}</code></td>
              <td style={tdStyle}>{a.reason}</td>
              <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => revoke.mutate(a.id)}>Revoke</Button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </Card>
  );
}

function OvertimeTab() {
  const { data } = useOvertimeRules();
  const create = useCreateOvertime();
  const del = useDeleteOvertime();
  const list = (data && data.length > 0) ? data : fallbackOvertime;
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ name: '', ruleType: 'MULTIPLIER', multiplier: 1.5, flatRatePerHr: null, dailyCapMinutes: 240, weeklyCapMinutes: 1200, requiresApproval: true, isActive: true });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Overtime Rule</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Multiplier</th>
            <th style={thStyle}>Flat Rate/Hr</th>
            <th style={thStyle}>Daily Cap</th>
            <th style={thStyle}>Weekly Cap</th>
            <th style={thStyle}>Approval</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((o: any, i: number) => (
              <tr key={o.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{o.name}</strong></td>
                <td style={tdStyle}><Badge variant="neutral">{o.ruleType}</Badge></td>
                <td style={tdStyle}>{o.multiplier ? `x${o.multiplier}` : '—'}</td>
                <td style={tdStyle}>{o.flatRatePerHr ? `${o.flatRatePerHr}/hr` : '—'}</td>
                <td style={tdStyle}>{o.dailyCapMinutes} min</td>
                <td style={tdStyle}>{o.weeklyCapMinutes} min</td>
                <td style={tdStyle}>{o.requiresApproval ? 'Required' : 'Auto'}</td>
                <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => { if (confirm('Delete?')) del.mutate(o.id); }}>Delete</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Overtime Rule</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Select
                label="Rule Type"
                value={form.ruleType}
                onChange={(e: any) => setForm({ ...form, ruleType: e.target.value })}
                options={[
                  { value: 'FLAT_RATE', label: 'Flat Rate' },
                  { value: 'MULTIPLIER', label: 'Multiplier (e.g. 1.5x)' },
                  { value: 'COMBO', label: 'Combo (rate + multiplier)' },
                ]}
              />
              <Input label="Multiplier (e.g. 1.5)" type="number" step="0.01" value={form.multiplier} onChange={(e: any) => setForm({ ...form, multiplier: +e.target.value })} />
              <Input label="Flat Rate per Hour" type="number" step="0.01" value={form.flatRatePerHr || ''} onChange={(e: any) => setForm({ ...form, flatRatePerHr: e.target.value ? +e.target.value : null })} />
              <Input label="Daily Cap (min)" type="number" value={form.dailyCapMinutes} onChange={(e: any) => setForm({ ...form, dailyCapMinutes: +e.target.value })} />
              <Input label="Weekly Cap (min)" type="number" value={form.weeklyCapMinutes} onChange={(e: any) => setForm({ ...form, weeklyCapMinutes: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate(form); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function LateTab() {
  const { data } = useLatePolicies();
  const create = useCreateLatePolicy();
  const del = useDeleteLatePolicy();
  const list = (data && data.length > 0) ? data : fallbackLatePolicies;
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ name: '', graceMinutes: 15, penaltyPerOccurrence: 0, maxOccurrencesPerMonth: 3, isActive: true });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Late Policy</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Grace (min)</th>
            <th style={thStyle}>Penalty/Occurrence</th>
            <th style={thStyle}>Max/Month</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((p: any, i: number) => (
              <tr key={p.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{p.name}</strong></td>
                <td style={tdStyle}>{p.graceMinutes}</td>
                <td style={tdStyle}>{p.penaltyPerOccurrence}</td>
                <td style={tdStyle}>{p.maxOccurrencesPerMonth}</td>
                <td style={tdStyle}><Badge variant={p.isActive ? 'success' : 'neutral'}>{p.isActive ? 'Active' : 'Inactive'}</Badge></td>
                <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => { if (confirm('Delete?')) del.mutate(p.id); }}>Delete</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Late Policy</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Input label="Grace (min)" type="number" value={form.graceMinutes} onChange={(e: any) => setForm({ ...form, graceMinutes: +e.target.value })} />
              <Input label="Penalty per Occurrence" type="number" step="0.01" value={form.penaltyPerOccurrence} onChange={(e: any) => setForm({ ...form, penaltyPerOccurrence: +e.target.value })} />
              <Input label="Max Occurrences / Month" type="number" value={form.maxOccurrencesPerMonth} onChange={(e: any) => setForm({ ...form, maxOccurrencesPerMonth: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate(form); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function PreviewTab() {
  const preview = usePreviewLate();
  const [companyId, setCompanyId] = useState('');
  const [shiftStart, setShiftStart] = useState('09:00');
  const [checkIn, setCheckIn] = useState('09:25');
  return (
    <Card padding="md">
      <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginBottom: '12px' }}>
        Dry-run: see how many minutes an employee is considered late given the company's active late policy.
      </p>
      <div style={{ display: 'flex', gap: '12px', alignItems: 'flex-end', flexWrap: 'wrap' }}>
        <Input label="Company ID (UUID, optional)" value={companyId} onChange={(e: any) => setCompanyId(e.target.value)} style={{ minWidth: '280px' }} />
        <Input label="Shift Start" type="time" value={shiftStart} onChange={(e: any) => setShiftStart(e.target.value)} />
        <Input label="Check-in Time" type="time" value={checkIn} onChange={(e: any) => setCheckIn(e.target.value)} />
        <Button onClick={() => preview.mutate({ companyId: companyId || null, shiftStart: shiftStart + ':00', checkIn: checkIn + ':00' })}>Calculate</Button>
      </div>
      {preview.data && (
        <div style={{ marginTop: '20px', padding: '16px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '6px' }}>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>Late Minutes</div>
          <div style={{ fontSize: '32px', fontWeight: 700, color: preview.data.lateMinutes > 0 ? 'var(--color-error, #c33)' : 'var(--color-success, #3a3)' }}>
            {preview.data.lateMinutes} min
          </div>
        </div>
      )}
    </Card>
  );
}
