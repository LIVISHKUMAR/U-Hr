import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import {
  useDocuments, useDocument, useCreateDocument, useUpdateDocument, useArchiveDocument, useDeleteDocument,
  useDocumentVersions, useAddDocumentVersion,
  useDocumentAccess, useGrantDocumentAccess, useRevokeDocumentAccess,
  useDocumentAudit, useExpiringDocuments,
} from '../../hooks/useDocuments';

const fallbackDocuments = [
  { id: '1', name: 'Employee Handbook 2026',    description: 'Company policies + benefits', category: 'POLICY',       currentVersion: 3, isConfidential: false, status: 'ACTIVE',   expiryDate: null,          sizeBytes: 245000,  contentType: 'application/pdf' },
  { id: '2', name: 'Offer Letter - J. Smith',   description: 'Signed offer',               category: 'OFFER_LETTER', currentVersion: 1, isConfidential: true,  status: 'ACTIVE',   expiryDate: null,          sizeBytes: 102400,  contentType: 'application/pdf' },
  { id: '3', name: 'NDA - Acme Corp',           description: 'Mutual NDA',                 category: 'CONTRACT',     currentVersion: 2, isConfidential: true,  status: 'ACTIVE',   expiryDate: '2027-12-31',  sizeBytes: 51200,   contentType: 'application/pdf' },
  { id: '4', name: 'PAN Card - A. Kumar',       description: null,                         category: 'ID_PROOF',     currentVersion: 1, isConfidential: true,  status: 'ACTIVE',   expiryDate: null,          sizeBytes: 81920,   contentType: 'image/jpeg' },
];

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };

const fmtBytes = (n: number) => {
  if (!n) return '—';
  if (n < 1024) return n + ' B';
  if (n < 1024 * 1024) return (n / 1024).toFixed(1) + ' KB';
  return (n / 1024 / 1024).toFixed(2) + ' MB';
};

