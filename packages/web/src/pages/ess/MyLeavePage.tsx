import React, { useState } from 'react';
import { Card, Button, Input, Select, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Textarea } from '@uhr/design-system';
import { useMyLeaves, useLeaveBalances, useCreateLeave, useLeaveBalanceSummary, useHolidays, useMyPolicyAssignments, useEvaluateLeave, useLeaveTypes } from '../../hooks/useLeave';
import { useSubmitApproval } from '../../hooks/useApprovals';
import { useAuthStore } from '../../store/authStore';

const fallbackBalances = [
  { type: 'Casual Leave (CL)', total: 12, used: 3, available: 9 },
  { type: 'Sick Leave (SL)', total: 12, used: 1, available: 11 },
  { type: 'Earned Leave (EL)', total: 24, used: 4, available: 20 },
  { type: 'Maternity Leave', total: 180, used: 0, available: 180 },
  { type: 'Compensatory Off', total: 2, used: 0, available: 2 },
];

const fallbackApplications = [
  { id: '1', type: 'Casual Leave', from: '2026-05-10', to: '2026-05-12', days: 3, reason: 'Family function', status: 'APPROVED' },
  { id: '2', type: 'Sick Leave', from: '2026-04-20', to: '2026-04-20', days: 1, reason: 'Fever', status: 'APPROVED' },
  { id: '3', type: 'Casual Leave', from: '2026-06-15', to: '2026-06-16', days: 2, reason: 'Personal work', status: 'PENDING' },
  { id: '4', type: 'Earned Leave', from: '2026-03-25', to: '2026-03-28', days: 4, reason: 'Vacation', status: 'APPROVED' },
];

function UmbrellaIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M23 12a11 11 0 0 0-22 0" />
      <path d="M12 12v7a3 3 0 0 0 6 0" />
      <line x1="12" y1="2" x2="12" y2="4" />
    </svg>
  );
}

function SunIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="5" />
      <line x1="12" y1="1" x2="12" y2="3" />
      <line x1="12" y1="21" x2="12" y2="23" />
      <line x1="4.22" y1="4.22" x2="5.64" y2="5.64" />
      <line x1="18.36" y1="18.36" x2="19.78" y2="19.78" />
      <line x1="1" y1="12" x2="3" y2="12" />
      <line x1="21" y1="12" x2="23" y2="12" />
      <line x1="4.22" y1="19.78" x2="5.64" y2="18.36" />
      <line x1="18.36" y1="5.64" x2="19.78" y2="4.22" />
    </svg>
  );
}

function HeartIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z" />
    </svg>
  );
}

function ClockIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="10" />
      <polyline points="12 6 12 12 16 14" />
    </svg>
  );
}

function StarIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2" />
    </svg>
  );
}

const leaveIcons: Record<string, React.ReactNode> = {
  'Casual Leave (CL)': <SunIcon />,
  'Sick Leave (SL)': <HeartIcon />,
  'Earned Leave (EL)': <UmbrellaIcon />,
  'Maternity Leave': <HeartIcon />,
  'Compensatory Off': <ClockIcon />,
};

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '12px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.5px', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '12px 16px', fontSize: '14px' };

