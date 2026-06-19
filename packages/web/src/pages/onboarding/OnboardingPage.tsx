import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useOnboardingRecords, useOnboardingRecord, useOnboardingStats,
  useCreateOnboarding, useUpdateOnboardingStage, useCompleteOnboarding, useDeleteOnboarding,
  useOnboardingTasks, useCreateOnboardingTask, useCompleteOnboardingTask, useDeleteOnboardingTask,
  useChecklistProgress,
  useOnboardingDocuments, useUploadOnboardingDocument, useVerifyOnboardingDocument,
  useOnboardingTemplates, useCreateOnboardingTemplate, useDeleteOnboardingTemplate,
} from '../../hooks/useOnboarding';

const STAGES = ['PRE_JOINING', 'DAY_1', 'WEEK_1', 'MONTH_1', 'PROBATION', 'COMPLETED'];
const TABLE_STATUSES = ['PRE_JOINING', 'DAY_1', 'WEEK_1', 'MONTH_1', 'PROBATION', 'COMPLETED'];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

export default function OnboardingPage() {
  const [tab, setTab] = useState<'records' | 'templates'>('records');
  const [selectedRecord, setSelectedRecord] = useState<string | null>(null);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Onboarding</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Manage new hire onboarding, checklists, document verification, and task templates
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
        <Button size="sm" variant={tab === 'records' ? 'primary' : 'outline'} onClick={() => setTab('records')}>Records</Button>
        <Button size="sm" variant={tab === 'templates' ? 'primary' : 'outline'} onClick={() => setTab('templates')}>Task Templates</Button>
      </div>

      {tab === 'records' && <RecordsTab selectedRecord={selectedRecord} setSelectedRecord={setSelectedRecord} />}
      {tab === 'templates' && <TemplatesTab />}
    </div>
  );
}

function StatsCards({ companyId }: { companyId: string }) {
  const { data } = useOnboardingStats(companyId);
  const s = data || {};
  const cards = [
    { label: 'Active', value: (s as any).active ?? 0, color: 'var(--color-info)' },
    { label: 'Pre-Joining', value: (s as any).preJoining ?? 0, color: 'var(--color-warning)' },
    { label: 'Day 1', value: (s as any).day1 ?? 0, color: 'var(--color-primary)' },
    { label: 'On Probation', value: (s as any).probation ?? 0, color: 'var(--color-warning)' },
    { label: 'Completed', value: (s as any).completed ?? 0, color: 'var(--color-success)' },
    { label: 'Total', value: (s as any).total ?? 0, color: 'var(--color-text-primary)' },
  ];
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '12px', marginBottom: '20px' }}>
      {cards.map(c => (
        <Card key={c.label} padding="sm" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', textTransform: 'uppercase', marginBottom: '4px' }}>{c.label}</div>
          <div style={{ fontSize: '24px', fontWeight: 700, color: c.color }}>{c.value}</div>
        </Card>
      ))}
    </div>
  );
}

