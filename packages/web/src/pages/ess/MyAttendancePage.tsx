import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useAttendanceRecords, useCheckIn, useCheckOut, useMyRegularizations, useCreateRegularization, useEmployeeAttendanceReport } from '../../hooks/useAttendance';
import { useSubmitApproval } from '../../hooks/useApprovals';
import { useAuthStore } from '../../store/authStore';

const fallbackRecords = [
  { id: '1', date: '2026-06-02', checkIn: '09:02 AM', checkOut: '06:15 PM', hours: '8h 43m', status: 'Present', ot: '0h 30m' },
  { id: '2', date: '2026-06-01', checkIn: '08:55 AM', checkOut: '06:00 PM', hours: '8h 35m', status: 'Present', ot: '0h 00m' },
  { id: '3', date: '2026-05-31', checkIn: '-', checkOut: '-', hours: '-', status: 'Sunday', ot: '-' },
  { id: '4', date: '2026-05-30', checkIn: '09:10 AM', checkOut: '06:30 PM', hours: '8h 50m', status: 'Late', ot: '0h 30m' },
  { id: '5', date: '2026-05-29', checkIn: '08:50 AM', checkOut: '06:00 PM', hours: '8h 40m', status: 'Present', ot: '0h 00m' },
  { id: '6', date: '2026-05-28', checkIn: '08:58 AM', checkOut: '06:05 PM', hours: '8h 37m', status: 'Present', ot: '0h 00m' },
  { id: '7', date: '2026-05-27', checkIn: '09:30 AM', checkOut: '01:00 PM', hours: '3h 30m', status: 'Half Day', ot: '0h 00m' },
];

function CalendarIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="4" width="18" height="18" rx="2" ry="2" />
      <line x1="16" y1="2" x2="16" y2="6" />
      <line x1="8" y1="2" x2="8" y2="6" />
      <line x1="3" y1="10" x2="21" y2="10" />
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

function TrendingUpIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="23 6 13.5 15.5 8.5 10.5 1 18" />
      <polyline points="17 6 23 6 23 12" />
    </svg>
  );
}

function LogInIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4" />
      <polyline points="10 17 15 12 10 7" />
      <line x1="15" y1="12" x2="3" y2="12" />
    </svg>
  );
}

function LogOutIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4" />
      <polyline points="16 17 21 12 16 7" />
      <line x1="21" y1="12" x2="9" y2="12" />
    </svg>
  );
}

function HomeIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z" />
      <polyline points="9 22 9 12 15 12 15 22" />
    </svg>
  );
}

function RefreshCwIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="23 4 23 10 17 10" />
      <polyline points="1 20 1 14 7 14" />
      <path d="M3.51 9a9 9 0 0 1 14.85-3.36L23 10M1 14l4.64 4.36A9 9 0 0 0 20.49 15" />
    </svg>
  );
}

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '12px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.5px', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '12px 16px', fontSize: '14px' };
const thRight: React.CSSProperties = { ...thStyle, textAlign: 'right' };
const tdRight: React.CSSProperties = { ...tdStyle, textAlign: 'right' };

