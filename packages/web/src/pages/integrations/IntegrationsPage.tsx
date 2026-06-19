import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useWebhooks, useWebhookEvents, useApiKeys, useErpExport, usePayrollExport } from '../../hooks/useIntegrations';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

export default function IntegrationsPage() {
  const [tab, setTab] = useState<'webhooks' | 'api-keys' | 'erp' | 'payroll-export'>('webhooks');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Integrations</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Webhook subscriptions, API key management, ERP export, and payroll CSV export
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['webhooks', 'api-keys', 'erp', 'payroll-export'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'api-keys' ? 'API Keys' : t === 'payroll-export' ? 'Payroll Export' : t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'webhooks' && <WebhooksTab />}
      {tab === 'api-keys' && <ApiKeysTab />}
      {tab === 'erp' && <ErpTab />}
      {tab === 'payroll-export' && <PayrollExportTab />}
    </div>
  );
}

function WebhooksTab() {
  const { subscriptions, loading, create, remove } = useWebhooks(DEMO_COMPANY);
  const [showCreate, setShowCreate] = useState(false);
  const [selectedSub, setSelectedSub] = useState<string | null>(null);
  const [form, setForm] = useState({ url: '', eventTypes: 'EMPLOYEE_CREATED,LEAVE_applied' });

  const handleCreate = async () => {
    await create({ url: form.url, eventTypes: form.eventTypes, companyId: DEMO_COMPANY });
    setShowCreate(false);
    setForm({ url: '', eventTypes: 'EMPLOYEE_CREATED,LEAVE_applied' });
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Webhook Subscriptions</h3>
        <Button size="sm" variant="primary" onClick={() => setShowCreate(true)}>Add Webhook</Button>
      </div>

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>URL</th>
              <th style={thStyle}>Event Types</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={4} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : subscriptions.length === 0 ? (
              <tr><td colSpan={4} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No webhooks configured</td></tr>
            ) : subscriptions.map(sub => (
              <tr key={sub.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}><code style={{ fontSize: '12px', background: 'var(--color-bg-secondary, #f5f5f5)', padding: '2px 6px', borderRadius: '4px' }}>{sub.url}</code></td>
                <td style={tdStyle}><span style={{ fontSize: '12px' }}>{sub.eventTypes}</span></td>
                <td style={tdStyle}><Badge variant={sub.isActive ? 'success' : 'neutral'}>{sub.isActive ? 'Active' : 'Inactive'}</Badge></td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    <Button size="sm" variant="outline" onClick={() => setSelectedSub(sub.id)}>Events</Button>
                    <Button size="sm" variant="error" onClick={() => remove(sub.id)}>Delete</Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      {selectedSub && <WebhookEventsDrawer subscriptionId={selectedSub} onClose={() => setSelectedSub(null)} />}

      <Modal open={showCreate} onClose={() => setShowCreate(false)}>
        <ModalHeader>Create Webhook Subscription</ModalHeader>
        <ModalBody>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Webhook URL" value={form.url} onChange={e => setForm({ ...form, url: e.target.value })} placeholder="https://example.com/webhook" />
            <Input label="Event Types (comma-separated)" value={form.eventTypes} onChange={e => setForm({ ...form, eventTypes: e.target.value })} placeholder="EMPLOYEE_CREATED,LEAVE_applied" />
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleCreate} disabled={!form.url}>Create</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}

function WebhookEventsDrawer({ subscriptionId, onClose }: { subscriptionId: string; onClose: () => void }) {
  const { events, loading } = useWebhookEvents(subscriptionId);

  return (
    <div style={{ position: 'fixed', top: 0, right: 0, width: '420px', height: '100vh', background: 'var(--color-surface, #fff)', borderLeft: '2px solid var(--color-border)', zIndex: 200, padding: '24px', overflowY: 'auto', boxShadow: '-4px 0 20px rgba(0,0,0,0.1)' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Webhook Events</h3>
        <Button size="sm" variant="outline" onClick={onClose}>Close</Button>
      </div>
      {loading ? (
        <p style={{ color: 'var(--color-text-secondary)', fontSize: '13px' }}>Loading...</p>
      ) : events.length === 0 ? (
        <p style={{ color: 'var(--color-text-secondary)', fontSize: '13px' }}>No events dispatched yet</p>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
          {events.map(ev => (
            <Card key={ev.id} style={{ padding: '12px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '4px' }}>
                <Badge variant={ev.status === 'DELIVERED' ? 'success' : ev.status === 'FAILED' ? 'error' : 'warning'}>{ev.status}</Badge>
                <span style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>{ev.eventType}</span>
              </div>
              <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)', margin: '4px 0' }}>{ev.lastError || 'No error'}</p>
              <p style={{ fontSize: '11px', color: 'var(--color-text-secondary)', margin: 0 }}>Attempts: {ev.attempts} | {ev.lastAttemptAt ? new Date(ev.lastAttemptAt).toLocaleString() : 'Never'}</p>
            </Card>
          ))}
        </div>
      )}
    </div>
  );
}

function ApiKeysTab() {
  const { keys, loading, create, revoke } = useApiKeys(DEMO_COMPANY);
  const [showCreate, setShowCreate] = useState(false);
  const [newKeyRaw, setNewKeyRaw] = useState<string | null>(null);
  const [form, setForm] = useState({ name: '', scopes: '*' });

  const handleCreate = async () => {
    const result = await create({ name: form.name, scopes: form.scopes, companyId: DEMO_COMPANY });
    setNewKeyRaw(result.rawKey);
    setShowCreate(false);
    setForm({ name: '', scopes: '*' });
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>API Keys</h3>
        <Button size="sm" variant="primary" onClick={() => setShowCreate(true)}>Generate Key</Button>
      </div>

      {newKeyRaw && (
        <Card style={{ padding: '16px', marginBottom: '16px', borderLeft: '4px solid var(--color-success)' }}>
          <p style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 8px 0' }}>API Key Generated</p>
          <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)', margin: '0 0 8px 0' }}>Copy this key now. It will not be shown again.</p>
          <code style={{ display: 'block', padding: '8px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '4px', fontSize: '12px', wordBreak: 'break-all' }}>{newKeyRaw}</code>
          <Button size="sm" variant="outline" style={{ marginTop: '8px' }} onClick={() => { navigator.clipboard.writeText(newKeyRaw); }}>Copy</Button>
          <Button size="sm" variant="outline" style={{ marginTop: '8px', marginLeft: '4px' }} onClick={() => setNewKeyRaw(null)}>Dismiss</Button>
        </Card>
      )}

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Prefix</th>
              <th style={thStyle}>Scopes</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : keys.length === 0 ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No API keys</td></tr>
            ) : keys.map(k => (
              <tr key={k.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}>{k.name}</td>
                <td style={tdStyle}><code style={{ fontSize: '12px' }}>{k.keyPrefix}...</code></td>
                <td style={tdStyle}><code style={{ fontSize: '12px' }}>{k.scopes}</code></td>
                <td style={tdStyle}><Badge variant={k.isActive ? 'success' : 'error'}>{k.isActive ? 'Active' : 'Revoked'}</Badge></td>
                <td style={tdStyle}>
                  {k.isActive && <Button size="sm" variant="error" onClick={() => revoke(k.id)}>Revoke</Button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      <Modal open={showCreate} onClose={() => setShowCreate(false)}>
        <ModalHeader>Generate API Key</ModalHeader>
        <ModalBody>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Key Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g. Production API Key" />
            <Input label="Scopes" value={form.scopes} onChange={e => setForm({ ...form, scopes: e.target.value })} placeholder="* or comma-separated" />
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleCreate} disabled={!form.name}>Generate</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}

function ErpTab() {
  const { loading, result, exportData } = useErpExport();
  const [format, setFormat] = useState('json');

  const handleExport = async () => {
    await exportData(DEMO_COMPANY, format);
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>ERP Export</h3>
      </div>

      <Card style={{ padding: '24px' }}>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginBottom: '16px' }}>
          Export HR data in a format compatible with common ERP systems (SAP, Oracle, Tally).
          This is a stub — actual ERP integration requires custom configuration.
        </p>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'end', marginBottom: '16px' }}>
          <div style={{ flex: 1 }}>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Format</label>
            <select value={format} onChange={e => setFormat(e.target.value)} style={{ width: '100%', padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
              <option value="json">JSON</option>
              <option value="xml">XML</option>
              <option value="csv">CSV</option>
            </select>
          </div>
          <Button size="sm" variant="primary" onClick={handleExport} disabled={loading}>
            {loading ? 'Exporting...' : 'Export'}
          </Button>
        </div>

        {result && (
          <div style={{ marginTop: '16px' }}>
            <p style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Result:</p>
            <pre style={{ padding: '12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '6px', fontSize: '12px', overflow: 'auto', maxHeight: '300px' }}>
              {JSON.stringify(result, null, 2)}
            </pre>
          </div>
        )}
      </Card>
    </>
  );
}

function PayrollExportTab() {
  const { loading, exportCsv } = usePayrollExport();
  const [month, setMonth] = useState(6);
  const [year, setYear] = useState(2026);

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Payroll CSV Export</h3>
      </div>

      <Card style={{ padding: '24px' }}>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginBottom: '16px' }}>
          Download a CSV file of processed payroll runs for a given month/year.
        </p>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'end' }}>
          <div>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Month</label>
            <select value={month} onChange={e => setMonth(Number(e.target.value))} style={{ padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
              {Array.from({ length: 12 }, (_, i) => <option key={i + 1} value={i + 1}>{new Date(2026, i).toLocaleString('default', { month: 'long' })}</option>)}
            </select>
          </div>
          <div>
            <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Year</label>
            <select value={year} onChange={e => setYear(Number(e.target.value))} style={{ padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
              {[2024, 2025, 2026, 2027].map(y => <option key={y} value={y}>{y}</option>)}
            </select>
          </div>
          <Button size="sm" variant="primary" onClick={() => exportCsv(DEMO_COMPANY, month, year)} disabled={loading}>
            {loading ? 'Exporting...' : 'Download CSV'}
          </Button>
        </div>
      </Card>
    </>
  );
}
