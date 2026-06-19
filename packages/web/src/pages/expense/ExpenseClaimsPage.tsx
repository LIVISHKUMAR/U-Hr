import { useState } from 'react';
import { useExpenseClaims } from '../../hooks/useExpenseClaims';

export default function ExpenseClaimsPage() {
  const { claims, loading, create, submit, managerApprove, financeApprove, reimburse, reject, remove } = useExpenseClaims();
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ claimType: 'TRAVEL', description: '', amount: '', expenseDate: '' });
  const [tab, setTab] = useState<'all' | 'pending' | 'approved' | 'rejected'>('all');

  if (loading) return <div className="p-6">Loading expense claims...</div>;

  const statusColor = (s: string) => {
    switch (s) {
      case 'DRAFT': return 'bg-gray-100 text-gray-600';
      case 'PENDING': return 'bg-yellow-100 text-yellow-800';
      case 'MANAGER_APPROVED': return 'bg-blue-100 text-blue-800';
      case 'FINANCE_APPROVED': return 'bg-green-100 text-green-800';
      case 'REIMBURSED': return 'bg-green-100 text-green-800';
      case 'REJECTED': return 'bg-red-100 text-red-800';
      default: return 'bg-gray-100 text-gray-600';
    }
  };

  const filtered = claims.filter(c => {
    if (tab === 'pending') return c.status === 'PENDING' || c.status === 'MANAGER_APPROVED';
    if (tab === 'approved') return c.status === 'FINANCE_APPROVED' || c.status === 'REIMBURSED';
    if (tab === 'rejected') return c.status === 'REJECTED';
    return true;
  });

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Expense Claims</h1>
        <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">New Claim</button>
      </div>

      <div className="flex gap-4 border-b">
        {(['all', 'pending', 'approved', 'rejected'] as const).map(t => (
          <button key={t} onClick={() => setTab(t)} className={`pb-2 px-1 text-sm font-medium capitalize ${tab === t ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>
            {t} ({claims.filter(c => t === 'all' ? true : t === 'pending' ? c.status === 'PENDING' || c.status === 'MANAGER_APPROVED' : t === 'approved' ? c.status === 'FINANCE_APPROVED' || c.status === 'REIMBURSED' : c.status === 'REJECTED').length})
          </button>
        ))}
      </div>

      <div className="space-y-3">
        {filtered.map((c: any) => (
          <div key={c.id} className="p-4 border rounded-lg">
            <div className="flex justify-between items-start">
              <div>
                <div className="flex items-center gap-2">
                  <span className="font-medium">{c.claimType}</span>
                  <span className="text-sm text-gray-500">•</span>
                  <span className="text-sm text-gray-500">{c.expenseDate}</span>
                </div>
                <p className="text-sm text-gray-600 mt-1">{c.description}</p>
                <p className="text-lg font-semibold mt-1">${Number(c.amount).toLocaleString()}</p>
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${statusColor(c.status)}`}>{c.status.replace('_', ' ')}</span>
            </div>
            <div className="flex gap-2 mt-3 pt-3 border-t">
              {c.status === 'DRAFT' && <button onClick={() => submit(c.id)} className="text-blue-600 hover:text-blue-800 text-sm">Submit</button>}
              {c.status === 'PENDING' && <button onClick={() => managerApprove(c.id, 'manager-id')} className="text-green-600 hover:text-green-800 text-sm">Manager Approve</button>}
              {c.status === 'MANAGER_APPROVED' && <button onClick={() => financeApprove(c.id, 'finance-id')} className="text-green-600 hover:text-green-800 text-sm">Finance Approve</button>}
              {c.status === 'FINANCE_APPROVED' && <button onClick={() => reimburse(c.id, 'REIMB-' + Date.now())} className="text-green-600 hover:text-green-800 text-sm">Mark Reimbursed</button>}
              {(c.status === 'DRAFT' || c.status === 'PENDING') && (
                <button onClick={() => reject(c.id, 'user-id', 'Rejected')} className="text-red-500 hover:text-red-700 text-sm">Reject</button>
              )}
              {c.status === 'DRAFT' && <button onClick={() => remove(c.id)} className="text-red-500 hover:text-red-700 text-sm">Delete</button>}
            </div>
          </div>
        ))}
        {filtered.length === 0 && <p className="text-gray-500">No expense claims.</p>}
      </div>

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-semibold">New Expense Claim</h3>
            <select value={form.claimType} onChange={e => setForm({...form, claimType: e.target.value})} className="w-full border rounded px-3 py-2">
              {['TRAVEL', 'MEALS', 'OFFICE_SUPPLIES', 'SOFTWARE', 'HARDWARE', 'TRAINING', 'OTHER'].map(t => <option key={t} value={t}>{t.replace('_', ' ')}</option>)}
            </select>
            <textarea placeholder="Description" value={form.description} onChange={e => setForm({...form, description: e.target.value})} className="w-full border rounded px-3 py-2" rows={3} />
            <input type="number" placeholder="Amount" value={form.amount} onChange={e => setForm({...form, amount: e.target.value})} className="w-full border rounded px-3 py-2" />
            <input type="date" value={form.expenseDate} onChange={e => setForm({...form, expenseDate: e.target.value})} className="w-full border rounded px-3 py-2" />
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { create({...form, amount: Number(form.amount)}); setShowCreate(false); setForm({ claimType: 'TRAVEL', description: '', amount: '', expenseDate: '' }); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
