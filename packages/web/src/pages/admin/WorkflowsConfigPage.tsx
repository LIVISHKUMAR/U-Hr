import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useWorkflows, useCreateWorkflow, useUpdateWorkflow, useDeleteWorkflow,
  useWorkflowSteps, useReplaceWorkflowSteps, useSeedWorkflows,
} from '../../hooks/useWorkflows';

const fallbackWorkflows = [
  { id: '1', workflowKey: 'LEAVE_APPROVAL',            name: 'Leave Approval',           description: 'Standard leave approval chain',                  entityType: 'LEAVE',        workflowType: 'SEQUENTIAL', approverChain: 'MANAGER->HR', escalationRule: 'AUTO_ESCALATE_AFTER_48H', slaHours: 48, isActive: true },
  { id: '2', workflowKey: 'ATTENDANCE_REGULARIZATION', name: 'Attendance Regularization', description: 'Approve missed punch or late regularization', entityType: 'ATTENDANCE',   workflowType: 'SEQUENTIAL', approverChain: 'MANAGER->HR', escalationRule: 'AUTO_ESCALATE_AFTER_24H', slaHours: 24, isActive: true },
  { id: '3', workflowKey: 'EXPENSE_APPROVAL',          name: 'Expense Reimbursement',     description: 'Approve expense claims',                       entityType: 'EXPENSE',      workflowType: 'SEQUENTIAL', approverChain: 'MANAGER->FINANCE', escalationRule: 'AUTO_ESCALATE_AFTER_72H', slaHours: 72, isActive: true },
  { id: '4', workflowKey: 'SEPARATION_APPROVAL',       name: 'Employee Separation',       description: 'Resignation / termination approval',          entityType: 'SEPARATION',   workflowType: 'PARALLEL',   approverChain: 'MANAGER,HR',  escalationRule: 'AUTO_ESCALATE_AFTER_72H', slaHours: 72, isActive: true },
];

const fallbackSteps: Record<string, any[]> = {
  LEAVE_APPROVAL: [
    { stepNumber: 1, approverRole: 'MANAGER',     description: 'Direct manager review', isRequired: true, slaHours: 24 },
    { stepNumber: 2, approverRole: 'HR_MANAGER',  description: 'HR final approval',     isRequired: true, slaHours: 24 },
  ],
  ATTENDANCE_REGULARIZATION: [
    { stepNumber: 1, approverRole: 'MANAGER',     description: 'Manager approval',      isRequired: true, slaHours: 12 },
  ],
  EXPENSE_APPROVAL: [
    { stepNumber: 1, approverRole: 'MANAGER',     description: 'Manager approval',      isRequired: true, slaHours: 48 },
    { stepNumber: 2, approverRole: 'FINANCE',     description: 'Finance verification',  isRequired: true, slaHours: 24 },
  ],
  SEPARATION_APPROVAL: [
    { stepNumber: 1, approverRole: 'MANAGER',     description: 'Manager sign-off',      isRequired: true, slaHours: 48 },
    { stepNumber: 2, approverRole: 'HR_MANAGER',  description: 'HR clearance',          isRequired: true, slaHours: 24 },
  ],
};

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

