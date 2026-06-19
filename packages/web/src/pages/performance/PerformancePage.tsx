import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  usePerformanceStats, useCycles, useCreateCycle, useDeleteCycle,
  useGoals, useCreateGoal, useUpdateGoal, useDeleteGoal,
  useAppraisals, useCreateAppraisal, useUpdateAppraisal, useCalculateAppraisal,
  useFeedbackByEmployee, useSubmitFeedback,
  useCompetencies, useCreateCompetency, useDeleteCompetency,
  useAssessmentsByEmployee, useCreateAssessment,
} from '../../hooks/usePerformance';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

const statusVariant: Record<string, 'success' | 'warning' | 'info' | 'error' | 'neutral'> = {
  DRAFT: 'neutral', IN_PROGRESS: 'info', ACHIEVED: 'success', NOT_ACHIEVED: 'error',
  PLANNED: 'neutral', ACTIVE: 'info', CLOSED: 'success',
  PENDING_SELF: 'warning', PENDING_MANAGER: 'info', PENDING_HR: 'info', COMPLETED: 'success',
};

export default function PerformancePage() {
  const [tab, setTab] = useState<'stats' | 'cycles' | 'goals' | 'appraisals' | 'feedback' | 'competencies'>('stats');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Performance Management</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Goals & OKRs, appraisal cycles, 360° feedback, competency assessment, and performance analytics
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['stats', 'cycles', 'goals', 'appraisals', 'feedback', 'competencies'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'stats' && <StatsTab />}
      {tab === 'cycles' && <CyclesTab />}
      {tab === 'goals' && <GoalsTab />}
      {tab === 'appraisals' && <AppraisalsTab />}
      {tab === 'feedback' && <FeedbackTab />}
      {tab === 'competencies' && <CompetenciesTab />}
    </div>
  );
}

function StatsTab() {
  const { data } = usePerformanceStats();
  const s = data || {};
  const cards = [
    { label: 'Total Goals', value: (s as any).totalGoals ?? 0, color: 'var(--color-text-primary)' },
    { label: 'Goals Achieved', value: (s as any).goalsAchieved ?? 0, color: 'var(--color-success)' },
    { label: 'Goals In Progress', value: (s as any).goalsInProgress ?? 0, color: 'var(--color-info)' },
    { label: 'Goals Draft', value: (s as any).goalsDraft ?? 0, color: 'var(--color-neutral)' },
    { label: 'Total Appraisals', value: (s as any).totalAppraisals ?? 0, color: 'var(--color-text-primary)' },
    { label: 'Completed', value: (s as any).completedAppraisals ?? 0, color: 'var(--color-success)' },
    { label: 'Pending Self', value: (s as any).pendingSelf ?? 0, color: 'var(--color-warning)' },
    { label: 'Pending Manager', value: (s as any).pendingManager ?? 0, color: 'var(--color-info)' },
    { label: 'Pending HR', value: (s as any).pendingHr ?? 0, color: 'var(--color-info)' },
    { label: 'Avg Final Rating', value: (s as any).avgFinalRating ?? '—', color: 'var(--color-primary)' },
  ];
  return (
    <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '12px' }}>
      {cards.map(c => (
        <Card key={c.label} padding="sm" style={{ textAlign: 'center' }}>
          <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', textTransform: 'uppercase', marginBottom: '4px' }}>{c.label}</div>
          <div style={{ fontSize: '24px', fontWeight: 700, color: c.color }}>{c.value}</div>
        </Card>
      ))}
    </div>
  );
}

