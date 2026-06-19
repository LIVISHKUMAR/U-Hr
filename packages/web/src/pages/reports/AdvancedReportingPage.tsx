import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Select, Textarea } from '@uhr/design-system';
import { useReportTemplates, useReportRuns, useScheduledReports, useReportExport } from '../../hooks/useAdvancedReporting';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';

const DATA_SOURCES = ['employee', 'leave', 'attendance', 'payroll', 'performance', 'training'];

export default function AdvancedReportingPage() {
  const [tab, setTab] = useState<'templates' | 'scheduled' | 'runs' | 'builder'>('templates');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Advanced Reporting</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Custom report templates, scheduled generation, CSV/PDF export, and report builder
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['templates', 'scheduled', 'runs', 'builder'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t.charAt(0).toUpperCase() + t.slice(1)}
          </Button>
        ))}
      </div>

      {tab === 'templates' && <TemplatesTab />}
      {tab === 'scheduled' && <ScheduledTab />}
      {tab === 'runs' && <RunsTab />}
      {tab === 'builder' && <BuilderTab />}
    </div>
  );
}

function TemplatesTab() {
  const { templates, loading, create, remove, run } = useReportTemplates(DEMO_COMPANY);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ name: '', description: '', dataSource: 'employee', filters: '', columns: '' });

  const handleCreate = async () => {
    await create({
      ...form,
      createdBy: '00000000-0000-0000-0000-000000000002',
      columns: form.columns ? form.columns.split(',').map(c => c.trim()) : null,
    });
    setShowCreate(false);
    setForm({ name: '', description: '', dataSource: 'employee', filters: '', columns: '' });
  };

  const handleRun = async (id: string) => {
    await run(id, 'CSV');
    alert('Report generated successfully');
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Report Templates</h3>
        <Button size="sm" variant="primary" onClick={() => setShowCreate(true)}>New Template</Button>
      </div>

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Source</th>
              <th style={thStyle}>Runs</th>
              <th style={thStyle}>Last Run</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : templates.length === 0 ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No templates yet</td></tr>
            ) : templates.map(t => (
              <tr key={t.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}><strong>{t.name}</strong><br/><span style={{ fontSize: '11px', color: 'var(--color-text-secondary)' }}>{t.description || 'No description'}</span></td>
                <td style={tdStyle}><Badge variant="info">{t.dataSource}</Badge></td>
                <td style={tdStyle}>{t.runCount}</td>
                <td style={tdStyle}>{t.lastRunAt ? new Date(t.lastRunAt).toLocaleDateString() : 'Never'}</td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    <Button size="sm" variant="primary" onClick={() => handleRun(t.id)}>Run</Button>
                    <Button size="sm" variant="outline">Edit</Button>
                    <Button size="sm" variant="error" onClick={() => remove(t.id)}>Delete</Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      <Modal open={showCreate} onClose={() => setShowCreate(false)}>
        <ModalHeader>Create Report Template</ModalHeader>
        <ModalBody>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Template Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g. Monthly Headcount" />
            <Input label="Description" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })} placeholder="Optional description" />
            <div>
              <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Data Source</label>
              <select value={form.dataSource} onChange={e => setForm({ ...form, dataSource: e.target.value })} style={{ width: '100%', padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
                {DATA_SOURCES.map(s => <option key={s} value={s}>{s.charAt(0).toUpperCase() + s.slice(1)}</option>)}
              </select>
            </div>
            <Input label="Filters (JSON)" value={form.filters} onChange={e => setForm({ ...form, filters: e.target.value })} placeholder='{"department":"Engineering"}' />
            <Input label="Columns (comma-separated)" value={form.columns} onChange={e => setForm({ ...form, columns: e.target.value })} placeholder="name,email,department" />
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleCreate} disabled={!form.name}>Create</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}

