import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useTrainingStats, useTrainingPrograms, useCreateProgram, useDeleteProgram,
  useTrainingNominations, useCreateNomination, useApproveNomination, useCompleteNomination, useDropNomination,
  useNominationsSummary,
  useTrainingCourses, useCreateCourse, useDeleteCourse,
} from '../../hooks/useTraining';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

const statusVariant: Record<string, 'success' | 'warning' | 'info' | 'error' | 'neutral'> = {
  PLANNED: 'neutral', IN_PROGRESS: 'info', COMPLETED: 'success', CANCELLED: 'error',
  NOMINATED: 'warning', APPROVED: 'info', DROPPED: 'error',
};

export default function TrainingPage() {
  const [tab, setTab] = useState<'stats' | 'programs' | 'courses' | 'nominations'>('stats');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Training & Development</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Training programs, LMS courses, nominations, completion tracking, and certifications
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['stats', 'programs', 'courses', 'nominations'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'stats' && <StatsTab />}
      {tab === 'programs' && <ProgramsTab />}
      {tab === 'courses' && <CoursesTab />}
      {tab === 'nominations' && <NominationsTab />}
    </div>
  );
}

function StatsTab() {
  const { data } = useTrainingStats(DEMO_COMPANY);
  const { data: nomSummary } = useNominationsSummary(DEMO_COMPANY);
  const s = data || {};
  const cards = [
    { label: 'Total Programs', value: (s as any).totalPrograms ?? 0, color: 'var(--color-text-primary)' },
    { label: 'Active', value: (s as any).activePrograms ?? 0, color: 'var(--color-info)' },
    { label: 'Planned', value: (s as any).plannedPrograms ?? 0, color: 'var(--color-warning)' },
    { label: 'Completed', value: (s as any).completedPrograms ?? 0, color: 'var(--color-success)' },
    { label: 'Total Courses', value: (s as any).totalCourses ?? 0, color: 'var(--color-text-primary)' },
    { label: 'Mandatory', value: (s as any).mandatoryCourses ?? 0, color: 'var(--color-error)' },
    { label: 'Nominations', value: (s as any).totalNominations ?? 0, color: 'var(--color-info)' },
    { label: 'Completed', value: (s as any).completedNominations ?? 0, color: 'var(--color-success)' },
    { label: 'Dropped', value: (s as any).droppedNominations ?? 0, color: 'var(--color-error)' },
    { label: 'Avg Score', value: (s as any).avgScore ?? '—', color: 'var(--color-primary)' },
    { label: 'Certificates', value: (s as any).certificatesIssued ?? 0, color: 'var(--color-warning)' },
  ];
  return (
    <>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(130px, 1fr))', gap: '12px', marginBottom: '20px' }}>
        {cards.map(c => (
          <Card key={c.label} padding="sm" style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', textTransform: 'uppercase', marginBottom: '4px' }}>{c.label}</div>
            <div style={{ fontSize: '24px', fontWeight: 700, color: c.color }}>{c.value}</div>
          </Card>
        ))}
      </div>
      {nomSummary && (nomSummary as any[]).length > 0 && (
        <Card padding="none">
          <div style={{ padding: '12px 14px', fontWeight: 600, fontSize: '14px' }}>Program Nominations</div>
          <table style={tableStyle}>
            <thead><tr><th style={thStyle}>Program</th><th style={thStyle}>Status</th><th style={thStyle}>Nominations</th><th style={thStyle}>Completed</th><th style={thStyle}>Dropped</th></tr></thead>
            <tbody>
              {(nomSummary as any[]).map((p: any, i: number) => (
                <tr key={p.programId} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}><strong>{p.title}</strong></td>
                  <td style={tdStyle}><Badge variant={statusVariant[p.status] || 'neutral'}>{p.status}</Badge></td>
                  <td style={tdStyle}>{p.totalNominations}</td>
                  <td style={tdStyle}>{p.completed}</td>
                  <td style={tdStyle}>{p.dropped}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
    </>
  );
}

function ProgramsTab() {
  const { data } = useTrainingPrograms();
  const create = useCreateProgram();
  const del = useDeleteProgram();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', mode: 'ONLINE', category: '', startDate: '', endDate: '', durationHours: 0, maxParticipants: 50, budget: 0 });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Program</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Title</th><th style={thStyle}>Mode</th><th style={thStyle}>Category</th><th style={thStyle}>Duration</th><th style={thStyle}>Max</th><th style={thStyle}>Budget</th><th style={thStyle}>Status</th><th style={thStyle}></th></tr></thead>
          <tbody>
            {list.map((p: any, i: number) => (
              <tr key={p.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{p.title}</strong></td>
                <td style={tdStyle}><Badge variant="neutral">{p.mode}</Badge></td>
                <td style={tdStyle}>{p.category || '—'}</td>
                <td style={tdStyle}>{p.durationHours || '—'}h</td>
                <td style={tdStyle}>{p.maxParticipants || '—'}</td>
                <td style={tdStyle}>{p.budget ? `₹${Number(p.budget).toLocaleString()}` : '—'}</td>
                <td style={tdStyle}><Badge variant={statusVariant[p.status] || 'neutral'}>{p.status}</Badge></td>
                <td style={tdStyle}><Button size="sm" variant="ghost" onClick={() => del.mutate(p.id)}>Delete</Button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Training Program</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Title" value={form.title} onChange={(e: any) => setForm({ ...form, title: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Select label="Mode" value={form.mode} onChange={(e: any) => setForm({ ...form, mode: e.target.value })} options={[
                { value: 'ONLINE', label: 'Online' }, { value: 'OFFLINE', label: 'Offline' }, { value: 'HYBRID', label: 'Hybrid' },
              ]} />
              <Input label="Category" value={form.category} onChange={(e: any) => setForm({ ...form, category: e.target.value })} />
              <Input label="Start Date" type="date" value={form.startDate} onChange={(e: any) => setForm({ ...form, startDate: e.target.value })} />
              <Input label="End Date" type="date" value={form.endDate} onChange={(e: any) => setForm({ ...form, endDate: e.target.value })} />
              <Input label="Duration (hours)" type="number" value={form.durationHours} onChange={(e: any) => setForm({ ...form, durationHours: +e.target.value })} />
              <Input label="Max Participants" type="number" value={form.maxParticipants} onChange={(e: any) => setForm({ ...form, maxParticipants: +e.target.value })} />
              <Input label="Budget (₹)" type="number" value={form.budget} onChange={(e: any) => setForm({ ...form, budget: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate({ ...form, companyId: DEMO_COMPANY, status: 'PLANNED' }); setShow(false); }}>Create</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function CoursesTab() {
  const { data } = useTrainingCourses();
  const create = useCreateCourse();
  const del = useDeleteCourse();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', category: '', durationHours: 0, isMandatory: false, contentUrl: '' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Course</Button>
      </div>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '12px' }}>
        {list.map((c: any) => (
          <Card key={c.id} padding="md">
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '8px' }}>
              <div>
                <div style={{ fontWeight: 600, fontSize: '14px', color: 'var(--color-text-primary)' }}>{c.title}</div>
                <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '2px' }}>{c.category || 'Uncategorized'}</div>
              </div>
              {c.isMandatory && <Badge variant="error">Mandatory</Badge>}
            </div>
            <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '8px' }}>{c.description || 'No description'}</div>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <span style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>{c.durationHours || '—'} hours</span>
              <Button size="sm" variant="ghost" onClick={() => del.mutate(c.id)}>Delete</Button>
            </div>
          </Card>
        ))}
      </div>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Course</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Title" value={form.title} onChange={(e: any) => setForm({ ...form, title: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Input label="Category" value={form.category} onChange={(e: any) => setForm({ ...form, category: e.target.value })} />
              <Input label="Duration (hours)" type="number" value={form.durationHours} onChange={(e: any) => setForm({ ...form, durationHours: +e.target.value })} />
              <Input label="Content URL" value={form.contentUrl} onChange={(e: any) => setForm({ ...form, contentUrl: e.target.value })} />
              <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '13px' }}>
                <input type="checkbox" checked={form.isMandatory} onChange={(e: any) => setForm({ ...form, isMandatory: e.target.checked })} />
                Mandatory Course
              </label>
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

