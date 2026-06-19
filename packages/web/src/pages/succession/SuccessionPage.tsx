import { useState } from 'react';
import { useSuccessionPlans, useSuccessionCandidates } from '../../hooks/useSuccession';

export default function SuccessionPage() {
  const { plans, loading, createPlan, deletePlan } = useSuccessionPlans();
  const [selectedPlan, setSelectedPlan] = useState<string | null>(null);
  const { candidates, addCandidate, removeCandidate } = useSuccessionCandidates(selectedPlan);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ title: '', positionId: '', priority: 'MEDIUM', notes: '' });

  if (loading) return <div className="p-6">Loading succession plans...</div>;

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Succession Planning</h1>
        <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">
          New Plan
        </button>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-1 space-y-4">
          <h2 className="text-lg font-semibold">Plans</h2>
          {plans.map((plan: any) => (
            <div key={plan.id} className={`p-4 border rounded cursor-pointer ${selectedPlan === plan.id ? 'border-blue-500 bg-blue-50' : 'border-gray-200 hover:border-gray-400'}`}
              onClick={() => setSelectedPlan(plan.id)}>
              <div className="flex justify-between items-start">
                <div>
                  <p className="font-medium">{plan.title || 'Untitled Plan'}</p>
                  <p className="text-sm text-gray-500">Priority: {plan.priority}</p>
                  <span className={`inline-block mt-1 px-2 py-0.5 text-xs rounded-full ${plan.status === 'ACTIVE' ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'}`}>
                    {plan.status}
                  </span>
                </div>
                <button onClick={(e) => { e.stopPropagation(); deletePlan(plan.id); }} className="text-red-500 hover:text-red-700 text-sm">Delete</button>
              </div>
            </div>
          ))}
          {plans.length === 0 && <p className="text-gray-500">No succession plans yet.</p>}
        </div>

        <div className="lg:col-span-2">
          {selectedPlan ? (
            <div className="space-y-4">
              <h2 className="text-lg font-semibold">Candidates</h2>
              <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                {candidates.map((c: any) => (
                  <div key={c.id} className="p-4 border rounded">
                    <p className="font-medium">Employee: {c.employeeId}</p>
                    <p className="text-sm">Readiness: <span className={`font-medium ${c.readinessLevel === 'READY_NOW' ? 'text-green-600' : c.readinessLevel === 'DEVELOPING' ? 'text-yellow-600' : 'text-gray-600'}`}>{c.readinessLevel?.replace('_', ' ')}</span></p>
                    <div className="flex gap-1 mt-1">
                      <span className="text-xs text-gray-500">Potential: {c.potentialRating || '-'}/5</span>
                      <span className="text-xs text-gray-500 ml-2">Performance: {c.performanceRating || '-'}/5</span>
                    </div>
                    {c.estimatedTimeline && <p className="text-xs text-gray-500 mt-1">Timeline: {c.estimatedTimeline}</p>}
                    <button onClick={() => removeCandidate(c.id)} className="mt-2 text-red-500 hover:text-red-700 text-xs">Remove</button>
                  </div>
                ))}
              </div>
              {candidates.length === 0 && <p className="text-gray-500">No candidates added yet.</p>}
            </div>
          ) : (
            <div className="flex items-center justify-center h-64 text-gray-400">Select a plan to view candidates</div>
          )}
        </div>
      </div>

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-semibold">New Succession Plan</h3>
            <input placeholder="Plan Title" value={form.title} onChange={e => setForm({...form, title: e.target.value})} className="w-full border rounded px-3 py-2" />
            <select value={form.priority} onChange={e => setForm({...form, priority: e.target.value})} className="w-full border rounded px-3 py-2">
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="CRITICAL">Critical</option>
            </select>
            <textarea placeholder="Notes" value={form.notes} onChange={e => setForm({...form, notes: e.target.value})} className="w-full border rounded px-3 py-2" rows={3} />
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { createPlan(form); setShowCreate(false); setForm({ title: '', positionId: '', priority: 'MEDIUM', notes: '' }); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