export default function MyLeavePage() {
  const user = useAuthStore(s => s.user);
  const employeeId = user?.id || 'me';
  const currentYear = new Date().getFullYear();
  const { data: balances } = useLeaveBalances(employeeId);
  const { data: applications } = useMyLeaves(employeeId);
  const { data: balanceSummary } = useLeaveBalanceSummary(employeeId, currentYear);
  const { data: holidays } = useHolidays({ year: currentYear });
  const { data: policyAssignments } = useMyPolicyAssignments(employeeId);
  const { data: leaveTypes } = useLeaveTypes();
  const createLeave = useCreateLeave();
  const submitApproval = useSubmitApproval();
  const evaluateLeave = useEvaluateLeave();

  const [showApply, setShowApply] = useState(false);
  const [leaveType, setLeaveType] = useState('CL');
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');
  const [reason, setReason] = useState('');
  const [evalResult, setEvalResult] = useState<any>(null);

  const balanceList = (balances && balances.length > 0) ? balances : fallbackBalances;
  const appList = (applications && applications.length > 0) ? applications : fallbackApplications;
  const holidayList = (holidays && holidays.length > 0) ? holidays : [];
  const upcomingHolidays = holidayList.slice(0, 5);

  const handleEvaluate = async () => {
    if (!fromDate || !toDate) return;
    try {
      const type = (leaveTypes || []).find((t: any) => t.code === leaveType);
      if (!type) { alert('Unknown leave type'); return; }
      const res = await evaluateLeave.mutateAsync({
        employeeId,
        leaveTypeId: type.id,
        fromDate,
        toDate,
      });
      setEvalResult(res);
    } catch {
      setEvalResult(null);
    }
  };

  const handleSubmit = async () => {
    if (!fromDate || !toDate) { alert('Please select dates'); return; }
    try {
      const days = Math.ceil((new Date(toDate).getTime() - new Date(fromDate).getTime()) / 86400000) + 1;
      const created = await createLeave.mutateAsync({
        employeeId,
        type: leaveType,
        fromDate,
        toDate,
        days,
        reason,
        status: 'PENDING',
      });
      await submitApproval.mutateAsync({
        requesterId: employeeId,
        entityType: 'LEAVE',
        entityId: created?.id || created?.leaveId,
        workflowKey: 'LEAVE_APPROVAL',
        title: `${leaveType} from ${fromDate} to ${toDate}`,
        payload: { reason, days, type: leaveType },
      });
      setShowApply(false);
      setFromDate(''); setToDate(''); setReason(''); setLeaveType('CL'); setEvalResult(null);
    } catch (e: any) {
      alert('Failed to submit leave: ' + (e?.message || 'Unknown error'));
    }
  };

  const statusVariant = (s: string) => {
    if (s === 'APPROVED') return 'success';
    if (s === 'PENDING') return 'warning';
    if (s === 'REJECTED') return 'error';
    return 'neutral';
  };

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>My Leave</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>View leave balances, apply for leave, and track application status</p>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(5, 1fr)', gap: '12px', marginBottom: '24px' }}>
        {balanceList.map((b: any, i: number) => (
          <Card key={i} padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s, transform 0.2s' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '6px', marginBottom: '6px' }}>
              {leaveIcons[b.type || b.leaveType] || <StarIcon />}
              <span style={{ fontSize: '12px', color: 'var(--color-text-secondary)', lineHeight: 1.2 }}>{b.type || b.leaveType}</span>
            </div>
            <div style={{ fontSize: '28px', fontWeight: 700, color: 'var(--color-text-primary)' }}>{b.available ?? b.balance ?? 0}</div>
            <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>
              of {b.total ?? b.totalDays ?? 0} days
            </div>
          </Card>
        ))}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr', gap: '16px', marginBottom: '24px' }}>
        <Card padding="md">
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>My Leave Policy</h3>
          {policyAssignments && policyAssignments.length > 0 ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
              {policyAssignments.map((p: any) => (
                <div key={p.id || p.policyId} style={{ padding: '8px 12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '6px', fontSize: '13px' }}>
                  <div style={{ fontWeight: 600 }}>{p.policyName || p.name}</div>
                  <div style={{ color: 'var(--color-text-secondary)', fontSize: '12px', marginTop: '2px' }}>
                    Annual: {p.annualQuota ?? '-'} • Accrual: {p.accrualType ?? 'monthly'} • Carry-forward: {p.maxCarryForward ?? 0}
                  </div>
                </div>
              ))}
            </div>
          ) : (
            <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>
              {balanceSummary?.policyName || 'Default HR policy'} is currently applied.
            </div>
          )}
        </Card>
        <Card padding="md">
          <h3 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '12px' }}>Upcoming Holidays</h3>
          {upcomingHolidays.length > 0 ? (
            <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
              {upcomingHolidays.map((h: any) => (
                <div key={h.id} style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', padding: '4px 0', borderBottom: '1px solid var(--color-border)' }}>
                  <span>{h.name || h.holidayName}</span>
                  <span style={{ color: 'var(--color-text-secondary)' }}>{h.date || h.holidayDate}</span>
                </div>
              ))}
            </div>
          ) : (
            <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>No holidays configured yet.</div>
          )}
        </Card>
      </div>

      <Card padding="md" style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600 }}>Quick Actions</h3>
          <div style={{ display: 'flex', gap: '8px' }}>
            <Button onClick={() => setShowApply(true)}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="12" y1="5" x2="12" y2="19" /><line x1="5" y1="12" x2="19" y2="12" /></svg>
              Apply for Leave
            </Button>
            <Button variant="outline">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><rect x="3" y="4" width="18" height="18" rx="2" ry="2" /><line x1="16" y1="2" x2="16" y2="6" /><line x1="8" y1="2" x2="8" y2="6" /><line x1="3" y1="10" x2="21" y2="10" /></svg>
              Leave Calendar
            </Button>
            <Button variant="ghost">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" /></svg>
              Team Calendar
            </Button>
          </div>
        </div>
      </Card>

      <Card padding="none">
        <div style={{ padding: '16px', borderBottom: '1px solid var(--color-border)' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600 }}>My Leave History</h3>
        </div>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Type</th>
              <th style={thStyle}>From</th>
              <th style={thStyle}>To</th>
              <th style={{ ...thStyle, textAlign: 'center' }}>Days</th>
              <th style={thStyle}>Reason</th>
              <th style={thStyle}>Status</th>
            </tr>
          </thead>
          <tbody>
            {appList.map((a: any, i: number) => (
              <tr
                key={a.id}
                style={{
                  borderTop: '1px solid var(--color-border)',
                  background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)',
                  transition: 'background 0.15s',
                  cursor: 'default',
                }}
                onMouseEnter={(e) => { e.currentTarget.style.background = 'var(--color-bg-hover, #f0f0f0)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.background = i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)'; }}
              >
                <td style={tdStyle}>{a.type || a.leaveType}</td>
                <td style={tdStyle}>{a.from || a.fromDate}</td>
                <td style={tdStyle}>{a.to || a.toDate}</td>
                <td style={{ ...tdStyle, textAlign: 'center' }}>{a.days}</td>
                <td style={tdStyle}>{a.reason}</td>
                <td style={tdStyle}>
                  <Badge variant={statusVariant(a.status)}>{a.status}</Badge>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {showApply && (
        <Modal isOpen={showApply} onClose={() => setShowApply(false)}>
          <ModalHeader>Apply for Leave</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Select
                label="Leave Type"
                value={leaveType}
                onChange={(e: any) => setLeaveType(e.target.value)}
                options={[
                  { value: 'CL', label: 'Casual Leave' },
                  { value: 'SL', label: 'Sick Leave' },
                  { value: 'EL', label: 'Earned Leave' },
                  { value: 'CO', label: 'Compensatory Off' },
                ]}
              />
              <Input label="From Date" type="date" value={fromDate} onChange={(e: any) => { setFromDate(e.target.value); setEvalResult(null); }} />
              <Input label="To Date" type="date" value={toDate} onChange={(e: any) => { setToDate(e.target.value); setEvalResult(null); }} />
              <Button variant="outline" size="sm" onClick={handleEvaluate} disabled={!fromDate || !toDate || evaluateLeave.isPending}>
                {evaluateLeave.isPending ? 'Checking…' : 'Check Eligibility'}
              </Button>
              {evalResult && (
                <div style={{ padding: '10px 12px', background: evalResult.eligible ? 'var(--color-success-bg, #e8f5e9)' : 'var(--color-error-bg, #fde8e8)', borderRadius: '6px', fontSize: '12px' }}>
                  {evalResult.eligible ? (
                    <>Eligible: {evalResult.netDays ?? evalResult.workingDays ?? '-'} working days will be deducted.
                    {evalResult.willExceed && <div>Warning: exceeds available balance by {evalResult.exceedBy} days.</div>}</>
                  ) : (
                    <>Not eligible: {evalResult.reason || 'see policy rules'}</>
                  )}
                </div>
              )}
              <Textarea label="Reason" rows={3} value={reason} onChange={(e: any) => setReason(e.target.value)} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowApply(false)}>Cancel</Button>
            <Button onClick={handleSubmit} disabled={createLeave.isPending || submitApproval.isPending}>
              {createLeave.isPending || submitApproval.isPending ? 'Submitting...' : 'Submit'}
            </Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
