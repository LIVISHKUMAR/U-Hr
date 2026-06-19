import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Textarea } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import { useProfileUpdatesForApprover, useApproveProfileUpdate, useRejectProfileUpdate } from '../../hooks/useProfileUpdates';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function TeamProfileUpdatesPage() {
  const user = useAuthStore(s => s.user);
  const approverId = (user as any)?.employeeId || '';
  const { data } = useProfileUpdatesForApprover(approverId, 'PENDING');
  const approve = useApproveProfileUpdate();
  const reject  = useRejectProfileUpdate();
  const list = data || [];
  const [reviewing, setReviewing] = useState<any | null>(null);
  const [comments, setComments] = useState('');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Team Profile Updates</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Pending requests from your direct reports.
        </p>
      </div>

      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Field</th>
            <th style={thStyle}>Old</th>
            <th style={thStyle}>New</th>
            <th style={thStyle}>Reason</th>
            <th style={thStyle}>Submitted</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.length === 0 && <tr><td colSpan={6} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No pending requests.</td></tr>}
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{r.fieldName}</strong></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{r.oldValue || '—'}</code></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{r.newValue}</code></td>
                <td style={tdStyle}>{r.reason}</td>
                <td style={tdStyle}>{r.createdAt ? new Date(r.createdAt).toLocaleString() : '—'}</td>
                <td style={tdStyle}>
                  <Button size="sm" variant="outline" onClick={() => { setReviewing(r); setComments(''); }}>Review</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {reviewing && (
        <Modal isOpen onClose={() => setReviewing(null)}>
          <ModalHeader>Review Request</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>Field</div>
              <div style={{ fontSize: '14px', fontWeight: 600 }}>{reviewing.fieldName} ({reviewing.fieldPath})</div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div>
                  <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>Old</div>
                  <div style={{ padding: '8px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '4px' }}>{reviewing.oldValue || '—'}</div>
                </div>
                <div>
                  <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>New</div>
                  <div style={{ padding: '8px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '4px' }}>{reviewing.newValue}</div>
                </div>
              </div>
              <Textarea label="Comments" rows={3} value={comments} onChange={(e: any) => setComments(e.target.value)} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setReviewing(null)}>Cancel</Button>
            <Button onClick={() => { reject.mutate({ id: reviewing.id, comments }); setReviewing(null); }}>Reject</Button>
            <Button onClick={() => { approve.mutate({ id: reviewing.id, comments }); setReviewing(null); }}>Approve</Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
