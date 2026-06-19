import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import {
  useProfileUpdatesForEmployee, useSubmitProfileUpdate, useCancelProfileUpdate,
} from '../../hooks/useProfileUpdates';

const updatableFields = [
  { value: 'mobile',        label: 'Mobile Phone',  path: 'EMPLOYEE' },
  { value: 'personalEmail', label: 'Personal Email', path: 'EMPLOYEE' },
  { value: 'phone',         label: 'Work Phone',    path: 'EMPLOYEE' },
  { value: 'addressLine1',  label: 'Address Line 1', path: 'EMPLOYEE_CONTACT' },
  { value: 'addressLine2',  label: 'Address Line 2', path: 'EMPLOYEE_CONTACT' },
  { value: 'city',          label: 'City',          path: 'EMPLOYEE_CONTACT' },
  { value: 'state',         label: 'State',         path: 'EMPLOYEE_CONTACT' },
  { value: 'country',       label: 'Country',       path: 'EMPLOYEE_CONTACT' },
  { value: 'postalCode',    label: 'Postal Code',   path: 'EMPLOYEE_CONTACT' },
];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function ProfileUpdatesPage() {
  const user = useAuthStore(s => s.user);
  const employeeId = (user as any)?.employeeId || '';
  const { data } = useProfileUpdatesForEmployee(employeeId);
  const submit = useSubmitProfileUpdate();
  const cancel = useCancelProfileUpdate();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ fieldName: 'mobile', fieldPath: 'EMPLOYEE', newValue: '', reason: '' });
  const list = data || [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Profile Updates</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
            Request changes to your personal info. Each change is reviewed by your manager before it goes live.
          </p>
        </div>
        <Button onClick={() => setShow(true)}>+ New Request</Button>
      </div>

      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Field</th>
            <th style={thStyle}>Old</th>
            <th style={thStyle}>New</th>
            <th style={thStyle}>Reason</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}>Approver</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.length === 0 && <tr><td colSpan={7} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No update requests yet.</td></tr>}
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{r.fieldName}</strong><div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>{r.fieldPath}</div></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{r.oldValue || '—'}</code></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{r.newValue}</code></td>
                <td style={tdStyle}>{r.reason}</td>
                <td style={tdStyle}><Badge variant={r.status === 'APPROVED' ? 'success' : r.status === 'REJECTED' ? 'error' : r.status === 'PENDING' ? 'warning' : 'neutral'}>{r.status}</Badge></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(r.approverId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}>
                  {r.status === 'PENDING' && <Button size="sm" variant="outline" onClick={() => cancel.mutate(r.id)}>Cancel</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Profile Update Request</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Select
                label="Field to Update"
                value={form.fieldName}
                onChange={(e: any) => {
                  const f = updatableFields.find(u => u.value === e.target.value);
                  setForm({ ...form, fieldName: e.target.value, fieldPath: f?.path || 'EMPLOYEE' });
                }}
                options={updatableFields.map(f => ({ value: f.value, label: f.label }))}
              />
              <Input label="New Value" value={form.newValue} onChange={(e: any) => setForm({ ...form, newValue: e.target.value })} />
              <Textarea label="Reason" rows={2} value={form.reason} onChange={(e: any) => setForm({ ...form, reason: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => {
              submit.mutate({ ...form, employeeId });
              setShow(false);
            }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
