import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useRequisitions, useCreateRequisition,
  useCandidates, useCandidatesByReq, useCreateCandidate,
  useInterviews, useCreateInterview, useUpdateInterview,
  usePostings, useCreatePosting, usePublishPosting,
  usePipelineByReq, usePipelineStats, useEnterStage, useRejectStage,
  useOffers, useCreateOffer, useSendOffer,
} from '../../hooks/useRecruitment';

const STAGES = ['APPLIED', 'SCREENING', 'SHORTLISTED', 'INTERVIEW', 'OFFER', 'HIRED'];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function RecruitmentPage() {
  const [tab, setTab] = useState<'requisitions' | 'candidates' | 'pipeline' | 'interviews' | 'offers' | 'postings'>('requisitions');
  const [selectedReq, setSelectedReq] = useState<string | null>(null);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Recruitment</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Job requisitions, applicant tracking, pipeline management, interviews, and offer letters
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['requisitions', 'candidates', 'pipeline', 'interviews', 'offers', 'postings'] as const).map((t) => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'requisitions' && <RequisitionsTab />}
      {tab === 'candidates'   && <CandidatesTab />}
      {tab === 'pipeline'     && <PipelineTab selectedReq={selectedReq} setSelectedReq={setSelectedReq} />}
      {tab === 'interviews'   && <InterviewsTab />}
      {tab === 'offers'       && <OffersTab />}
      {tab === 'postings'     && <PostingsTab />}
    </div>
  );
}

