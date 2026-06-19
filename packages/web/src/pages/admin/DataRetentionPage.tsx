import { useState, useEffect } from 'react';
import { retentionApi } from '../../services/api';

export default function DataRetentionPage() {
  const [policies, setPolicies] = useState<any[]>([]);
  const [logs, setLogs] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [tab, setTab] = useState<'policies' | 'logs'>('policies');
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ tableName: '', retentionDays: 365, archiveBeforePurge: true, columnToCheck: 'created_at' });

  useEffect(() => {
    Promise.all([retentionApi.listPolicies(), retentionApi.listLogs()])
      .then(([pRes, lRes]) => { setPolicies(pRes.data); setLogs(lRes.data); })
      .catch(() => {})
      .finally(() => setLoading(false));
  }, []);

  const handlePurge = async () => {
    if (!confirm('Run data retention purge now?')) return;
    await retentionApi.triggerPurge();
    const res = await retentionApi.listLogs();
    setLogs(res.data);
  };

  if (loading) return <div className="p-6">Loading...</div>;

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Data Retention</h1>
        <div className="flex gap-2">
          <button onClick={handlePurge} className="bg-yellow-600 text-white px-4 py-2 rounded hover:bg-yellow-700">Run Purge Now</button>
          <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">New Policy</button>
        </div>
      </div>

      <div className="flex gap-4 border-b">
        <button onClick={() => setTab('policies')} className={`pb-2 px-1 text-sm font-medium ${tab === 'policies' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>Policies ({policies.length})</button>
        <button onClick={() => setTab('logs')} className={`pb-2 px-1 text-sm font-medium ${tab === 'logs' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>Archive Logs ({logs.length})</button>
      </div>

      {tab === 'policies' && (
        <div className="space-y-3">
          {policies.map((p: any) => (
            <div key={p.id} className="p-4 border rounded flex justify-between items-center">
              <div>
                <p className="font-medium">{p.tableName}</p>
                <p className="text-sm text-gray-500">Retention: {p.retentionDays} days | Archive: {p.archiveBeforePurge ? 'Yes' : 'No'} | Column: {p.columnToCheck}</p>
                {p.lastPurgeAt && <p className="text-xs text-gray-400">Last purge: {new Date(p.lastPurgeAt).toLocaleString()}</p>}
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${p.enabled ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'}`}>
                {p.enabled ? 'Active' : 'Disabled'}
              </span>
            </div>
          ))}
        </div>
      )}

      {tab === 'logs' && (
        <div className="space-y-3">
          {logs.map((l: any) => (
            <div key={l.id} className="p-4 border rounded">
              <div className="flex justify-between">
                <p className="font-medium">Batch: {l.purgeBatchId?.slice(0, 8)}</p>
                <span className={`px-2 py-0.5 text-xs rounded-full ${l.status === 'COMPLETED' ? 'bg-green-100 text-green-800' : l.status === 'RUNNING' ? 'bg-yellow-100 text-yellow-800' : 'bg-red-100 text-red-800'}`}>{l.status}</span>
              </div>
              <p className="text-sm text-gray-500">Archived: {l.recordsArchived} | Purged: {l.recordsPurged}</p>
              <p className="text-xs text-gray-400">{new Date(l.startedAt).toLocaleString()}</p>
            </div>
          ))}
          {logs.length === 0 && <p className="text-gray-500">No purge logs yet.</p>}
        </div>
      )}

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-semibold">New Retention Policy</h3>
            <input placeholder="Table Name" value={form.tableName} onChange={e => setForm({...form, tableName: e.target.value})} className="w-full border rounded px-3 py-2" />
            <input type="number" placeholder="Retention Days" value={form.retentionDays} onChange={e => setForm({...form, retentionDays: +e.target.value})} className="w-full border rounded px-3 py-2" />
            <input placeholder="Column to Check" value={form.columnToCheck} onChange={e => setForm({...form, columnToCheck: e.target.value})} className="w-full border rounded px-3 py-2" />
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.archiveBeforePurge} onChange={e => setForm({...form, archiveBeforePurge: e.target.checked})} />
              <span className="text-sm">Archive before purge</span>
            </label>
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { retentionApi.createPolicy(form); setShowCreate(false); setForm({ tableName: '', retentionDays: 365, archiveBeforePurge: true, columnToCheck: 'created_at' }); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