function RecordsTab({ selectedRecord, setSelectedRecord }: { selectedRecord: string | null; setSelectedRecord: (id: string | null) => void }) {
  const { data: records } = useOnboardingRecords(DEMO_COMPANY);
  const create = useCreateOnboarding();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ employeeId: '', joiningDate: '', employmentType: 'FULL_TIME', workLocation: '', reportingManagerId: '' });
  const list = records || [];

  return (
    <>
      <StatsCards companyId={DEMO_COMPANY} />
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Hire</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Employee</th>
            <th style={thStyle}>Joining</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Location</th>
            <th style={thStyle}>Stage</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(r.employeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}>{r.joiningDate || '—'}</td>
                <td style={tdStyle}><Badge variant="neutral">{r.employmentType || '—'}</Badge></td>
                <td style={tdStyle}>{r.workLocation || '—'}</td>
                <td style={tdStyle}><Badge variant={r.stage === 'COMPLETED' ? 'success' : 'info'}>{r.stage}</Badge></td>
                <td style={tdStyle}><Badge variant={r.status === 'COMPLETED' ? 'success' : r.status === 'CANCELLED' ? 'error' : 'warning'}>{r.status}</Badge></td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    <Button size="sm" variant="outline" onClick={() => setSelectedRecord(selectedRecord === r.id ? null : r.id)}>
                      {selectedRecord === r.id ? 'Close' : 'View'}
                    </Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {selectedRecord && <RecordDetail recordId={selectedRecord} />}

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Hire Onboarding</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Employee ID" value={form.employeeId} onChange={(e: any) => setForm({ ...form, employeeId: e.target.value })} />
              <Input label="Joining Date" type="date" value={form.joiningDate} onChange={(e: any) => setForm({ ...form, joiningDate: e.target.value })} />
              <Select label="Employment Type" value={form.employmentType} onChange={(e: any) => setForm({ ...form, employmentType: e.target.value })} options={[
                { value: 'FULL_TIME', label: 'Full Time' }, { value: 'PART_TIME', label: 'Part Time' },
                { value: 'CONTRACT', label: 'Contract' }, { value: 'INTERNSHIP', label: 'Internship' },
              ]} />
              <Input label="Work Location" value={form.workLocation} onChange={(e: any) => setForm({ ...form, workLocation: e.target.value })} />
              <Input label="Reporting Manager ID" value={form.reportingManagerId} onChange={(e: any) => setForm({ ...form, reportingManagerId: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => {
              create.mutate({ ...form, companyId: DEMO_COMPANY });
              setShow(false);
            }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function RecordDetail({ recordId }: { recordId: string }) {
  const { data: record } = useOnboardingRecord(recordId);
  const { data: checklist } = useChecklistProgress(recordId);
  const { data: tasks } = useOnboardingTasks(recordId);
  const { data: documents } = useOnboardingDocuments(recordId);
  const updateStage = useUpdateOnboardingStage();
  const complete = useCompleteOnboarding();
  const [subTab, setSubTab] = useState<'checklist' | 'tasks' | 'documents'>('checklist');

  const r = record as any;
  const cl = checklist as any;

  return (
    <Card padding="md" style={{ marginTop: '16px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <div>
          <h3 style={{ fontSize: '16px', fontWeight: 600, margin: 0, color: 'var(--color-text-primary)' }}>Record Detail</h3>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
            Employee <code>{(r?.employeeId || '').toString().slice(0, 8)}</code> — Stage: <Badge variant="info">{r?.stage}</Badge>
          </div>
        </div>
        <div style={{ display: 'flex', gap: '6px' }}>
          {STAGES.filter(s => s !== 'COMPLETED').map(s => (
            <Button key={s} size="sm" variant={r?.stage === s ? 'primary' : 'outline'}
              onClick={() => updateStage.mutate({ id: recordId, stage: s })}>{s}</Button>
          ))}
          <Button size="sm" variant="primary" onClick={() => complete.mutate(recordId)}>Complete</Button>
        </div>
      </div>

      {cl && (
        <div style={{ marginBottom: '16px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '6px' }}>
            <span>Checklist Progress</span>
            <span>{cl.completed}/{cl.total} ({cl.percentComplete}%)</span>
          </div>
          <div style={{ height: '6px', background: 'var(--color-light)', borderRadius: '100px', overflow: 'hidden' }}>
            <div style={{ height: '100%', width: `${cl.percentComplete}%`, background: 'var(--color-success)', borderRadius: '100px' }} />
          </div>
          {cl.overdue > 0 && <div style={{ fontSize: '11px', color: 'var(--color-error)', marginTop: '4px' }}>{cl.overdue} overdue task(s)</div>}
        </div>
      )}

      <div style={{ display: 'flex', gap: '8px', marginBottom: '12px' }}>
        <Button size="sm" variant={subTab === 'checklist' ? 'primary' : 'outline'} onClick={() => setSubTab('checklist')}>Checklist</Button>
        <Button size="sm" variant={subTab === 'tasks' ? 'primary' : 'outline'} onClick={() => setSubTab('tasks')}>Tasks</Button>
        <Button size="sm" variant={subTab === 'documents' ? 'primary' : 'outline'} onClick={() => setSubTab('documents')}>Documents</Button>
      </div>

      {subTab === 'checklist' && (
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Task</th><th style={thStyle}>Assigned</th><th style={thStyle}>Due</th><th style={thStyle}>Status</th></tr></thead>
          <tbody>
            {(tasks || []).map((t: any, i: number) => (
              <tr key={t.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}>{t.taskName}</td>
                <td style={tdStyle}>{t.assignedTo || '—'}</td>
                <td style={tdStyle}>{t.dueDate || '—'}</td>
                <td style={tdStyle}><Badge variant={t.status === 'COMPLETED' ? 'success' : 'warning'}>{t.status}</Badge></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      {subTab === 'tasks' && <TasksSubTab recordId={recordId} tasks={tasks || []} />}

      {subTab === 'documents' && <DocumentsSubTab recordId={recordId} documents={documents || []} />}
    </Card>
  );
}

function TasksSubTab({ recordId, tasks }: { recordId: string; tasks: any[] }) {
  const completeTask = useCompleteOnboardingTask();
  const deleteTask = useDeleteOnboardingTask();
  const createTask = useCreateOnboardingTask();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ taskName: '', assignedTo: '', department: '', dueDate: '', priority: 'MEDIUM' });

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '8px' }}>
        <Button size="sm" onClick={() => setShow(true)}>+ Task</Button>
      </div>
      <table style={tableStyle}>
        <thead><tr><th style={thStyle}>Task</th><th style={thStyle}>Dept</th><th style={thStyle}>Assigned</th><th style={thStyle}>Due</th><th style={thStyle}>Priority</th><th style={thStyle}>Status</th><th style={thStyle}></th></tr></thead>
        <tbody>
          {tasks.map((t: any, i: number) => (
            <tr key={t.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
              <td style={tdStyle}>{t.taskName}</td>
              <td style={tdStyle}>{t.department || '—'}</td>
              <td style={tdStyle}>{t.assignedTo || '—'}</td>
              <td style={tdStyle}>{t.dueDate || '—'}</td>
              <td style={tdStyle}><Badge variant={t.priority === 'HIGH' ? 'error' : t.priority === 'LOW' ? 'neutral' : 'warning'}>{t.priority}</Badge></td>
              <td style={tdStyle}><Badge variant={t.status === 'COMPLETED' ? 'success' : 'warning'}>{t.status}</Badge></td>
              <td style={tdStyle}>
                {t.status !== 'COMPLETED' && <Button size="sm" variant="outline" onClick={() => completeTask.mutate(t.id)}>Done</Button>}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Add Task</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Task Name" value={form.taskName} onChange={(e: any) => setForm({ ...form, taskName: e.target.value })} />
              <Input label="Assigned To" value={form.assignedTo} onChange={(e: any) => setForm({ ...form, assignedTo: e.target.value })} />
              <Input label="Department" value={form.department} onChange={(e: any) => setForm({ ...form, department: e.target.value })} />
              <Input label="Due Date" type="date" value={form.dueDate} onChange={(e: any) => setForm({ ...form, dueDate: e.target.value })} />
              <Select label="Priority" value={form.priority} onChange={(e: any) => setForm({ ...form, priority: e.target.value })} options={[
                { value: 'LOW', label: 'Low' }, { value: 'MEDIUM', label: 'Medium' }, { value: 'HIGH', label: 'High' },
              ]} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { createTask.mutate({ recordId, data: { ...form, status: 'PENDING' } }); setShow(false); }}>Add</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function DocumentsSubTab({ recordId, documents }: { recordId: string; documents: any[] }) {
  const verify = useVerifyOnboardingDocument();
  const [remarks, setRemarks] = useState<Record<string, string>>({});

  return (
    <table style={tableStyle}>
      <thead><tr><th style={thStyle}>Type</th><th style={thStyle}>Name</th><th style={thStyle}>Status</th><th style={thStyle}>Verified By</th><th style={thStyle}>Actions</th></tr></thead>
      <tbody>
        {documents.map((d: any, i: number) => (
          <tr key={d.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
            <td style={tdStyle}>{d.documentType}</td>
            <td style={tdStyle}>{d.documentName || '—'}</td>
            <td style={tdStyle}><Badge variant={d.verificationStatus === 'VERIFIED' ? 'success' : d.verificationStatus === 'REJECTED' ? 'error' : 'warning'}>{d.verificationStatus}</Badge></td>
            <td style={tdStyle}>{d.verifiedBy || '—'}</td>
            <td style={tdStyle}>
              {d.verificationStatus === 'PENDING' && (
                <div style={{ display: 'flex', gap: '4px' }}>
                  <Button size="sm" variant="outline" onClick={() => verify.mutate({ docId: d.id, verifiedBy: 'HR_ADMIN', status: 'VERIFIED', remarks: remarks[d.id] || '' })}>Approve</Button>
                  <Button size="sm" variant="ghost" onClick={() => verify.mutate({ docId: d.id, verifiedBy: 'HR_ADMIN', status: 'REJECTED', remarks: remarks[d.id] || '' })}>Reject</Button>
                </div>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

function TemplatesTab() {
  const { data: templates } = useOnboardingTemplates(DEMO_COMPANY);
  const create = useCreateOnboardingTemplate();
  const deleteTmpl = useDeleteOnboardingTemplate();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', stage: 'PRE_JOINING', department: '', assignedRole: '', defaultDueDays: 7, sortOrder: 0 });
  const list = templates || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Template</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Stage</th>
            <th style={thStyle}>Department</th>
            <th style={thStyle}>Assigned Role</th>
            <th style={thStyle}>Due (days)</th>
            <th style={thStyle}>Order</th>
            <th style={thStyle}>Active</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((t: any, i: number) => (
              <tr key={t.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{t.name}</strong></td>
                <td style={tdStyle}><Badge variant="info">{t.stage}</Badge></td>
                <td style={tdStyle}>{t.department || '—'}</td>
                <td style={tdStyle}>{t.assignedRole || '—'}</td>
                <td style={tdStyle}>{t.defaultDueDays}</td>
                <td style={tdStyle}>{t.sortOrder}</td>
                <td style={tdStyle}><Badge variant={t.isActive ? 'success' : 'neutral'}>{t.isActive ? 'Yes' : 'No'}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="ghost" onClick={() => deleteTmpl.mutate(t.id)}>Delete</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Task Template</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Select label="Stage" value={form.stage} onChange={(e: any) => setForm({ ...form, stage: e.target.value })} options={STAGES.map(s => ({ value: s, label: s }))} />
              <Input label="Department" value={form.department} onChange={(e: any) => setForm({ ...form, department: e.target.value })} />
              <Input label="Assigned Role" value={form.assignedRole} onChange={(e: any) => setForm({ ...form, assignedRole: e.target.value })} />
              <Input label="Default Due (days)" type="number" value={form.defaultDueDays} onChange={(e: any) => setForm({ ...form, defaultDueDays: +e.target.value })} />
              <Input label="Sort Order" type="number" value={form.sortOrder} onChange={(e: any) => setForm({ ...form, sortOrder: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate({ ...form, companyId: DEMO_COMPANY, isActive: true }); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}