function RequisitionsTab() {
  const { data } = useRequisitions();
  const create = useCreateRequisition();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ positionTitle: '', departmentId: '', vacancies: 1, jobGrade: '', skillsRequired: '', expectedJoiningDate: '' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Requisition</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Title</th>
            <th style={thStyle}>Vacancies</th>
            <th style={thStyle}>Grade</th>
            <th style={thStyle}>Joining</th>
            <th style={thStyle}>Status</th>
          </tr></thead>
          <tbody>
            {list.map((r: any, i: number) => (
              <tr key={r.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{r.positionTitle}</strong></td>
                <td style={tdStyle}>{r.vacancies}</td>
                <td style={tdStyle}>{r.jobGrade || '—'}</td>
                <td style={tdStyle}>{r.expectedJoiningDate || '—'}</td>
                <td style={tdStyle}><Badge variant={r.status === 'APPROVED' ? 'success' : r.status === 'FILLED' ? 'success' : 'neutral'}>{r.status}</Badge></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Requisition</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Position Title" value={form.positionTitle} onChange={(e: any) => setForm({ ...form, positionTitle: e.target.value })} />
              <Input label="Vacancies" type="number" value={form.vacancies} onChange={(e: any) => setForm({ ...form, vacancies: +e.target.value })} />
              <Input label="Job Grade" value={form.jobGrade} onChange={(e: any) => setForm({ ...form, jobGrade: e.target.value })} />
              <Textarea label="Skills Required" rows={2} value={form.skillsRequired} onChange={(e: any) => setForm({ ...form, skillsRequired: e.target.value })} />
              <Input label="Expected Joining Date" type="date" value={form.expectedJoiningDate} onChange={(e: any) => setForm({ ...form, expectedJoiningDate: e.target.value })} />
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

function CandidatesTab() {
  const { data } = useCandidates();
  const create = useCreateCandidate();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', phone: '', source: 'DIRECT', requisitionId: '' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ Add Candidate</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Email</th>
            <th style={thStyle}>Source</th>
            <th style={thStyle}>Status</th>
          </tr></thead>
          <tbody>
            {list.map((c: any, i: number) => (
              <tr key={c.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{c.firstName} {c.lastName}</strong></td>
                <td style={tdStyle}>{c.email}</td>
                <td style={tdStyle}><Badge variant="neutral">{c.source}</Badge></td>
                <td style={tdStyle}><Badge variant={c.status === 'HIRED' ? 'success' : c.status === 'REJECTED' ? 'error' : 'warning'}>{c.status}</Badge></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Add Candidate</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="First Name" value={form.firstName} onChange={(e: any) => setForm({ ...form, firstName: e.target.value })} />
              <Input label="Last Name" value={form.lastName} onChange={(e: any) => setForm({ ...form, lastName: e.target.value })} />
              <Input label="Email" type="email" value={form.email} onChange={(e: any) => setForm({ ...form, email: e.target.value })} />
              <Input label="Phone" value={form.phone} onChange={(e: any) => setForm({ ...form, phone: e.target.value })} />
              <Select label="Source" value={form.source} onChange={(e: any) => setForm({ ...form, source: e.target.value })} options={[
                { value: 'DIRECT', label: 'Direct' },
                { value: 'LINKEDIN', label: 'LinkedIn' },
                { value: 'REFERRAL', label: 'Referral' },
                { value: 'AGENCY', label: 'Agency' },
                { value: 'CAREER_SITE', label: 'Career Site' },
              ]} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate(form); setShow(false); }}>Add</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function PipelineTab({ selectedReq, setSelectedReq }: { selectedReq: string | null; setSelectedReq: (id: string | null) => void }) {
  const { data: reqs } = useRequisitions();
  const { data: stats } = usePipelineStats(selectedReq || '');
  const { data: pipeline } = usePipelineByReq(selectedReq || '');
  const enter = useEnterStage();
  const reject = useRejectStage();
  const reqsList = reqs || [];

  return (
    <>
      <div style={{ marginBottom: '12px' }}>
        <Select
          label="Select Requisition"
          value={selectedReq || ''}
          onChange={(e: any) => setSelectedReq(e.target.value || null)}
          options={reqsList.map((r: any) => ({ value: r.id, label: r.positionTitle }))}
        />
      </div>

      {selectedReq && stats && (
        <div style={{ display: 'flex', gap: '12px', marginBottom: '20px', flexWrap: 'wrap' }}>
          {STAGES.map((s) => (
            <Card key={s} padding="sm" style={{ textAlign: 'center', minWidth: '100px' }}>
              <div style={{ fontSize: '11px', color: 'var(--color-text-secondary)', textTransform: 'uppercase' }}>{s}</div>
              <div style={{ fontSize: '24px', fontWeight: 700, color: 'var(--color-text-primary)' }}>{(stats as any)?.[s] ?? 0}</div>
            </Card>
          ))}
        </div>
      )}

      {selectedReq && pipeline && (
        <Card padding="none">
          <table style={tableStyle}>
            <thead><tr>
              <th style={thStyle}>Stage</th>
              <th style={thStyle}>Entered</th>
              <th style={thStyle}>Exited</th>
              <th style={thStyle}>Duration (h)</th>
              <th style={thStyle}>Decision</th>
              <th style={thStyle}>Feedback</th>
            </tr></thead>
            <tbody>
              {pipeline.map((p: any, i: number) => (
                <tr key={p.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}><Badge variant={p.exitedAt ? 'neutral' : 'warning'}>{p.stage}</Badge></td>
                  <td style={tdStyle}>{p.enteredAt ? new Date(p.enteredAt).toLocaleString() : '—'}</td>
                  <td style={tdStyle}>{p.exitedAt ? new Date(p.exitedAt).toLocaleString() : '—'}</td>
                  <td style={tdStyle}>{p.durationHours ?? '—'}</td>
                  <td style={tdStyle}>{p.decision || '—'}</td>
                  <td style={tdStyle}>{p.feedback || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}

      {!selectedReq && <Card padding="md" style={{ textAlign: 'center', color: 'var(--color-text-secondary)' }}>Select a requisition to view the pipeline.</Card>}
    </>
  );
}

function InterviewsTab() {
  const { data } = useInterviews();
  const create = useCreateInterview();
  const update = useUpdateInterview();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ candidateId: '', requisitionId: '', roundNumber: 1, roundName: 'HR_SCREENING', scheduledDate: '', durationMinutes: 60 });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ Schedule Interview</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Candidate</th>
            <th style={thStyle}>Round</th>
            <th style={thStyle}>Scheduled</th>
            <th style={thStyle}>Duration</th>
            <th style={thStyle}>Status</th>
          </tr></thead>
          <tbody>
            {list.map((i: any, i2: number) => (
              <tr key={i.id} style={{ borderTop: '1px solid var(--color-border)', background: i2 % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code>{(i.candidateId || '').toString().slice(0, 8)}</code></td>
                <td style={tdStyle}>{i.roundNumber} — <Badge variant="neutral">{i.roundName}</Badge></td>
                <td style={tdStyle}>{i.scheduledDate ? new Date(i.scheduledDate).toLocaleString() : '—'}</td>
                <td style={tdStyle}>{i.durationMinutes} min</td>
                <td style={tdStyle}><Badge variant={i.status === 'COMPLETED' ? 'success' : i.status === 'CANCELLED' ? 'error' : 'warning'}>{i.status}</Badge></td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Schedule Interview</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Candidate ID" value={form.candidateId} onChange={(e: any) => setForm({ ...form, candidateId: e.target.value })} />
              <Input label="Round Number" type="number" value={form.roundNumber} onChange={(e: any) => setForm({ ...form, roundNumber: +e.target.value })} />
              <Select label="Round" value={form.roundName} onChange={(e: any) => setForm({ ...form, roundName: e.target.value })} options={[
                { value: 'HR_SCREENING', label: 'HR Screening' },
                { value: 'TECHNICAL',    label: 'Technical' },
                { value: 'MANAGERIAL',   label: 'Managerial' },
                { value: 'HR_FINAL',     label: 'HR Final' },
              ]} />
              <Input label="Scheduled Date" type="datetime-local" value={form.scheduledDate} onChange={(e: any) => setForm({ ...form, scheduledDate: e.target.value })} />
              <Input label="Duration (min)" type="number" value={form.durationMinutes} onChange={(e: any) => setForm({ ...form, durationMinutes: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShow(false)}>Cancel</Button>
            <Button onClick={() => { create.mutate(form); setShow(false); }}>Schedule</Button>
          </ModalFooter>
        </Modal>
      )}
    </>
  );
}

function OffersTab() {
  const { data } = useOffers();
  const create = useCreateOffer();
  const send = useSendOffer();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ candidateId: '', requisitionId: '', offeredPosition: '', offeredSalary: 0, currency: 'INR', joiningDate: '', validUntil: '' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ Create Offer</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Position</th>
            <th style={thStyle}>Salary</th>
            <th style={thStyle}>Joining</th>
            <th style={thStyle}>Valid Until</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((o: any, i: number) => (
              <tr key={o.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{o.offeredPosition}</strong></td>
                <td style={tdStyle}>{o.currency} {o.offeredSalary?.toLocaleString()}</td>
                <td style={tdStyle}>{o.joiningDate || '—'}</td>
                <td style={tdStyle}>{o.validUntil || '—'}</td>
                <td style={tdStyle}><Badge variant={o.status === 'ACCEPTED' ? 'success' : o.status === 'SENT' ? 'warning' : 'neutral'}>{o.status}</Badge></td>
                <td style={tdStyle}>
                  {o.status === 'DRAFT' && <Button size="sm" variant="outline" onClick={() => send.mutate(o.id)}>Send</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>Create Offer</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Candidate ID" value={form.candidateId} onChange={(e: any) => setForm({ ...form, candidateId: e.target.value })} />
              <Input label="Position" value={form.offeredPosition} onChange={(e: any) => setForm({ ...form, offeredPosition: e.target.value })} />
              <Input label="Salary" type="number" value={form.offeredSalary} onChange={(e: any) => setForm({ ...form, offeredSalary: +e.target.value })} />
              <Input label="Joining Date" type="date" value={form.joiningDate} onChange={(e: any) => setForm({ ...form, joiningDate: e.target.value })} />
              <Input label="Valid Until" type="date" value={form.validUntil} onChange={(e: any) => setForm({ ...form, validUntil: e.target.value })} />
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

function PostingsTab() {
  const { data } = usePostings();
  const create = useCreatePosting();
  const publish = usePublishPosting();
  const [show, setShow] = useState(false);
  const [form, setForm] = useState({ requisitionId: '', title: '', description: '', location: '', employmentType: 'FULL_TIME' });
  const list = data || [];

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '12px' }}>
        <Button onClick={() => setShow(true)}>+ New Posting</Button>
      </div>
      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Title</th>
            <th style={thStyle}>Location</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((p: any, i: number) => (
              <tr key={p.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><strong>{p.title}</strong></td>
                <td style={tdStyle}>{p.location || '—'}</td>
                <td style={tdStyle}><Badge variant="neutral">{p.employmentType}</Badge></td>
                <td style={tdStyle}><Badge variant={p.status === 'PUBLISHED' ? 'success' : 'neutral'}>{p.status}</Badge></td>
                <td style={tdStyle}>
                  {p.status === 'DRAFT' && <Button size="sm" variant="outline" onClick={() => publish.mutate(p.id)}>Publish</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
      {show && (
        <Modal isOpen={show} onClose={() => setShow(false)}>
          <ModalHeader>New Job Posting</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Requisition ID" value={form.requisitionId} onChange={(e: any) => setForm({ ...form, requisitionId: e.target.value })} />
              <Input label="Title" value={form.title} onChange={(e: any) => setForm({ ...form, title: e.target.value })} />
              <Textarea label="Description" rows={3} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Input label="Location" value={form.location} onChange={(e: any) => setForm({ ...form, location: e.target.value })} />
              <Select label="Employment Type" value={form.employmentType} onChange={(e: any) => setForm({ ...form, employmentType: e.target.value })} options={[
                { value: 'FULL_TIME',   label: 'Full Time' },
                { value: 'PART_TIME',   label: 'Part Time' },
                { value: 'CONTRACT',    label: 'Contract' },
                { value: 'INTERNSHIP',  label: 'Internship' },
              ]} />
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