export default function WorkflowsConfigPage() {
  const { data } = useWorkflows();
  const create = useCreateWorkflow();
  const update = useUpdateWorkflow();
  const del = useDeleteWorkflow();
  const seed = useSeedWorkflows();
  const list = (data && data.length > 0) ? data : fallbackWorkflows;

  const [showCreate, setShowCreate] = useState(false);
  const [editId, setEditId] = useState<string | null>(null);
  const [form, setForm] = useState({ workflowKey: '', name: '', description: '', entityType: '', workflowType: 'SEQUENTIAL', approverChain: '', escalationRule: 'AUTO_ESCALATE_AFTER_48H', slaHours: 48, isActive: true });
  const [editingStepsFor, setEditingStepsFor] = useState<string | null>(null);

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Workflow Engine</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
            Configure approval workflow definitions and step templates
          </p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline" onClick={() => seed.mutate()}>Seed Defaults</Button>
          <Button onClick={() => { setEditId(null); setForm({ workflowKey: '', name: '', description: '', entityType: '', workflowType: 'SEQUENTIAL', approverChain: '', escalationRule: 'AUTO_ESCALATE_AFTER_48H', slaHours: 48, isActive: true }); setShowCreate(true); }}>+ New Workflow</Button>
        </div>
      </div>

      <Card padding="none">
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>Key</th>
            <th style={thStyle}>Name</th>
            <th style={thStyle}>Entity</th>
            <th style={thStyle}>Type</th>
            <th style={thStyle}>Approver Chain</th>
            <th style={thStyle}>SLA (h)</th>
            <th style={thStyle}>Status</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {list.map((w: any, i: number) => (
              <tr key={w.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                <td style={tdStyle}><code>{w.workflowKey}</code></td>
                <td style={tdStyle}><strong>{w.name}</strong><div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>{w.description}</div></td>
                <td style={tdStyle}><Badge variant="neutral">{w.entityType}</Badge></td>
                <td style={tdStyle}>{w.workflowType}</td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{w.approverChain}</code></td>
                <td style={tdStyle}>{w.slaHours}</td>
                <td style={tdStyle}><Badge variant={w.isActive ? 'success' : 'neutral'}>{w.isActive ? 'Active' : 'Inactive'}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="outline" onClick={() => setEditingStepsFor(w.workflowKey)} style={{ marginRight: 4 }}>Steps</Button>
                  <Button size="sm" variant="outline" onClick={() => { setEditId(w.id); setForm(w); setShowCreate(true); }} style={{ marginRight: 4 }}>Edit</Button>
                  <Button size="sm" variant="outline" onClick={() => { if (confirm('Delete this workflow?')) del.mutate(w.id); }}>Delete</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {showCreate && (
        <Modal isOpen={showCreate} onClose={() => setShowCreate(false)}>
          <ModalHeader>{editId ? 'Edit Workflow' : 'New Workflow'}</ModalHeader>
          <ModalBody>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              <Input label="Workflow Key (unique)" value={form.workflowKey} onChange={(e: any) => setForm({ ...form, workflowKey: e.target.value })} disabled={!!editId} />
              <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
              <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
              <Input label="Entity Type (e.g. LEAVE)" value={form.entityType} onChange={(e: any) => setForm({ ...form, entityType: e.target.value })} />
              <Select
                label="Workflow Type"
                value={form.workflowType}
                onChange={(e: any) => setForm({ ...form, workflowType: e.target.value })}
                options={[
                  { value: 'SEQUENTIAL', label: 'Sequential' },
                  { value: 'PARALLEL',   label: 'Parallel' },
                  { value: 'ANY',        label: 'Any (first to respond)' },
                ]}
              />
              <Input label="Approver Chain (e.g. MANAGER->HR)" value={form.approverChain} onChange={(e: any) => setForm({ ...form, approverChain: e.target.value })} />
              <Input label="Escalation Rule" value={form.escalationRule} onChange={(e: any) => setForm({ ...form, escalationRule: e.target.value })} />
              <Input label="SLA (hours)" type="number" value={form.slaHours} onChange={(e: any) => setForm({ ...form, slaHours: +e.target.value })} />
            </div>
          </ModalBody>
          <ModalFooter>
            <Button variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
            <Button onClick={() => { (editId ? update.mutate({ id: editId, data: form }) : create.mutate(form)); setShowCreate(false); }}>{editId ? 'Update' : 'Create'}</Button>
          </ModalFooter>
        </Modal>
      )}

      {editingStepsFor && (
        <StepsEditor
          workflowKey={editingStepsFor}
          onClose={() => setEditingStepsFor(null)}
        />
      )}
    </div>
  );
}

function StepsEditor({ workflowKey, onClose }: { workflowKey: string; onClose: () => void }) {
  const { data } = useWorkflowSteps(workflowKey);
  const replace = useReplaceWorkflowSteps(workflowKey);
  const initial = (data && data.length > 0) ? data : (fallbackSteps[workflowKey] || []);
  const [steps, setSteps] = useState<any[]>(initial.map((s: any) => ({ ...s, id: s.id || null })));

  React.useEffect(() => {
    setSteps((data && data.length > 0 ? data : (fallbackSteps[workflowKey] || [])).map((s: any) => ({ ...s, id: s.id || null })));
  }, [data, workflowKey]);

  return (
    <Modal isOpen onClose={onClose} size="lg">
      <ModalHeader>Step Templates — {workflowKey}</ModalHeader>
      <ModalBody>
        <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '12px' }}>
          Define the sequence of approvers. Steps execute in order; each step is created as an
          <code> approval_steps </code> row at request time.
        </p>
        <table style={tableStyle}>
          <thead><tr>
            <th style={thStyle}>#</th>
            <th style={thStyle}>Approver Role</th>
            <th style={thStyle}>Description</th>
            <th style={thStyle}>SLA (h)</th>
            <th style={thStyle}>Required</th>
            <th style={thStyle}></th>
          </tr></thead>
          <tbody>
            {steps.map((s, i) => (
              <tr key={i} style={{ borderTop: '1px solid var(--color-border)' }}>
                <td style={tdStyle}>{i + 1}</td>
                <td style={tdStyle}>
                  <Input value={s.approverRole} onChange={(e: any) => { const n = [...steps]; n[i].approverRole = e.target.value; setSteps(n); }} />
                </td>
                <td style={tdStyle}>
                  <Input value={s.description || ''} onChange={(e: any) => { const n = [...steps]; n[i].description = e.target.value; setSteps(n); }} />
                </td>
                <td style={tdStyle}>
                  <Input type="number" value={s.slaHours || 24} onChange={(e: any) => { const n = [...steps]; n[i].slaHours = +e.target.value; setSteps(n); }} />
                </td>
                <td style={tdStyle}>
                  <input type="checkbox" checked={s.isRequired !== false} onChange={(e: any) => { const n = [...steps]; n[i].isRequired = e.target.checked; setSteps(n); }} />
                </td>
                <td style={tdStyle}>
                  <Button size="sm" variant="outline" onClick={() => setSteps(steps.filter((_, j) => j !== i))}>Remove</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        <div style={{ marginTop: '12px' }}>
          <Button size="sm" variant="outline" onClick={() => setSteps([...steps, { stepNumber: steps.length + 1, approverRole: '', description: '', slaHours: 24, isRequired: true }])}>+ Add Step</Button>
        </div>
      </ModalBody>
      <ModalFooter>
        <Button variant="outline" onClick={onClose}>Cancel</Button>
        <Button onClick={() => { replace.mutate(steps.map((s, i) => ({ ...s, stepNumber: i + 1, id: null }))); onClose(); }}>Save Steps</Button>
      </ModalFooter>
    </Modal>
  );
}
