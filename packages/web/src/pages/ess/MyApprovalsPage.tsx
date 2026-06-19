import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Textarea } from '@uhr/design-system';
import { usePendingApprovals, useMyRequests, useDecideApproval, useApprovalHistory, useApprovalComments, useAddApprovalComment } from '../../hooks/useApprovals';
import { useAuthStore } from '../../store/authStore';

const fallbackPending = [
  { id: '1', requester: 'Priya Patel', type: 'Leave Application', summary: 'CL 2 days - Personal work', submitted: '2026-06-02', priority: 'NORMAL' },
  { id: '2', requester: 'Tom Anderson', type: 'Leave Application', summary: 'SL 1 day - Doctor appointment', submitted: '2026-06-02', priority: 'HIGH' },
  { id: '3', requester: 'David Kim', type: 'Expense Claim', summary: 'Travel - $320 (Client visit)', submitted: '2026-06-01', priority: 'NORMAL' },
  { id: '4', requester: 'Emily Brown', type: 'Resignation', summary: 'Resignation - 30 days notice', submitted: '2026-05-30', priority: 'HIGH' },
];

const fallbackMine = [
  { id: '1', type: 'Leave Application', summary: 'CL 3 days - Family function', submitted: '2026-05-10', status: 'APPROVED' },
  { id: '2', type: 'Expense Claim', summary: 'Travel - $150 (Conference)', submitted: '2026-04-20', status: 'APPROVED' },
  { id: '3', type: 'WFH Request', summary: 'WFH 2 days - Internet issue', submitted: '2026-06-02', status: 'PENDING' },
  { id: '4', type: 'Document Request', summary: 'Experience letter request', submitted: '2026-05-25', status: 'REJECTED' },
];

function CheckCircleIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14" />
      <polyline points="22 4 12 14.01 9 11.01" />
    </svg>
  );
}

function XCircleIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" />
      <line x1="15" y1="9" x2="9" y2="15" />
      <line x1="9" y1="9" x2="15" y2="15" />
    </svg>
  );
}

function EyeIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
      <circle cx="12" cy="12" r="3" />
    </svg>
  );
}

function AlertTriangleIcon() {
  return (
    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z" />
      <line x1="12" y1="9" x2="12" y2="13" />
      <line x1="12" y1="17" x2="12.01" y2="17" />
    </svg>
  );
}

function ClipboardIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2" />
      <rect x="8" y="2" width="8" height="4" rx="1" ry="1" />
    </svg>
  );
}

function SendIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="22" y1="2" x2="11" y2="13" />
      <polygon points="22 2 15 22 11 13 2 9 22 2" />
    </svg>
  );
}

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '12px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.5px', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '12px 16px', fontSize: '14px' };