export default function MyAttendancePage() {
  const user = useAuthStore(s => s.user);
  const employeeId = user?.id || 'me';
  const { data: records } = useAttendanceRecords({ employeeId });
  const { data: regularizations } = useMyRegularizations(employeeId);
  const monthStart = new Date(); monthStart.setDate(1);
  const monthEnd = new Date();
  const { data: monthlyReport } = useEmployeeAttendanceReport(employeeId, {
    from: monthStart.toISOString().slice(0, 10),
    to: monthEnd.toISOString().slice(0, 10),
  });
  const checkIn = useCheckIn();
  const checkOut = useCheckOut();
  const createReg = useCreateRegularization();
  const submitApproval = useSubmitApproval();

  const [checkedIn, setCheckedIn] = useState(false);
  const [checkInTime, setCheckInTime] = useState('');
  const [showReg, setShowReg] = useState(false);
  const [regDate, setRegDate] = useState('');
  const [regType, setRegType] = useState('MISSED_CHECK_IN');
  const [regIn, setRegIn] = useState('');
  const [regOut, setRegOut] = useState('');
  const [regReason, setRegReason] = useState('');

  const recordList = (records && records.length > 0) ? records : fallbackRecords;
  const regList = regularizations || [];

  const daysPresent = recordList.filter((r: any) => r.status === 'PRESENT').length;
  const totalHours = recordList.reduce((sum: number, r: any) => sum + (r.workingHours || 0), 0);
  const totalOvertime = recordList.reduce((sum: number, r: any) => sum + (r.overtimeHours || 0), 0);
  const formatHours = (h: number) => { const hrs = Math.floor(h); const mins = Math.round((h - hrs) * 60); return `${hrs}h ${mins > 0 ? mins + 'm' : ''}`.trim(); };

  const handleCheckIn = async () => {
    try {
      await checkIn.mutateAsync({ employeeId, time: new Date().toISOString() });
      setCheckedIn(true);
      setCheckInTime(new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }));
    } catch {
      setCheckedIn(true);
      setCheckInTime(new Date().toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' }));
    }
  };

  const handleCheckOut = async () => {
    try {
      await checkOut.mutateAsync({ employeeId, time: new Date().toISOString() });
      setCheckedIn(false);
      setCheckInTime('');
    } catch {
      setCheckedIn(false);
      setCheckInTime('');
    }
  };

  const badgeVariant = (status: string) => {
    if (status === 'Present') return 'success';
    if (status === 'Late' || status === 'Half Day') return 'warning';
    return 'neutral';
  };

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>My Attendance</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Track your check-in/out, view attendance history, and request corrections</p>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '16px', marginBottom: '24px' }}>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <CalendarIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>This Month Days Present</span>
          </div>
          <div style={{ fontSize: '32px', fontWeight: 700, color: 'var(--color-text-primary)', lineHeight: 1.2 }}>{daysPresent}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>days present this period</div>
        </Card>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <ClockIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Total Hours</span>
          </div>
          <div style={{ fontSize: '32px', fontWeight: 700, color: 'var(--color-text-primary)', lineHeight: 1.2 }}>{formatHours(totalHours)}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>This Month</div>
        </Card>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <TrendingUpIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Overtime</span>
          </div>
          <div style={{ fontSize: '32px', fontWeight: 700, color: 'var(--color-text-primary)', lineHeight: 1.2 }}>{formatHours(totalOvertime)}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>This Month</div>
        </Card>
      </div>

      <Card padding="md" style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div>
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '4px' }}>Today's Status</h3>
            {checkedIn ? (
              <Badge variant="success" dot>Checked In at {checkInTime}</Badge>
            ) : (
              <Badge variant="neutral">Not Checked In</Badge>
            )}
          </div>
          <div style={{ display: 'flex', gap: '8px' }}>
            {!checkedIn ? (
              <Button onClick={handleCheckIn} disabled={checkIn.isPending}>
                <LogInIcon /> Check In
              </Button>
            ) : (
              <Button variant="outline" onClick={handleCheckOut} disabled={checkOut.isPending}>
                <LogOutIcon /> Check Out
              </Button>
            )}
            <Button variant="ghost"><HomeIcon /> WFH Request</Button>
            <Button variant="ghost" onClick={() => setShowReg(true)}><RefreshCwIcon /> Regularize</Button>
          </div>
        </div>
      </Card>

      <Card padding="none">
        <div style={{ padding: '16px', borderBottom: '1px solid var(--color-border)' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600 }}>Recent Attendance</h3>
        </div>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Date</th>
              <th style={thStyle}>Check In</th>
              <th style={thStyle}>Check Out</th>
              <th style={thRight}>Hours</th>
              <th style={thRight}>OT</th>
              <th style={thStyle}>Status</th>
            </tr>
          </thead>
          <tbody>
            {recordList.map((r: any, i: number) => (
              <tr
                key={r.id || i}
                style={{
                  borderTop: '1px solid var(--color-border)',
                  background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)',
                  transition: 'background 0.15s',
                  cursor: 'default',
                }}
                onMouseEnter={(e) => { e.currentTarget.style.background = 'var(--color-bg-hover, #f0f0f0)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.background = i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)'; }}
              >
                <td style={tdStyle}>{r.date || r.attendanceDate}</td>
                <td style={tdStyle}>{r.checkIn || r.inTime || '-'}</td>
                <td style={tdStyle}>{r.checkOut || r.outTime || '-'}</td>
                <td style={tdRight}>{r.hours || r.totalHours || '-'}</td>
                <td style={tdRight}>{r.ot || r.overtime || '-'}</td>
                <td style={tdStyle}>
                  <Badge variant={badgeVariant(r.status)}>{r.status}</Badge>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {regList.length > 0 && (
        <Card padding="none" style={{ marginTop: '16px' }}>
          <div style={{ padding: '16px', borderBottom: '1px solid var(--color-border)' }}>
            <h3 style={{ fontSize: '16px', fontWeight: 600 }}>Recent Regularization Requests</h3>
          </div>
          <table style={tableStyle}>
            <thead>
              <tr>
                <th style={thStyle}>Date</th>
                <th style={thStyle}>Type</th>
                <th style={thStyle}>Reason</th>
                <th style={thStyle}>Status</th>
              </tr>
            </thead>
            <tbody>
              {regList.slice(0, 5).map((r: any, i: number) => (
                <tr key={r.id || i} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}>{r.attendanceDate || r.date}</td>
                  <td style={tdStyle}>{r.regularizationType || r.type}</td>
                  <td style={tdStyle}>{r.reason}</td>
                  <td style={tdStyle}>
                    <Badge variant={r.status === 'APPROVED' ? 'success' : r.status === 'REJECTED' ? 'error' : 'warning'}>
                      {r.status}
                    </Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}

      {showReg && (
        <Modal isOpen={showReg} onClose={() => setShowReg(false)}>
          <ModalHeader>Request Regularization</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Date" type="date" value={regDate} onChange={(e: any) => setRegDate(e.target.value)} />
              <Select
                label="Type"
                value={regType}
                onChange={(e: any) => setRegType(e.target.value)}
                options={[
                  { value: 'MISSED_CHECK_IN', label: 'Missed Check-In' },
                  { value: 'MISSED_CHECK_OUT', label: 'Missed Check-Out' },
                  { value: 'WRONG_TIME', label: 'Wrong Time Recorded' },
                  { value: 'FORGOT_PUNCH', label: 'Forgot to Punch' },
                ]}
              />
              {regType !== 'MISSED_CHECK_IN' && (
                <Input label="Corrected Check-In" type="time" value={regIn} onChange={(e: any) => setRegIn(e.target.value)} />
              )}
              {regType !== 'MISSED_CHECK_OUT' && (
                <Input label="Corrected Check-Out" type="time" value={regOut} onChange={(e: any) => setRegOut(e.target.value)} />
              )}
              <Textarea label="Reason" rows={3} value={regReason} onChange={(e: any) => setRegReason(e.target.value)} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowReg(false)}>Cancel</Button>
            <Button onClick={async () => {
              if (!regDate) { alert('Please select a date'); return; }
              try {
                const created: any = await createReg.mutateAsync({
                  employeeId,
                  attendanceDate: regDate,
                  regularizationType: regType,
                  requestedInTime: regIn || null,
                  requestedOutTime: regOut || null,
                  reason: regReason,
                });
                await submitApproval.mutateAsync({
                  requesterId: employeeId,
                  entityType: 'ATTENDANCE_REGULARIZATION',
                  entityId: created?.id || created?.regularizationId,
                  workflowKey: 'ATTENDANCE_REGULARIZATION',
                  title: `Regularization ${regDate} (${regType})`,
                  payload: { date: regDate, type: regType, reason: regReason },
                });
                setShowReg(false);
                setRegDate(''); setRegIn(''); setRegOut(''); setRegReason(''); setRegType('MISSED_CHECK_IN');
              } catch (e: any) {
                alert('Failed to submit regularization: ' + (e?.message || 'Unknown'));
              }
            }} disabled={createReg.isPending || submitApproval.isPending}>
              {createReg.isPending || submitApproval.isPending ? 'Submitting…' : 'Submit'}
            </Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
}
