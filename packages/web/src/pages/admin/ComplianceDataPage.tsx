import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import {
  useExports, useMyExports, useSubmitExport, useApproveExport, useRejectExport,
  useDsr, useOpenDsr, useUpdateDsrStatus,
} from '../../hooks/useCompliance';

const fallbackExports = [
  { id: '1', subjectEmployeeId: 'emp-1', exportType: 'EMPLOYEE_FULL', status: 'COMPLETED', requestedAt: '2026-05-20T10:00:00', completedAt: '2026-05-20T10:15:00', expiresAt: '2026-05-27T10:15:00', storagePath: 'local://exports/1.zip' },
  { id: '2', subjectEmployeeId: 'emp-2', exportType: 'PAYROLL',       status: 'PENDING',   requestedAt: '2026-06-05T14:30:00' },
];

const fallbackDsr = [
  { id: '1', subjectEmployeeId: 'emp-3', requestType: 'ACCESS',       description: 'Copy of all data',                  status: 'OPEN',         createdAt: '2026-05-30' },
  { id: '2', subjectEmployeeId: 'emp-4', requestType: 'ERASURE',      description: 'GDPR right-to-be-forgotten',        status: 'IN_PROGRESS',  createdAt: '2026-06-01' },
  { id: '3', subjectEmployeeId: 'emp-5', requestType: 'PORTABILITY',  description: 'Export to JSON',                    status: 'FULFILLED',    createdAt: '2026-04-10' },
];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function ComplianceDataPage() {
  const [tab, setTab] = useState<'exports' | 'dsr'>('exports');
  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Compliance — Data</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Data export requests and data subject requests (GDPR / labour-law)
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
        {(['exports', 'dsr'] as const).map((t) => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'exports' ? 'Data Exports' : 'Data Subject Requests'}
          </Button>
        ))}
      </div>

      {tab === 'exports' && <ExportsTab />}
      {tab === 'dsr'     && <DsrTab />}
    </div>
  );
}

