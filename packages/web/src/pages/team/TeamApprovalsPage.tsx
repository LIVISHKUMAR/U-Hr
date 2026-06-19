import React, { useState } from 'react';
import { Card, Button, Badge, Select, Modal, ModalHeader, ModalBody, ModalFooter, Textarea } from '@uhr/design-system';
import { usePendingApprovals, useDecideApproval, useDelegations, useCreateDelegation, useRevokeDelegation } from '../../hooks/useApprovals';
import { useAuthStore } from '../../store/authStore';

const fallbackPending = [
  { id: 't1', requester: 'Priya Patel', type: 'LEAVE', summary: 'CL 2 days', submitted: '2026-06-02', priority: 'NORMAL' },
  { id: 't2', requester: 'Tom Anderson', type: 'ATTENDANCE_REGULARIZATION', summary: 'Missed check-out', submitted: '2026-06-02', priority: 'HIGH' },
  { id: 't3', requester: 'David Kim', type: 'EXPENSE', summary: 'Travel $320', submitted: '2026-06-01', priority: 'NORMAL' },
];

function UserIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
      <circle cx="12" cy="7" r="4" />
    </svg>
  );
}

function DelegateIcon() {
  return (
    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" />
      <circle cx="9" cy="7" r="4" />
      <path d="M22 11l-3-3m0 0l-3 3m3-3v8" />
    </svg>
  );
}

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.5px', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function TeamApprovalsPage() {
  const user = useAuthStore(s => s.user);
  const managerId = user?.id || 'me';
  const { data: pending } = usePendingApprovals();
  const { data: delegations } = useDelegations();
  const decide = useDecideApproval();
  const createDelegation = useCreateDelegation();
  const revokeDelegation = useRevokeDelegation();

  const [filter, setFilter] = useState('ALL');
  const [showDelegate, setShowDelegate] = useState(false);
  const [delegateTo, setDelegateTo] = useState('');
  const [delegateFrom, setDelegateFrom] = useState('');
  const [delegateToDate, setDelegateToDate] = useState('');

  const list = (pending && pending.length > 0) ? pending : fallbackPending;
  const filteredList = filter === 'ALL' ? list : list.filter((a: any) => a.type === filter);
  const delegationList = delegations || [];

  const handleApprove = (id: string) => {
    decide.mutate({ id, decision: { approved: true } });
  };
  const handleReject = (id: string) => {
    const reason = window.prompt('Reason for rejection:') || '';
    decide.mutate({ id, decision: { approved: false, comment: reason } });
  };

  const handleCreateDelegation = async () => {
    if (!delegateTo || !delegateFrom || !delegateToDate) { alert('Please fill all delegation fields'); return; }
    try {
      await createDelegation.mutateAsync({
        fromUserId: managerId,
        toUserId: delegateTo,
        startDate: delegateFrom,
        endDate: delegateToDate,
        active: true,
      });
      setShowDelegate(false);
      setDelegateTo(''); setDelegateFrom(''); setDelegateToDate('');
    } catch (e: any) {
      alert('Failed: ' + (e?.message || 'Unknown'));
    }
  };

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Team Approvals</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manager view: approve team requests, manage delegations</p>
        </div>
        <Button onClick={() => setShowDelegate(true)}>
          <DelegateIcon /> Delegate Authority
        </Button>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '16px' }}>
        <div>
          <div style={{ display: 'flex', gap: '8px', marginBottom: '12px' }}>
            <Select
              value={filter}
              onChange={(e: any) => setFilter(e.target.value)}
              options={[
                { value: 'ALL', label: 'All Types' },
                { value: 'LEAVE', label: 'Leave' },
                { value: 'ATTENDANCE_REGULARIZATION', label: 'Regularization' },
                { value: 'EXPENSE', label: 'Expense' },
                { value: 'SEPARATION', label: 'Separation' },
              ]}
            />
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
            {filteredList.map((a: any) => (
              <Card key={a.id} padding="md">
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginBottom: '4px' }}>
                      <UserIcon />
                      <span style={{ fontWeight: 600, fontSize: '14px' }}>{a.requester || a.requesterName}</span>
                      <Badge variant="neutral">{a.type || a.entityType}</Badge>
                    </div>
                    <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>{a.summary || a.title}</div>
                    <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
                      Submitted: {a.submitted || a.createdAt}
                    </div>
                  </div>
                  <div style={{ display: 'flex', gap: '6px' }}>
                    <Button size="sm" variant="outline" onClick={() => handleReject(a.id)}>Reject</Button>
                    <Button size="sm" onClick={() => handleApprove(a.id)}>Approve</Button>
                  </div>
                </div>
              </Card>
            ))}
            {filteredList.length === 0 && (
              <Card padding="md" style={{ textAlign: 'center', color: 'var(--color-text-secondary)' }}>
                No pending approvals in this view.
              </Card>
            )}
          </div>
        </div>

        <Card padding="md">
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Active Delegations</h3>
          {delegationList.length > 0 ? (
            <table style={tableStyle}>
              <thead>
                <tr>
                  <th style={thStyle}>From</th>
                  <th style={thStyle}>To</th>
                  <th style={thStyle}>Range</th>
                  <th style={thStyle}>Status</th>
                </tr>
              </thead>
              <tbody>
                {delegationList.map((d: any) => (
                  <tr key={d.id} style={{ borderTop: '1px solid var(--color-border)' }}>
                    <td style={tdStyle}>{d.fromUserId}</td>
                    <td style={tdStyle}>{d.toUserId}</td>
                    <td style={tdStyle}>{d.startDate} → {d.endDate}</td>
                    <td style={tdStyle}>
                      <Badge variant={d.active ? 'success' : 'neutral'}>{d.active ? 'Active' : 'Revoked'}</Badge>
                      {d.active && (
                        <Button size="sm" variant="ghost" onClick={() => revokeDelegation.mutate(d.id)}>Revoke</Button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          ) : (
            <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>
              No active delegations. Use "Delegate Authority" to assign your approval rights to another user for a date range.
            </div>
          )}
        </Card>
      </div>

      {showDelegate && (
        <Modal isOpen={showDelegate} onClose={() => setShowDelegate(false)}>
          <ModalHeader>Delegate Approval Authority</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <input
                placeholder="Delegate To (User ID)"
                value={delegateTo}
                onChange={(e: any) => setDelegateTo(e.target.value)}
                style={{ padding: '8px 10px', border: '1px solid var(--color-border)', borderRadius: '4px', fontSize: '13px' }}
              />
              <input
                type="date"
                placeholder="Start Date"
                value={delegateFrom}
                onChange={(e: any) => setDelegateFrom(e.target.value)}
                style={{ padding: '8px 10px', border: '1px solid var(--color-border)', borderRadius: '4px', fontSize: '13px' }}
              />
              <input
                type="date"
                placeholder="End Date"
                value={delegateToDate}
                onChange={(e: any) => setDelegateToDate(e.target.value)}
                style={{ padding: '8px 10px', border: '1px solid var(--color-border)', borderRadius: '4px', fontSize: '13px' }}
              />
              <Textarea label="Reason" rows={2} placeholder="Out of office / on leave" />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowDelegate(false)}>Cancel</Button>
            <Button onClick={handleCreateDelegation} disabled={createDelegation.isPending}>
              {createDelegation.isPending ? 'Creating…' : 'Create'}
            </Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