function NominationsTab() {
  const { data } = useTrainingNominations();
  const create = useCreateNomination();
  const approve = useApproveNomination();
  const complete = useCompleteNomination();
  const drop = useDropNomination();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ programId: '', employeeId: '' });
  const [completeForm, setCompleteForm] = useState<{ id: string; score: number; certUrl: string } | null>(null);
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ Nominate</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr><th style={thStyle}>Program</th><th style={thStyle}>Employee</th><th style={thStyle}>Score</th><th style={thStyle}>Certificate</th><th style={thStyle}>Status</th><th style={thStyle}>Actions</th></tr></thead>
          <tbody>
            {list.map((n: any, i: number) => (
              <tr key={n.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(n.programId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{(n.employeeId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}>{n.score ?? '—'}</td>
                <td style={tdStyle}>{n.certificateUrl ? '✓' : '—'}</td>
                <td style={tdStyle}><Badge variant={statusVariant[n.status] || 'neutral'}>{n.status}</Badge></td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    {n.status === 'NOMINATED' && <Button size="sm" variant="outline" onClick={() => approve.mutate(n.id)}>Approve</Button>}
                    {n.status === 'APPROVED' && <Button size="sm" variant="outline" onClick={() => setCompleteForm({ id: n.id, score: 0, certUrl: '' })}>Complete</Button>}
                    {n.status !== 'COMPLETED' && n.status !== 'DROPPED' && <Button size="sm" variant="ghost" onClick={() => drop.mutate(n.id)}>Drop</Button>}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Nomination</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Program ID" value={form.programId} onChange={(e: any) => setForm({ ...form, programId: e.target.value })} />
              <Input label="Employee ID" value={form.employeeId} onChange={(e: any) => setForm({ ...form, employeeId: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate(form); setShow(false); }}>Nominate</Button>
          </ModalFooter>
        </Modal>
      )}

      {completeForm && (
        <Modal isOpen={!!completeForm} onClose={() => setCompleteForm(null)}>
          <ModalHeader>Complete Nomination</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Score" type="number" value={completeForm.score} onChange={(e: any) => setCompleteForm({ ...completeForm, score: +e.target.value })} />
              <Input label="Certificate URL" value={completeForm.certUrl} onChange={(e: any) => setCompleteForm({ ...completeForm, certUrl: e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setCompleteForm(null)}>Cancel</Button>
            <Button onClick={() => { complete.mutate(completeForm); setCompleteForm(null); }}>Submit</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}