function ScheduledTab() {
  const { scheduled, loading, create, remove } = useScheduledReports(DEMO_COMPANY);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ name: '', templateId: '', scheduleCron: '0 8 * * 1', recipients: '', format: 'CSV' });

  const handleCreate = async () => {
    await create(form);
    setShowCreate(false);
    setForm({ name: '', templateId: '', scheduleCron: '0 8 * * 1', recipients: '', format: 'CSV' });
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Scheduled Reports</h3>
        <Button size="sm" variant="primary" onClick={() => setShowCreate(true)}>New Schedule</Button>
      </div>

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Cron</th>
              <th style={thStyle}>Format</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : scheduled.length === 0 ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No scheduled reports</td></tr>
            ) : scheduled.map(s => (
              <tr key={s.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}><strong>{s.name}</strong></td>
                <td style={tdStyle}><code style={{ fontSize: '11px' }}>{s.scheduleCron}</code></td>
                <td style={tdStyle}><Badge variant="info">{s.format}</Badge></td>
                <td style={tdStyle}><Badge variant={s.isActive ? 'success' : 'neutral'}>{s.isActive ? 'Active' : 'Paused'}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="error" onClick={() => remove(s.id)}>Delete</Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      <Modal open={showCreate} onClose={() => setShowCreate(false)}>
        <ModalHeader>Schedule Report</ModalHeader>
        <ModalBody>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Schedule Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g. Weekly Headcount" />
            <Input label="Template ID" value={form.templateId} onChange={e => setForm({ ...form, templateId: e.target.value })} placeholder="UUID of report template" />
            <Input label="Cron Expression" value={form.scheduleCron} onChange={e => setForm({ ...form, scheduleCron: e.target.value })} placeholder="0 8 * * 1 = Mon 8am" />
            <Input label="Recipients (comma-separated emails)" value={form.recipients} onChange={e => setForm({ ...form, recipients: e.target.value })} placeholder="hr@company.com,admin@company.com" />
            <div>
              <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Format</label>
              <select value={form.format} onChange={e => setForm({ ...form, format: e.target.value })} style={{ width: '100%', padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
                <option value="CSV">CSV</option>
                <option value="PDF">PDF</option>
              </select>
            </div>
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleCreate} disabled={!form.name || !form.templateId}>Create</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}

function RunsTab() {
  const { runs, loading } = useReportRuns(DEMO_COMPANY);

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Report Run History</h3>
      </div>

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Format</th>
              <th style={thStyle}>Rows</th>
              <th style={thStyle}>Size</th>
              <th style={thStyle}>Started</th>
              <th style={thStyle}>Completed</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={6} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : runs.length === 0 ? (
              <tr><td colSpan={6} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No runs yet</td></tr>
            ) : runs.map(r => (
              <tr key={r.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}>
                  <Badge variant={r.status === 'COMPLETED' ? 'success' : r.status === 'FAILED' ? 'error' : 'warning'}>{r.status}</Badge>
                </td>
                <td style={tdStyle}>{r.format}</td>
                <td style={tdStyle}>{r.rowCount}</td>
                <td style={tdStyle}>{r.fileSizeBytes ? `${(r.fileSizeBytes / 1024).toFixed(1)} KB` : '-'}</td>
                <td style={tdStyle}>{r.startedAt ? new Date(r.startedAt).toLocaleString() : '-'}</td>
                <td style={tdStyle}>{r.completedAt ? new Date(r.completedAt).toLocaleString() : '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
    </>
  );
}

function BuilderTab() {
  const { loading, exportCsv, exportPdf } = useReportExport();
  const [dataSource, setDataSource] = useState('employee');
  const [filters, setFilters] = useState('');
  const [columns, setColumns] = useState('');

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Report Builder</h3>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
        <Card style={{ padding: '24px' }}>
          <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 16px 0' }}>Configure Report</h4>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <div>
              <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Data Source</label>
              <select value={dataSource} onChange={e => setDataSource(e.target.value)} style={{ width: '100%', padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
                {DATA_SOURCES.map(s => <option key={s} value={s}>{s.charAt(0).toUpperCase() + s.slice(1)}</option>)}
              </select>
            </div>
            <Input label="Filters (JSON)" value={filters} onChange={e => setFilters(e.target.value)} placeholder='{"status":"ACTIVE"}' />
            <Input label="Columns (comma-separated)" value={columns} onChange={e => setColumns(e.target.value)} placeholder="Leave blank for all columns" />
            <div style={{ display: 'flex', gap: '8px', marginTop: '8px' }}>
              <Button size="sm" variant="primary" onClick={() => exportCsv(DEMO_COMPANY, dataSource, filters || undefined, columns || undefined)} disabled={loading}>
                {loading ? 'Exporting...' : 'Export CSV'}
              </Button>
              <Button size="sm" variant="outline" onClick={() => exportPdf(DEMO_COMPANY, dataSource, filters || undefined, columns || undefined)} disabled={loading}>
                {loading ? 'Exporting...' : 'Export PDF'}
              </Button>
            </div>
          </div>
        </Card>

        <Card style={{ padding: '24px' }}>
          <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 16px 0' }}>Preview</h4>
          <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginBottom: '12px' }}>
            Select a data source and click export to download. The report will be generated with the specified filters and columns.
          </p>
          <div style={{ padding: '16px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '8px' }}>
            <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)', margin: 0 }}>
              <strong>Source:</strong> {dataSource}<br/>
              <strong>Filters:</strong> {filters || 'None'}<br/>
              <strong>Columns:</strong> {columns || 'All'}<br/>
              <strong>Format:</strong> CSV or PDF
            </p>
          </div>
        </Card>
      </div>
    </>
  );
}