function ExportsTab() {
  const user = useAuthStore(s => s.user);
  const { data } = useExports();
  const { data: mine } = useMyExports();
  const submit = useSubmitExport();
  const approve = useApproveExport();
  const reject  = useRejectExport();

  const all  = (data && data.length > 0) ? data : fallbackExports;
  const my   = mine || [];
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ subjectEmployeeId: '', exportType: 'EMPLOYEE_FULL' });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Export Request</Button>
      </div>

      <h3 style={{ fontSize: '13px', fontWeight: 600, marginBottom: '8px', textTransform: 'uppercase', color: 'var(--color-text-secondary)' }}>All Requests</h3>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Subject</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}>Requested</th>
            <th style={thStyle}>Completed</th>
            <th style={thStyle}>Expires</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {all.length === 0 && <tr><td colSpan={7} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No requests yet.</td></tr>}
            {all.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(r.subjectEmployeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}><Badge variant="neutral">{r.exportType}</Badge></td>
                <td style={tdStyle}><Badge variant={r.status === 'COMPLETED' ? 'success' : r.status === 'REJECTED' ? 'error' : r.status === 'PENDING' ? 'warning' : 'neutral'}>{r.status}</Badge></td>
                <td style={tdStyle}>{r.requestedAt ? new Date(r.requestedAt).toLocaleString() : '—'}</td>
                <td style={tdStyle}>{r.completedAt ? new Date(r.completedAt).toLocaleString() : '—'}</td>
                <td style={tdStyle}>{r.expiresAt ? new Date(r.expiresAt).toLocaleString() : '—'}</td>
                <td style={tdStyle}>
                  {r.status === 'PENDING' && (
                    <>
                      <Button size="sm" variant="outline" onClick={() => approve.mutate({ id: r.id, comments: 'Approved' })} style={{ marginRight: 4 }}>Approve</Button>
                      <Button size="sm" variant="outline" onClick={() => reject.mutate({ id: r.id, comments: 'Rejected' })}>Reject</Button>
                    </>
                  )}
                  {r.status === 'COMPLETED' && r.storagePath && <code style={{ fontSize: '11px' }}>{r.storagePath}</code>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {my.length > 0 && (
        <>
          <h3 style={{ fontSize: '13px', fontWeight: 600, marginTop: '24px', marginBottom: '8px', textTransform: 'uppercase', color: 'var(--color-text-secondary)' }}>My Recent Requests</h3>
          <Card padding="none">
            <table style={tableStyle}>
              <thead><tr>
                <th style={thStyle}>Type</th>
                <th style={thStyle}>Status</th>
                <th style={thStyle}>Requested</th>
                <th style={thStyle}>Link</th>
              </tr></thead>
              <tbody>
                {my.slice(0, 5).map((r: any, i: number) => (
                  <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                    <td style={tdStyle}><Badge variant="neutral">{r.exportType}</Badge></td>
                    <td style={tdStyle}><Badge variant={r.status === 'COMPLETED' ? 'success' : 'warning'}>{r.status}</Badge></td>
                    <td style={tdStyle}>{r.requestedAt ? new Date(r.requestedAt).toLocaleString() : '—'}</td>
                    <td style={tdStyle}><code style={{ fontSize: '11px' }}>{r.storagePath || '—'}</code></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </Card>
        </>
      )}

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Data Export Request</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Subject Employee ID (UUID)" value={form.subjectEmployeeId} onChange={(e: any) => setForm({ ...form, subjectEmployeeId: e.target.value })} />
              <Select
                label="Export Type"
                value={form.exportType}
                onChange={(e: any) => setForm({ ...form, exportType: e.target.value })}
                options={[
                  { value: 'EMPLOYEE_FULL', label: 'Employee Full' },
                  { value: 'PAYROLL',       label: 'Payroll' },
                  { value: 'LEAVE',         label: 'Leave' },
                  { value: 'ATTENDANCE',    label: 'Attendance' },
                  { value: 'CUSTOM',        label: 'Custom' },
                ]}
              />
              <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>
                Subject must consent (or you must have a legal basis). Approved exports are stored for 7 days.
              </p>
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => {
              submit.mutate({ ...form, requestedBy: (user as any)?.employeeId });
              setShow(false);
            }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function DsrTab() {
  const user = useAuthStore(s => s.user);
  const { data } = useDsr();
  const open = useOpenDsr();
  const update = useUpdateDsrStatus();
  const list = (data && data.length > 0) ? data : fallbackDsr;
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ subjectEmployeeId: '', requestType: 'ACCESS', description: '' });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New DSR</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Subject</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Description</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}>Created</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.length === 0 && <tr><td colSpan={6} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No data subject requests.</td></tr>}
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(r.subjectEmployeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}><Badge variant="neutral">{r.requestType}</Badge></td>
                <td style={tdStyle}>{r.description}</td>
                <td style={tdStyle}><Badge variant={r.status === 'FULFILLED' ? 'success' : r.status === 'REJECTED' ? 'error' : r.status === 'IN_PROGRESS' ? 'warning' : 'neutral'}>{r.status}</Badge></td>
                <td style={tdStyle}>{r.createdAt ? new Date(r.createdAt).toLocaleDateString() : '—'}</td>
                <td style={tdStyle}>
                  {r.status !== 'FULFILLED' && r.status !== 'REJECTED' && (
                    <>
                      <Button size="sm" variant="outline" onClick={() => update.mutate({ id: r.id, status: 'IN_PROGRESS', notes: 'Working on it' })} style={{ marginRight: 4 }}>Start</Button>
                      <Button size="sm" variant="outline" onClick={() => update.mutate({ id: r.id, status: 'FULFILLED', notes: 'Done' })} style={{ marginRight: 4 }}>Fulfill</Button>
                      <Button size="sm" variant="outline" onClick={() => update.mutate({ id: r.id, status: 'REJECTED', notes: 'Rejected' })}>Reject</Button>
                    </>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Data Subject Request</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Subject Employee ID (UUID)" value={form.subjectEmployeeId} onChange={(e: any) => setForm({ ...form, subjectEmployeeId: e.target.value })} />
              <Select
                label="Request Type"
                value={form.requestType}
                onChange={(e: any) => setForm({ ...form, requestType: e.target.value })}
                options={[
                  { value: 'ACCESS',       label: 'Access (data copy)' },
                  { value: 'RECTIFICATION',label: 'Rectification (correct data)' },
                  { value: 'ERASURE',      label: 'Erasure (right to be forgotten)' },
                  { value: 'RESTRICTION',  label: 'Restriction' },
                  { value: 'PORTABILITY',  label: 'Portability' },
                ]}
              />
              <Textarea label="Description" rows={3} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => {
              open.mutate({ ...form, subjectEmployeeId: form.subjectEmployeeId || (user as any)?.employeeId });
              setShow(false);
            }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}