function CyclesTab() {
  const { data } = useCycles();
  const create = useCreateCycle();
  const del = useDeleteCycle();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ name: '', startDate: '', endDate: '', reviewType: 'ANNUAL', status: 'PLANNED' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Cycle</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Name</th><th style={thStyle}>Type</th><th style={thStyle}>Start</th><th style={thStyle}>End</th><th style={thStyle}>Status</th><th style={thStyle}></th></tr></thead>
          <tbody>
            {list.map((c: any, i: number) => (
              <tr key={c.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{c.name}</strong></td>
                <td style={tdStyle}><Badge variant="neutral">{c.reviewType}</Badge></td>
                <td style={tdStyle}>{c.startDate || '—'}</td>
                <td style={tdStyle}>{c.endDate || '—'}</td>
                <td style={tdStyle}><Badge variant={statusVariant[c.status] || 'neutral'}>{c.status}</Badge></td>
                <td style={tdStyle}><Button size="sm" variant="ghost" onClick={() => del.mutate(c.id)}>Delete</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Appraisal Cycle</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Input label="Start Date" type="date" value={form.startDate} onChange={(e: any) => setForm({ ...form, startDate: e.target.value })} />
              <Input label="End Date" type="date" value={form.endDate} onChange={(e: any) => setForm({ ...form, endDate: e.target.value })} />
              <Select label="Review Type" value={form.reviewType} onChange={(e: any) => setForm({ ...form, reviewType: e.target.value })} options={[
                { value: 'ANNUAL', label: 'Annual' }, { value: 'SEMI_ANNUAL', label: 'Semi-Annual' },
                { value: 'QUARTERLY', label: 'Quarterly' }, { value: 'PROJECT', label: 'Project' },
              ]} />
              <Select label="Status" value={form.status} onChange={(e: any) => setForm({ ...form, status: e.target.value })} options={[
                { value: 'PLANNED', label: 'Planned' }, { value: 'ACTIVE', label: 'Active' }, { value: 'CLOSED', label: 'Closed' },
              ]} />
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

function GoalsTab() {
  const { data } = useGoals();
  const create = useCreateGoal();
  const update = useUpdateGoal();
  const del = useDeleteGoal();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', category: 'KRA', weight: 1, targetValue: '', status: 'DRAFT' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Goal</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Title</th><th style={thStyle}>Category</th><th style={thStyle}>Weight</th><th style={thStyle}>Target</th><th style={thStyle}>Score</th><th style={thStyle}>Status</th><th style={thStyle}></th></tr></thead>
          <tbody>
            {list.map((g: any, i: number) => (
              <tr key={g.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{g.title}</strong></td>
                <td style={tdStyle}><Badge variant="neutral">{g.category}</Badge></td>
                <td style={tdStyle}>{g.weight || '—'}</td>
                <td style={tdStyle}>{g.targetValue || '—'}</td>
                <td style={tdStyle}>{g.score ?? '—'}</td>
                <td style={tdStyle}><Badge variant={statusVariant[g.status] || 'neutral'}>{g.status}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="ghost" onClick={() => del.mutate(g.id)}>Delete</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Goal</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Title" value={form.title} onChange={(e: any) => setForm({ ...form, title: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Select label="Category" value={form.category} onChange={(e: any) => setForm({ ...form, category: e.target.value })} options={[
                { value: 'KRA', label: 'KRA' }, { value: 'KPI', label: 'KPI' },
                { value: 'PROJECT', label: 'Project' }, { value: 'BEHAVIORAL', label: 'Behavioral' },
              ]} />
              <Input label="Weight" type="number" value={form.weight} onChange={(e: any) => setForm({ ...form, weight: +e.target.value })} />
              <Input label="Target Value" value={form.targetValue} onChange={(e: any) => setForm({ ...form, targetValue: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate({ ...form, status: 'DRAFT', employeeId: '00000000-0000-0000-0000-000000000001' }); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function AppraisalsTab() {
  const { data } = useAppraisals();
  const create = useCreateAppraisal();
  const calc = useCalculateAppraisal();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ employeeId: '', appraisalCycleId: '', selfRating: 0, managerRating: 0, hrRating: 0, selfComment: '', managerComment: '', hrComment: '', status: 'PENDING_SELF' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Appraisal</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Employee</th><th style={thStyle}>Self</th><th style={thStyle}>Manager</th><th style={thStyle}>HR</th><th style={thStyle}>Final</th><th style={thStyle}>Status</th><th style={thStyle}></th></tr></thead>
          <tbody>
            {list.map((a: any, i: number) => (
              <tr key={a.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(a.employeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}>{a.selfRating ?? '—'}</td>
                <td style={tdStyle}>{a.managerRating ?? '—'}</td>
                <td style={tdStyle}>{a.hrRating ?? '—'}</td>
                <td style={tdStyle}><strong>{a.finalRating ?? '—'}</strong></td>
                <td style={tdStyle}><Badge variant={statusVariant[a.status] || 'neutral'}>{a.status}</Badge></td>
                <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => calc.mutate(a.id)}>Calculate</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Appraisal</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Employee ID" value={form.employeeId} onChange={(e: any) => setForm({ ...form, employeeId: e.target.value })} />
              <Input label="Cycle ID" value={form.appraisalCycleId} onChange={(e: any) => setForm({ ...form, appraisalCycleId: e.target.value })} />
              <Input label="Self Rating (1-5)" type="number" value={form.selfRating} onChange={(e: any) => setForm({ ...form, selfRating: +e.target.value })} />
              <Textarea label="Self Comment" rows={2} value={form.selfComment} onChange={(e: any) => setForm({ ...form, selfComment: e.target.value })} />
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

function FeedbackTab() {
  const [empId, setEmpId] = useState('');
  const [cycleId, setCycleId] = useState('');
  const { data: feedback } = useFeedbackByEmployee(empId);
  const { data: summary } = useFeedbackSummary(empId, cycleId);
  const submit = useSubmitFeedback();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ employeeId: '', reviewerId: '', reviewerRole: '', relationship: 'PEER', strengths: '', improvements: '', comments: '', rating: 3 });

  return (
    <>
      <div style={{ display: 'flex', gap: '12px', marginBottom: '16px', alignItems: 'flex-end' }}>
        <Input label="Employee ID" value={empId} onChange={(e: any) => setEmpId(e.target.value)} />
        <Input label="Cycle ID" value={cycleId} onChange={(e: any) => setCycleId(e.target.value)} />
        <Button onClick={() => setShow(true)}>+ Give Feedback</Button>
      </div>

      {summary && (
        <Card padding="md" style={{ marginBottom: '16px' }}>
          <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Feedback Summary</h4>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(120px, 1fr))', gap: '12px', fontSize: '13px' }}>
            <div><strong>Total:</strong> {(summary as any).total}</div>
            <div><strong>Overall Avg:</strong> {(summary as any).overallAvg?.toFixed(1) || '—'}</div>
            {Object.entries((summary as any).byRelationship || {}).map(([k, v]) => (
              <div key={k}><strong>{k}:</strong> {(v as number)?.toFixed(1)}</div>
            ))}
          </div>
        </Card>
      )}

      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Reviewer</th><th style={thStyle}>Relationship</th><th style={thStyle}>Rating</th><th style={thStyle}>Strengths</th><th style={thStyle}>Improvements</th></tr></thead>
          <tbody>
            {(feedback || []).map((f: any, i: number) => (
              <tr key={f.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(f.reviewerId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}><Badge variant="neutral">{f.relationship}</Badge></td>
                <td style={tdStyle}>{f.rating ?? '—'}</td>
                <td style={tdStyle}>{f.strengths || '—'}</td>
                <td style={tdStyle}>{f.improvements || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Submit Feedback</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Employee ID" value={form.employeeId} onChange={(e: any) => setForm({ ...form, employeeId: e.target.value })} />
              <Input label="Reviewer ID" value={form.reviewerId} onChange={(e: any) => setForm({ ...form, reviewerId: e.target.value })} />
              <Select label="Relationship" value={form.relationship} onChange={(e: any) => setForm({ ...form, relationship: e.target.value })} options={[
                { value: 'PEER', label: 'Peer' }, { value: 'MANAGER', label: 'Manager' },
                { value: 'DIRECT_REPORT', label: 'Direct Report' }, { value: 'SUBJECT', label: 'Self' },
              ]} />
              <Input label="Rating (1-5)" type="number" value={form.rating} onChange={(e: any) => setForm({ ...form, rating: +e.target.value })} />
              <Textarea label="Strengths" rows={2} value={form.strengths} onChange={(e: any) => setForm({ ...form, strengths: e.target.value })} />
              <Textarea label="Areas for Improvement" rows={2} value={form.improvements} onChange={(e: any) => setForm({ ...form, improvements: e.target.value })} />
              <Textarea label="Comments" rows={2} value={form.comments} onChange={(e: any) => setForm({ ...form, comments: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { submit.mutate(form); setShow(false); }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function CompetenciesTab() {
  const { data } = useCompetencies(DEMO_COMPANY);
  const create = useCreateCompetency();
  const del = useDeleteCompetency();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', category: 'TECHNICAL' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Competency</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Name</th><th style={thStyle}>Category</th><th style={thStyle}>Description</th><th style={thStyle}></th></tr></thead>
          <tbody>
            {list.map((c: any, i: number) => (
              <tr key={c.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{c.name}</strong></td>
                <td style={tdStyle}><Badge variant="neutral">{c.category}</Badge></td>
                <td style={tdStyle}>{c.description || '—'}</td>
                <td style={tdStyle}><Button size="sm" variant="ghost" onClick={() => del.mutate(c.id)}>Delete</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Competency</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Select label="Category" value={form.category} onChange={(e: any) => setForm({ ...form, category: e.target.value })} options={[
                { value: 'TECHNICAL', label: 'Technical' }, { value: 'BEHAVIORAL', label: 'Behavioral' },
                { value: 'LEADERSHIP', label: 'Leadership' }, { value: 'DOMAIN', label: 'Domain' },
              ]} />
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
