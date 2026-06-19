import { useState } from 'react';
import { useTrainingNominations } from '../../hooks/useTrainingNominations';

export default function TrainingNominationsPage() {
  const { nominations, loading, create, managerApprove, lndApprove, enroll, complete, reject, cancel } = useTrainingNominations();
  const [tab, setTab] = useState<'all' | 'pending' | 'enrolled' | 'completed'>('all');

  if (loading) return <div className="p-6">Loading training nominations...</div>;

  const statusColor = (s: string) => {
    switch (s) {
      case 'NOMINATED': return 'bg-yellow-100 text-yellow-800';
      case 'MANAGER_APPROVED': return 'bg-blue-100 text-blue-800';
      case 'LND_APPROVED': return 'bg-blue-100 text-blue-800';
      case 'ENROLLED': return 'bg-green-100 text-green-800';
      case 'COMPLETED': return 'bg-green-100 text-green-800';
      case 'REJECTED': return 'bg-red-100 text-red-800';
      case 'CANCELLED': return 'bg-gray-100 text-gray-600';
      default: return 'bg-gray-100 text-gray-600';
    }
  };

  const filtered = nominations.filter(n => {
    if (tab === 'pending') return n.status === 'NOMINATED' || n.status === 'MANAGER_APPROVED';
    if (tab === 'enrolled') return n.status === 'ENROLLED' || n.status === 'LND_APPROVED';
    if (tab === 'completed') return n.status === 'COMPLETED';
    return true;
  });

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Training Nominations</h1>
      </div>

      <div className="flex gap-4 border-b">
        {(['all', 'pending', 'enrolled', 'completed'] as const).map(t => (
          <button key={t} onClick={() => setTab(t)} className={`pb-2 px-1 text-sm font-medium capitalize ${tab === t ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>
            {t} ({nominations.filter(n => t === 'all' ? true : t === 'pending' ? n.status === 'NOMINATED' || n.status === 'MANAGER_APPROVED' : t === 'enrolled' ? n.status === 'ENROLLED' || n.status === 'LND_APPROVED' : n.status === 'COMPLETED').length})
          </button>
        ))}
      </div>

      <div className="space-y-3">
        {filtered.map((n: any) => (
          <div key={n.id} className="p-4 border rounded-lg">
            <div className="flex justify-between items-start">
              <div>
                <p className="font-medium">Program: {n.programId?.slice(0, 8)}</p>
                <p className="text-sm text-gray-500">Employee: {n.employeeId?.slice(0, 8)}</p>
                <p className="text-xs text-gray-400">Nominated: {new Date(n.nominationDate).toLocaleDateString()}</p>
                {n.score && <p className="text-sm text-green-600 mt-1">Score: {n.score}</p>}
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${statusColor(n.status)}`}>{n.status.replace('_', ' ')}</span>
            </div>
            <div className="flex gap-2 mt-3 pt-3 border-t">
              {n.status === 'NOMINATED' && <button onClick={() => managerApprove(n.id, 'manager-id')} className="text-green-600 hover:text-green-800 text-sm">Manager Approve</button>}
              {n.status === 'MANAGER_APPROVED' && <button onClick={() => lndApprove(n.id, 'lnd-id')} className="text-green-600 hover:text-green-800 text-sm">L&D Approve</button>}
              {n.status === 'LND_APPROVED' && <button onClick={() => enroll(n.id)} className="text-blue-600 hover:text-blue-800 text-sm">Enroll</button>}
              {n.status === 'ENROLLED' && <button onClick={() => complete(n.id, 85.5)} className="text-green-600 hover:text-green-800 text-sm">Mark Complete</button>}
              {(n.status === 'NOMINATED' || n.status === 'MANAGER_APPROVED') && (
                <button onClick={() => reject(n.id, 'Rejected')} className="text-red-500 hover:text-red-700 text-sm">Reject</button>
              )}
              {n.status !== 'COMPLETED' && n.status !== 'CANCELLED' && (
                <button onClick={() => cancel(n.id)} className="text-gray-500 hover:text-gray-700 text-sm">Cancel</button>
              )}
            </div>
          </div>
        ))}
        {filtered.length === 0 && <p className="text-gray-500">No training nominations.</p>}
      </div>
    </div>
  );
}