export default function DocumentsPage() {
  const [tab, setTab] = useState<'all' | 'expiring'>('all');
  const [selectedId, setSelectedId] = useState<string | null>(null);
  const [showCreate, setShowCreate] = useState(false);

  const { data } = useDocuments();
  const { data: expiring } = useExpiringDocuments(30);
  const list = (data && data.length > 0) ? data : fallbackDocuments;
  const expList = expiring || [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Documents</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
            Centralised document repository with versioning, access control, and expiry tracking
          </p>
        </div>
        <Button onClick={() => setShowCreate(true)}>+ New Document</Button>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px' }}>
        {(['all', 'expiring'] as const).map((t) => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'all' ? `All (${list.length})` : `Expiring (${expList.length})`}
          </Button>
        ))}
      </div>

      {tab === 'all' && (
        <Card padding="none">
          <table style={tableStyle}>
            <thead><tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Category</th>
              <th style={thStyle}>Version</th>
              <th style={thStyle}>Size</th>
              <th style={thStyle}>Expires</th>
              <th style={thStyle}>Confidential</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}></th>
            </tr></thead>
            <tbody>
              {list.map((d: any, i: number) => (
                <tr key={d.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                  <td style={tdStyle}><strong>{d.name}</strong><div style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>{d.description}</div></td>
                  <td style={tdStyle}><Badge variant="neutral">{d.category}</Badge></td>
                  <td style={tdStyle}>v{d.currentVersion}</td>
                  <td style={tdStyle}>{fmtBytes(d.sizeBytes)}</td>
                  <td style={tdStyle}>{d.expiryDate || '—'}</td>
                  <td style={tdStyle}>{d.isConfidential ? 'Yes' : 'No'}</td>
                  <td style={tdStyle}><Badge variant={d.status === 'ACTIVE' ? 'success' : d.status === 'ARCHIVED' ? 'warning' : 'neutral'}>{d.status}</Badge></td>
                  <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => setSelectedId(d.id)}>Open</Button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}

      {tab === 'expiring' && (
        <Card padding="none">
          <table style={tableStyle}>
            <thead><tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Expiry Date</th>
              <th style={thStyle}>Days Left</th>
            </tr></thead>
            <tbody>
              {expList.length === 0 && (
                <tr><td colSpan={3} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No documents expiring in the next 30 days.</td></tr>
              )}
              {expList.map((d: any, i: number) => {
                const days = Math.ceil((new Date(d.expiryDate).getTime() - Date.now()) / 86400000);
                return (
                  <tr key={d.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
                    <td style={tdStyle}><strong>{d.name}</strong></td>
                    <td style={tdStyle}>{d.expiryDate}</td>
                    <td style={tdStyle}><Badge variant={days < 7 ? 'error' : days < 14 ? 'warning' : 'neutral'}>{days} d</Badge></td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </Card>
      )}

      {selectedId && <DocumentDetail id={selectedId} onClose={() => setSelectedId(null)} />}
      {showCreate && <CreateDocumentModal onClose={() => setShowCreate(false)} />}
    </div>
  );
}

function DocumentDetail({ id, onClose }: { id: string; onClose: () => void }) {
  const { data: doc } = useDocument(id);
  const archive = useArchiveDocument();
  const del = useDeleteDocument();
  const [tab, setTab] = useState<'versions' | 'access' | 'audit'>('versions');
  const [showVersion, setShowVersion] = useState(false);
  const [showAccess, setShowAccess] = useState(false);

  if (!doc) return null;

  return (
    <Modal isOpen onClose={onClose} size="lg">
      <ModalHeader>
        <div>
          <div style={{ fontSize: '16px', fontWeight: 600 }}>{doc.name}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '2px' }}>
            {doc.category} · v{doc.currentVersion} · {fmtBytes(doc.sizeBytes)} · {doc.status}
          </div>
        </div>
      </ModalHeader>
      <ModalBody>
        <div style={{ display: 'flex', gap: '8px', marginBottom: '12px' }}>
          {(['versions', 'access', 'audit'] as const).map((t) => (
            <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
              {t.charAt(0).toUpperCase() + t.slice(1)}
            </Button>
          ))}
          <div style={{ flex: 1 }} />
          <Button size="sm" variant="outline" onClick={() => archive.mutate(id)}>Archive</Button>
          <Button size="sm" variant="outline" onClick={() => { if (confirm('Delete this document?')) del.mutate(id); }}>Delete</Button>
        </div>

        {tab === 'versions' && <VersionsTab id={id} onAdd={() => setShowVersion(true)} />}
        {tab === 'access'   && <AccessTab   id={id} onGrant={() => setShowAccess(true)} />}
        {tab === 'audit'    && <AuditTab    id={id} />}
      </ModalBody>
      <ModalFooter>
        <Button variant="outline" onClick={onClose}>Close</Button>
      </ModalFooter>

      {showVersion && <AddVersionModal id={id} onClose={() => setShowVersion(false)} />}
      {showAccess  && <GrantAccessModal id={id} onClose={() => setShowAccess(false)} />}
    </Modal>
  );
}

function VersionsTab({ id, onAdd }: { id: string; onAdd: () => void }) {
  const { data } = useDocumentVersions(id);
  const list = data || [];
  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '8px' }}>
        <Button size="sm" onClick={onAdd}>+ New Version</Button>
      </div>
      <table style={tableStyle}>
        <thead><tr>
          <th style={thStyle}>Version</th>
          <th style={thStyle}>File</th>
          <th style={thStyle}>Size</th>
          <th style={thStyle}>Uploaded</th>
          <th style={thStyle}>Note</th>
        </tr></thead>
        <tbody>
          {list.length === 0 && <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No versions yet.</td></tr>}
          {list.map((v: any, i: number) => (
            <tr key={v.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
              <td style={tdStyle}><strong>v{v.versionNumber}</strong></td>
              <td style={tdStyle}>{v.fileName}</td>
              <td style={tdStyle}>{fmtBytes(v.sizeBytes)}</td>
              <td style={tdStyle}>{v.uploadedAt ? new Date(v.uploadedAt).toLocaleString() : '—'}</td>
              <td style={tdStyle}>{v.changeNote}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}

function AccessTab({ id, onGrant }: { id: string; onGrant: () => void }) {
  const { data } = useDocumentAccess(id);
  const revoke = useRevokeDocumentAccess();
  const list = data || [];
  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'flex-end', marginBottom: '8px' }}>
        <Button size="sm" onClick={onGrant}>+ Grant Access</Button>
      </div>
      <table style={tableStyle}>
        <thead><tr>
          <th style={thStyle}>Accessor</th>
          <th style={thStyle}>Role</th>
          <th style={thStyle}>Type</th>
          <th style={thStyle}>Granted</th>
          <th style={thStyle}>Expires</th>
          <th style={thStyle}></th>
        </tr></thead>
        <tbody>
          {list.length === 0 && <tr><td colSpan={6} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No explicit grants. Document is accessible by the owner and HR roles.</td></tr>}
          {list.map((a: any, i: number) => (
            <tr key={a.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
              <td style={tdStyle}><code>{(a.accessorEmployeeId || '').toString().slice(0, 8)}</code></td>
              <td style={tdStyle}>{a.accessorRole || '—'}</td>
              <td style={tdStyle}><Badge variant="neutral">{a.accessType}</Badge></td>
              <td style={tdStyle}>{a.grantedAt ? new Date(a.grantedAt).toLocaleString() : '—'}</td>
              <td style={tdStyle}>{a.expiresAt ? new Date(a.expiresAt).toLocaleString() : 'Never'}</td>
              <td style={tdStyle}><Button size="sm" variant="outline" onClick={() => revoke.mutate({ id, employeeId: a.accessorEmployeeId })}>Revoke</Button></td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}

function AuditTab({ id }: { id: string }) {
  const { data } = useDocumentAudit(id);
  const list = data || [];
  return (
    <table style={tableStyle}>
      <thead><tr>
        <th style={thStyle}>Action</th>
        <th style={thStyle}>Actor</th>
        <th style={thStyle}>When</th>
        <th style={thStyle}>Details</th>
      </tr></thead>
      <tbody>
        {list.length === 0 && <tr><td colSpan={4} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No audit entries yet.</td></tr>}
        {list.map((l: any, i: number) => (
          <tr key={l.id} style={{ borderTop: '1px solid var(--color-border)', background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)' }}>
            <td style={tdStyle}><Badge variant="neutral">{l.action}</Badge></td>
            <td style={tdStyle}><code>{(l.actorEmployeeId || '').toString().slice(0, 8)}</code></td>
            <td style={tdStyle}>{l.occurredAt ? new Date(l.occurredAt).toLocaleString() : '—'}</td>
            <td style={tdStyle}><code style={{ fontSize: '11px' }}>{JSON.stringify(l.details)}</code></td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

function CreateDocumentModal({ onClose }: { onClose: () => void }) {
  const create = useCreateDocument();
  const [form, setForm] = useState({
    name: '', description: '', category: 'POLICY',
    storageProvider: 'LOCAL', storagePath: '', contentType: 'application/pdf', sizeBytes: 0,
    isConfidential: false, expiryDate: '', tags: '',
  });
  return (
    <Modal isOpen onClose={onClose}>
      <ModalHeader>New Document</ModalHeader>
      <ModalBody>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <Input label="Name" value={form.name} onChange={(e: any) => setForm({ ...form, name: e.target.value })} />
          <Textarea label="Description" rows={2} value={form.description} onChange={(e: any) => setForm({ ...form, description: e.target.value })} />
          <Select
            label="Category"
            value={form.category}
            onChange={(e: any) => setForm({ ...form, category: e.target.value })}
            options={[
              { value: 'POLICY',       label: 'Policy' },
              { value: 'CONTRACT',     label: 'Contract' },
              { value: 'OFFER_LETTER', label: 'Offer Letter' },
              { value: 'ID_PROOF',     label: 'ID Proof' },
              { value: 'OTHER',        label: 'Other' },
            ]}
          />
          <Input label="Storage Path" placeholder="local://uploads/handbook.pdf" value={form.storagePath} onChange={(e: any) => setForm({ ...form, storagePath: e.target.value })} />
          <Input label="Content Type" value={form.contentType} onChange={(e: any) => setForm({ ...form, contentType: e.target.value })} />
          <Input label="Size (bytes)" type="number" value={form.sizeBytes} onChange={(e: any) => setForm({ ...form, sizeBytes: +e.target.value })} />
          <Input label="Expiry Date" type="date" value={form.expiryDate} onChange={(e: any) => setForm({ ...form, expiryDate: e.target.value })} />
          <Input label="Tags (comma-separated)" value={form.tags} onChange={(e: any) => setForm({ ...form, tags: e.target.value })} />
          <label style={{ display: 'flex', alignItems: 'center', gap: '8px', fontSize: '13px' }}>
            <input type="checkbox" checked={form.isConfidential} onChange={(e: any) => setForm({ ...form, isConfidential: e.target.checked })} />
            Confidential
          </label>
        </div>
      </ModalBody>
      <ModalFooter>
        <Button variant="outline" onClick={onClose}>Cancel</Button>
        <Button onClick={() => {
          const payload: any = { ...form, sizeBytes: form.sizeBytes || 0 };
          if (form.tags) payload.tags = form.tags.split(',').map(s => s.trim()).filter(Boolean);
          if (!form.expiryDate) delete payload.expiryDate;
          create.mutate(payload);
          onClose();
        }}>Create</Button>
      </ModalFooter>
    </Modal>
  );
}

function AddVersionModal({ id, onClose }: { id: string; onClose: () => void }) {
  const add = useAddDocumentVersion();
  const [form, setForm] = useState({ fileName: '', contentType: 'application/pdf', sizeBytes: 0, changeNote: '' });
  return (
    <Modal isOpen onClose={onClose}>
      <ModalHeader>New Version</ModalHeader>
      <ModalBody>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <Input label="File Name" value={form.fileName} onChange={(e: any) => setForm({ ...form, fileName: e.target.value })} />
          <Input label="Content Type" value={form.contentType} onChange={(e: any) => setForm({ ...form, contentType: e.target.value })} />
          <Input label="Size (bytes)" type="number" value={form.sizeBytes} onChange={(e: any) => setForm({ ...form, sizeBytes: +e.target.value })} />
          <Textarea label="Change Note" rows={2} value={form.changeNote} onChange={(e: any) => setForm({ ...form, changeNote: e.target.value })} />
        </div>
      </ModalBody>
      <ModalFooter>
        <Button variant="outline" onClick={onClose}>Cancel</Button>
        <Button onClick={() => { add.mutate({ id, data: { ...form, storagePath: 'local://' + id + '/v' + Date.now() } }); onClose(); }}>Upload</Button>
      </ModalFooter>
    </Modal>
  );
}

function GrantAccessModal({ id, onClose }: { id: string; onClose: () => void }) {
  const grant = useGrantDocumentAccess();
  const [form, setForm] = useState({ accessorEmployeeId: '', accessorRole: '', accessType: 'READ', expiresAt: '' });
  return (
    <Modal isOpen onClose={onClose}>
      <ModalHeader>Grant Access</ModalHeader>
      <ModalBody>
        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          <Input label="Employee ID (UUID)" value={form.accessorEmployeeId} onChange={(e: any) => setForm({ ...form, accessorEmployeeId: e.target.value })} />
          <Input label="…or Role (HR_MANAGER, etc.)" value={form.accessorRole} onChange={(e: any) => setForm({ ...form, accessorRole: e.target.value })} />
          <Select
            label="Access Type"
            value={form.accessType}
            onChange={(e: any) => setForm({ ...form, accessType: e.target.value })}
            options={[
              { value: 'READ',   label: 'Read' },
              { value: 'WRITE',  label: 'Write' },
              { value: 'DELETE', label: 'Delete' },
            ]}
          />
          <Input label="Expires At (optional)" type="datetime-local" value={form.expiresAt} onChange={(e: any) => setForm({ ...form, expiresAt: e.target.value })} />
        </div>
      </ModalBody>
      <ModalFooter>
        <Button variant="outline" onClick={onClose}>Cancel</Button>
        <Button onClick={() => {
          const payload: any = { ...form };
          if (!payload.accessorEmployeeId) delete payload.accessorEmployeeId;
          if (!payload.accessorRole) delete payload.accessorRole;
          if (!payload.expiresAt) delete payload.expiresAt;
          grant.mutate({ id, data: payload });
          onClose();
        }}>Grant</Button>
      </ModalFooter>
    </Modal>
  );
}
