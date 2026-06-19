import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useSeparationRequests, useSeparationRequest, useSeparationStats,
  useCreateSeparation, useUpdateSeparationStatus, useDeleteSeparation,
  useSeparationClearance, useCompleteClearance, useAddClearance, useDeleteClearance,
  useExitInterviews, useConductExitInterview,
  useFnF, useCalculateFnF, useApproveFnF, useMarkFnFPaid,
} from '../../hooks/useSeparation';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

const statusVariant: Record<string, 'success' | 'warning' | 'info' | 'error' | 'neutral'> = {
  PENDING: 'warning', APPROVED: 'info', CLEARED: 'success', REJECTED: 'error', COMPLETED: 'success', DRAFT: 'neutral', CALCULATED: 'info', PAID: 'success',
};
const typeVariant: Record<string, 'info' | 'error' | 'neutral'> = {
  RESIGNATION: 'info', TERMINATION: 'error', RETIREMENT: 'neutral', END_OF_CONTRACT: 'neutral',
};

export default function SeparationPage() {
  const [tab, setTab] = useState<'requests' | 'clearance' | 'exit-interviews' | 'fnf'>('requests');
  const [selectedSep, setSelectedSep] = useState<string | null>(null);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Separation & Offboarding</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Manage resignations, terminations, clearance checklists, exit interviews, and final settlements
        </p>
      </div>

      <StatsCards companyId={DEMO_COMPANY} />

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['requests', 'clearance', 'exit-interviews', 'fnf'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'fnf' ? 'Final Settlement' : t === 'exit-interviews' ? 'Exit Interviews' : t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'requests' && <RequestsTab selectedSep={selectedSep} setSelectedSep={setSelectedSep} />}
      {tab === 'clearance' && <ClearanceTab />}
      {tab === 'exit-interviews' && <ExitInterviewsTab />}
      {tab === 'fnf' && <FnFTab />}
    </div>
  );
}

function StatsCards({ companyId }: { companyId: string }) {
  const { data } = useSeparationStats(companyId);
  const s = data || {};
  const cards = [
    { label: 'Total', value: (s as any).total ?? 0, color: 'var(--color-text-primary)' },
    { label: 'Pending', value: (s as any).pending ?? 0, color: 'var(--color-warning)' },
    { label: 'Approved', value: (s as any).approved ?? 0, color: 'var(--color-info)' },
    { label: 'Cleared', value: (s as any).cleared ?? 0, color: 'var(--color-success)' },
    { label: 'This Month', value: (s as any).thisMonth ?? 0, color: 'var(--color-primary)' },
    { label: 'Resignations', value: (s as any).resignations ?? 0, color: 'var(--color-info)' },
    { label: 'Terminations', value: (s as any).terminations ?? 0, color: 'var(--color-error)' },
  ];
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(130px, 1fr))', gap: '12px', marginBottom: '20px' }}>
      {cards.map(c => (
        <Card key={c.label} padding="sm" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', textTransform: 'uppercase', marginBottom: '4px' }}>{c.label}</div>
          <div style={{ fontSize: '24px', fontWeight: 700, color: c.color }}>{c.value}</div>
        </Card>
      ))}
    </div>
  );
}