export default function MyApprovalsPage() {
  const user = useAuthStore(s => s.user);
  const employeeId = user?.id || 'me';
  const { data: pending } = usePendingApprovals();
  const { data: mine } = useMyRequests(employeeId);
  const decide = useDecideApproval();

  const [viewingId, setViewingId] = useState<string | null>(null);
  const [commentText, setCommentText] = useState('');

  const pendingList = (pending && pending.length > 0) ? pending : fallbackPending;
  const mineList = (mine && mine.length > 0) ? mine : fallbackMine;

  const handleApprove = (id: string) => {
    decide.mutate({ id, decision: { approved: true } }, {
      onSuccess: () => alert('Approved'),
      onError: (e: any) => alert('Failed: ' + (e?.message || 'Unknown')),
    });
  };

  const handleReject = (id: string) => {
    const reason = window.prompt('Reason for rejection:') || '';
    decide.mutate({ id, decision: { approved: false, comment: reason } }, {
      onSuccess: () => alert('Rejected'),
      onError: (e: any) => alert('Failed: ' + (e?.message || 'Unknown')),
    });
  };

  const statusVariant = (s: string) => {
    if (s === 'APPROVED') return 'success';
    if (s === 'PENDING' || s === 'IN_PROGRESS') return 'warning';
    if (s === 'REJECTED') return 'error';
    return 'neutral';
  };

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>My Approvals</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Approve or reject pending requests and track your submitted requests</p>
      </div>

      <h3 style={{ fontSize: '18px', fontWeight: 600, marginBottom: '12px', display: 'flex', alignItems: 'center', gap: '8px' }}>
        <ClipboardIcon />
        Pending My Action ({pendingList.length})
      </h3>
      <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', marginBottom: '32px' }}>
        {pendingList.map((a: any) => (
          <Card
            key={a.id}
            padding="md"
            style={{
              transition: 'box-shadow 0.2s, transform 0.15s',
              cursor: 'default',
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '4px', flexWrap: 'wrap' }}>
                  <span style={{ fontWeight: 600, fontSize: '14px' }}>{a.requester || a.requesterName}</span>
                  <Badge variant="neutral">{a.type || a.entityType}</Badge>
                  {(a.priority === 'HIGH' || a.priority === 'URGENT') && (
                    <Badge variant="error" dot>
                      <AlertTriangleIcon /> URGENT
                    </Badge>
                  )}
                </div>
                <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginBottom: '4px' }}>{a.summary || a.title}</div>
                <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>
                  Submitted: {a.submitted || a.createdAt}
                </div>
              </div>
              <div style={{ display: 'flex', gap: '8px', marginLeft: '16px', flexShrink: 0 }}>
                <Button size="sm" variant="ghost" onClick={() => setViewingId(a.id)}><EyeIcon /> View</Button>
                <Button size="sm" variant="outline" onClick={() => handleReject(a.id)} disabled={decide.isPending}>
                  <XCircleIcon /> Reject
                </Button>
                <Button size="sm" onClick={() => handleApprove(a.id)} disabled={decide.isPending}>
                  <CheckCircleIcon /> Approve
                </Button>
              </div>
            </div>
          </Card>
        ))}
      </div>

      <h3 style={{ fontSize: '18px', fontWeight: 600, marginBottom: '12px', display: 'flex', alignItems: 'center', gap: '8px' }}>
        <SendIcon />
        My Requests
      </h3>
      <Card padding="none">
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Type</th>
              <th style={thStyle}>Summary</th>
              <th style={thStyle}>Submitted</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Action</th>
            </tr>
          </thead>
          <tbody>
            {mineList.map((r: any, i: number) => (
              <tr
                key={r.id}
                style={{
                  borderTop: '1px solid var(--color-border)',
                  background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)',
                  transition: 'background 0.15s',
                  cursor: 'default',
                }}
                onMouseEnter={(e) => { e.currentTarget.style.background = 'var(--color-bg-hover, #f0f0f0)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.background = i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)'; }}
              >
                <td style={tdStyle}>{r.type || r.entityType}</td>
                <td style={tdStyle}>{r.summary || r.title}</td>
                <td style={tdStyle}>{r.submitted || r.createdAt}</td>
                <td style={tdStyle}>
                  <Badge variant={statusVariant(r.status)} dot>{r.status}</Badge>
                </td>
                <td style={tdStyle}>
                  <Button size="sm" variant="ghost" onClick={() => setViewingId(r.id)}><EyeIcon /> View</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {viewingId && (
        <Modal isOpen={!!viewingId} onClose={() => { setViewingId(null); setCommentText(''); }}>
          <ModalHeader>Approval Details</ModalHeader>
          <ModalBody>
            <ApprovalDetail id={viewingId} onCommentText={setCommentText} commentText={commentText} />
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => { setViewingId(null); setCommentText(''); }}>Close</Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}

function ApprovalDetail({ id, commentText, onCommentText }: { id: string; commentText: string; onCommentText: (s: string) => void }) {
  const { data: history } = useApprovalHistory(id);
  const { data: comments } = useApprovalComments(id);
  const addComment = useAddApprovalComment();
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
      <div>
        <h4 style={{ fontSize: '13px', fontWeight: 600, marginBottom: '8px' }}>Workflow History</h4>
        {history && history.length > 0 ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
            {history.map((h: any, i: number) => (
              <div key={h.id || i} style={{ fontSize: '12px', padding: '8px 12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '4px' }}>
                <Badge variant="neutral">{h.action || h.eventType}</Badge> by {h.actorName || h.actorId} • {h.createdAt}
                {h.comment && <div style={{ color: 'var(--color-text-secondary)', marginTop: '4px' }}>{h.comment}</div>}
              </div>
            ))}
          </div>
        ) : (
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>No history yet.</div>
        )}
      </div>
      <div>
        <h4 style={{ fontSize: '13px', fontWeight: 600, marginBottom: '8px' }}>Comments</h4>
        {comments && comments.length > 0 ? (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
            {comments.map((c: any) => (
              <div key={c.id} style={{ fontSize: '12px', padding: '8px 12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '4px' }}>
                <div style={{ fontWeight: 600 }}>{c.actorName || c.actorId} • {c.createdAt}</div>
                <div style={{ color: 'var(--color-text-secondary)', marginTop: '2px' }}>{c.comment || c.body}</div>
              </div>
            ))}
          </div>
        ) : (
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>No comments.</div>
        )}
        <div style={{ display: 'flex', gap: '8px', marginTop: '8px' }}>
          <Textarea rows={2} value={commentText} onChange={(e: any) => onCommentText(e.target.value)} placeholder="Add a comment…" />
          <Button size="sm" onClick={() => {
            if (!commentText.trim()) return;
            addComment.mutate({ id, data: { comment: commentText } });
            onCommentText('');
          }} disabled={addComment.isPending || !commentText.trim()}>Post</Button>
        </div>
      </div>
    </div>
  );
}