function RequestsTab({ selectedSep, setSelectedSep }: { selectedSep: string | null; setSelectedSep: (id: string | null) => void }) {
  const { data } = useSeparationRequests(DEMO_COMPANY);
  const create = useCreateSeparation();
  const updateStatus = useUpdateSeparationStatus();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ employeeId: '', type: 'RESIGNATION', reason: '', lastWorkingDay: '', noticePeriodStart: '' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ Initiate Separation</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Employee</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Last Working Day</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}>Actions</th>
          </tr></thead>
          <tbody>
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(r.employeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}><Badge variant={typeVariant[r.type] || 'neutral'}>{r.type}</Badge></td>
                <td style={tdStyle}>{r.lastWorkingDay || '—'}</td>
                <td style={tdStyle}><Badge variant={statusVariant[r.status] || 'neutral'}>{r.status}</Badge></td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    {r.status === 'PENDING' && <Button size="sm" variant="outline" onClick={() => updateStatus.mutate({ id: r.id, status: 'APPROVED' })}>Approve</Button>}
                    {r.status === 'APPROVED' && <Button size="sm" variant="outline" onClick={() => updateStatus.mutate({ id: r.id, status: 'CLEARED' })}>Clear</Button>}
                    <Button size="sm" variant="ghost" onClick={() => setSelectedSep(selectedSep === r.id ? null : r.id)}>{selectedSep === r.id ? 'Close' : 'Detail'}</Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {selectedSep && <SeparationDetail separationId={selectedSep} />}

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Initiate Separation</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Employee ID" value={form.employeeId} onChange={(e: any) => setForm({ ...form, employeeId: e.target.value })} />
              <Select label="Type" value={form.type} onChange={(e: any) => setForm({ ...form, type: e.target.value })} options={[
                { value: 'RESIGNATION', label: 'Resignation' }, { value: 'TERMINATION', label: 'Termination' },
                { value: 'RETIREMENT', label: 'Retirement' }, { value: 'END_OF_CONTRACT', label: 'End of Contract' },
              ]} />
              <Textarea label="Reason" rows={2} value={form.reason} onChange={(e: any) => setForm({ ...form, reason: e.target.value })} />
              <Input label="Last Working Day" type="date" value={form.lastWorkingDay} onChange={(e: any) => setForm({ ...form, lastWorkingDay: e.target.value })} />
              <Input label="Notice Period Start" type="date" value={form.noticePeriodStart} onChange={(e: any) => setForm({ ...form, noticePeriodStart: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate({ ...form, companyId: DEMO_COMPANY }); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function SeparationDetail({ separationId }: { separationId: string }) {
  const { data: sep } = useSeparationRequest(separationId);
  const { data: clearance } = useSeparationClearance(separationId);
  const { data: exitInterviews } = useExitInterviews(separationId);
  const { data: fnf } = useFnF(separationId);
  const complete = useCompleteClearance();
  const calculate = useCalculateFnF();
  const s = sep as any;

  return (
    <Card padding="md" style={{ marginTop: '16px' }}>
      <h3 style={{ fontSize: '16px', fontWeight: 600, margin: '0 0 12px 0', color: 'var(--color-text-primary)' }}>Separation Detail</h3>
      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '12px', fontSize: '13px', marginBottom: '16px' }}>
        <div><strong>Type:</strong> <Badge variant={typeVariant[s?.type] || 'neutral'}>{s?.type}</Badge></div>
        <div><strong>Status:</strong> <Badge variant={statusVariant[s?.status] || 'neutral'}>{s?.status}</Badge></div>
        <div><strong>LWD:</strong> {s?.lastWorkingDay || '—'}</div>
        <div><strong>Reason:</strong> {s?.reason || '—'}</div>
        <div><strong>Notice Start:</strong> {s?.noticePeriodStart || '—'}</div>
        <div><strong>Notice End:</strong> {s?.noticePeriodEnd || '—'}</div>
      </div>

      <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Clearance ({(clearance || []).filter((c: any) => c.completed).length}/{(clearance || []).length} done)</h4>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '8px', marginBottom: '16px' }}>
        {(clearance || []).map((c: any) => (
          <div key={c.id} style={{ padding: '8px 12px', border: '1px solid var(--color-border)', borderRadius: '6px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', fontSize: '12px' }}>
            <div>
              <div style={{ fontWeight: 600 }}>{c.task}</div>
              <div style={{ color: 'var(--color-text-secondary)' }}>{c.department}</div>
            </div>
            {c.completed ? (
              <Badge variant="success">Done</Badge>
            ) : (
              <Button size="sm" variant="outline" onClick={() => complete.mutate({ itemId: c.id, userId: '00000000-0000-0000-0000-000000000001' })}>Clear</Button>
            )}
          </div>
        ))}
      </div>

      <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Exit Interviews ({(exitInterviews || []).length})</h4>
      {(exitInterviews || []).length === 0 && <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '16px' }}>No exit interviews conducted.</div>}
      {(exitInterviews || []).map((ei: any) => (
        <div key={ei.id} style={{ padding: '8px 12px', border: '1px solid var(--color-border)', borderRadius: '6px', marginBottom: '8px', fontSize: '12px' }}>
          <div><strong>Feedback:</strong> {ei.overallFeedback || '—'}</div>
          <div><strong>Date:</strong> {ei.conductedAt || '—'}</div>
        </div>
      ))}

      <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Final Settlement</h4>
      {(fnf || []).length === 0 ? (
        <Button size="sm" onClick={() => calculate.mutate(separationId)}>Calculate FnF</Button>
      ) : (
        <div style={{ padding: '8px 12px', border: '1px solid var(--color-border)', borderRadius: '6px', fontSize: '12px' }}>
          {(fnf || []).map((f: any) => (
            <div key={f.id} style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '8px' }}>
              <div><strong>Notice Days:</strong> {f.noticePeriodDays}</div>
              <div><strong>Encashment:</strong> ₹{(f.earnedLeaveEncashment || 0).toLocaleString()}</div>
              <div><strong>Gratuity:</strong> ₹{(f.gratuityAmount || 0).toLocaleString()}</div>
              <div><strong>Deductions:</strong> ₹{(f.deductions || 0).toLocaleString()}</div>
              <div style={{ gridColumn: 'span 4', fontWeight: 700, color: 'var(--color-success)' }}>Net: ₹{(f.netAmount || 0).toLocaleString()} — <Badge variant={statusVariant[f.status] || 'neutral'}>{f.status}</Badge></div>
            </div>
          ))}
        </div>
      )}
    </Card>
  );
}

function ClearanceTab() {
  const { data: requests } = useSeparationRequests(DEMO_COMPANY);
  const [selected, setSelected] = useState<string | null>(null);
  const { data: clearance } = useSeparationClearance(selected || '');
  const complete = useCompleteClearance();
  const list = requests || [];

  return (
    <>
      <div style={{ marginBottom: '12px' }}>
        <Select label="Select Separation" value={selected || ''} onChange={(e: any) => setSelected(e.target.value || null)} options={list.map((r: any) => ({ value: r.id, label: `${r.type} — ${(r.employeeId || '').toString().slice(0, 8)}` }))} />
      </div>
      {selected && clearance && (
        <Card padding="none">
          <table style={tableStyle}>
            <thead><tr><th style={thStyle}>Department</th><th style={thStyle}>Task</th><th style={thStyle}>Status</th><th style={thStyle}>Completed By</th><th style={thStyle}></th></tr></thead>
            <tbody>
              {clearance.map((c: any, i: number) => (
                <tr key={c.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}>{c.department}</td>
                  <td style={tdStyle}>{c.task}</td>
                  <td style={tdStyle}><Badge variant={c.completed ? 'success' : 'warning'}>{c.completed ? 'Done' : 'Pending'}</Badge></td>
                  <td style={tdStyle}>{c.completedBy || '—'}</td>
                  <td style={tdStyle}>{!c.completed && <Button size="sm" variant="outline" onClick={() => complete.mutate({ itemId: c.id, userId: '00000000-0000-0000-0000-000000000001' })}>Mark Done</Button>}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
      {!selected && <Card padding="md" style={{ textAlign: 'center', color: 'var(--color-text-secondary)' }}>Select a separation to view clearance items.</Card>}
    </>
  );
}

function ExitInterviewsTab() {
  const { data: requests } = useSeparationRequests(DEMO_COMPANY);
  const [selected, setSelected] = useState<string | null>(null);
  const { data: interviews } = useExitInterviews(selected || '');
  const conduct = useConductExitInterview();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ responses: '', overallFeedback: '', conductedBy: '' });

  return (
    <>
      <div style={{ display: 'flex', gap: '12px', marginBottom: '12px', alignItems: 'flex-end' }}>
        <div style={{ flex: 1 }}>
          <Select label="Select Separation" value={selected || ''} onChange={(e: any) => setSelected(e.target.value || null)} options={(requests || []).map((r: any) => ({ value: r.id, label: `${r.type} — ${(r.employeeId || '').toString().slice(0, 8)}` }))} />
        </div>
        {selected && <Button onClick={() => setShow(true)}>+ Conduct Interview</Button>}
      </div>
      {selected && interviews && (
        <Card padding="none">
          <table style={tableStyle}>
            <thead><tr><th style={thStyle}>Feedback</th><th style={thStyle}>Conducted By</th><th style={thStyle}>Date</th></tr></thead>
            <tbody>
              {interviews.map((ei: any, i: number) => (
                <tr key={ei.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}>{ei.overallFeedback || '—'}</td>
                  <td style={tdStyle}>{ei.conductedBy || '—'}</td>
                  <td style={tdStyle}>{ei.conductedAt || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Conduct Exit Interview</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Textarea label="Responses" rows={3} value={form.responses} onChange={(e: any) => setForm({ ...form, responses: e.target.value })} />
              <Textarea label="Overall Feedback" rows={2} value={form.overallFeedback} onChange={(e: any) => setForm({ ...form, overallFeedback: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { conduct.mutate({ separationId: selected, ...form }); setShow(false); }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function FnFTab() {
  const { data: requests } = useSeparationRequests(DEMO_COMPANY);
  const [selected, setSelected] = useState<string | null>(null);
  const { data: fnf } = useFnF(selected || '');
  const calculate = useCalculateFnF();
  const approve = useApproveFnF();
  const pay = useMarkFnFPaid();

  return (
    <>
      <div style={{ marginBottom: '12px' }}>
        <Select label="Select Separation" value={selected || ''} onChange={(e: any) => setSelected(e.target.value || null)} options={(requests || []).map((r: any) => ({ value: r.id, label: `${r.type} — ${(r.employeeId || '').toString().slice(0, 8)}` }))} />
      </div>
      {selected && (
        <>
          {(fnf || []).length === 0 ? (
            <Card padding="md" style={{ textAlign: 'center' }}>
              <div style={{ color: 'var(--color-text-secondary)', marginBottom: '12px' }}>No final settlement calculated yet.</div>
              <Button onClick={() => calculate.mutate(selected)}>Calculate FnF</Button>
            </Card>
          ) : (
            <Card padding="none">
              <table style={tableStyle}>
                <thead><tr>
                  <th style={thStyle}>Notice Days</th>
                  <th style={thStyle}>Encashment</th>
                  <th style={thStyle}>Gratuity</th>
                  <th style={thStyle}>PF</th>
                  <th style={thStyle}>Bonus</th>
                  <th style={thStyle}>Deductions</th>
                  <th style={thStyle}>Net Amount</th>
                  <th style={thStyle}>Status</th>
                  <th style={thStyle}>Actions</th>
                </tr></thead>
                <tbody>
                  {(fnf || []).map((f: any) => (
                    <tr key={f.id} style={{ borderTop: '1px solid var(--color-border)' }}>
                      <td style={tdStyle}>{f.noticePeriodDays}</td>
                      <td style={tdStyle}>₹{(f.earnedLeaveEncashment || 0).toLocaleString()}</td>
                      <td style={tdStyle}>₹{(f.gratuityAmount || 0).toLocaleString()}</td>
                      <td style={tdStyle}>₹{(f.pfBalance || 0).toLocaleString()}</td>
                      <td style={tdStyle}>₹{(f.bonusAmount || 0).toLocaleString()}</td>
                      <td style={tdStyle}>₹{(f.deductions || 0).toLocaleString()}</td>
                      <td style={tdStyle}><strong style={{ color: 'var(--color-success)' }}>₹{(f.netAmount || 0).toLocaleString()}</strong></td>
                      <td style={tdStyle}><Badge variant={statusVariant[f.status] || 'neutral'}>{f.status}</Badge></td>
                      <td style={tdStyle}>
                        <div style={{ display: 'flex', gap: '4px' }}>
                          {f.status === 'CALCULATED' && <Button size="sm" variant="outline" onClick={() => approve.mutate(f.id)}>Approve</Button>}
                          {f.status === 'APPROVED' && <Button size="sm" variant="outline" onClick={() => pay.mutate(f.id)}>Mark Paid</Button>}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </Card>
          )}
        </>
      )}
    </>
  );
}
