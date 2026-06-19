import { useState } from 'react';
import { useAiRecommendations } from '../../hooks/useAiRecommendations';

export default function AiRecommendationsPage() {
  const { recommendations, rules, loading, evaluate, acknowledge, dismiss, createRule, deleteRule } = useAiRecommendations();
  const [tab, setTab] = useState<'recommendations' | 'rules'>('recommendations');
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ ruleName: '', ruleCategory: 'LEAVE', ruleDescription: '', triggerCondition: '{}', recommendationText: '', priority: 5 });

  if (loading) return <div className="p-6">Loading...</div>;

  const statusColor = (s: string) => {
    switch (s) {
      case 'GENERATED': return 'bg-blue-100 text-blue-800';
      case 'ACKNOWLEDGED': return 'bg-green-100 text-green-800';
      case 'DISMISSED': return 'bg-gray-100 text-gray-600';
      case 'ACTED_UPON': return 'bg-purple-100 text-purple-800';
      default: return 'bg-gray-100 text-gray-600';
    }
  };

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">AI Recommendations</h1>
        <div className="flex gap-2">
          <button onClick={evaluate} className="bg-green-600 text-white px-4 py-2 rounded hover:bg-green-700">Run Evaluation</button>
          <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">New Rule</button>
        </div>
      </div>

      <div className="flex gap-4 border-b">
        <button onClick={() => setTab('recommendations')} className={`pb-2 px-1 text-sm font-medium ${tab === 'recommendations' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>Recommendations ({recommendations.length})</button>
        <button onClick={() => setTab('rules')} className={`pb-2 px-1 text-sm font-medium ${tab === 'rules' ? 'border-b-2 border-blue-600 text-blue-600' : 'text-gray-500'}`}>Rules ({rules.length})</button>
      </div>

      {tab === 'recommendations' && (
        <div className="space-y-3">
          {recommendations.map((r: any) => (
            <div key={r.id} className="p-4 border rounded">
              <div className="flex justify-between items-start">
                <div className="flex-1">
                  <p className="font-medium">{r.recommendation}</p>
                  <div className="flex gap-3 mt-1 text-sm text-gray-500">
                    {r.employeeId && <span>Employee: {r.employeeId.slice(0, 8)}</span>}
                    {r.confidenceScore && <span>Confidence: {(r.confidenceScore * 100).toFixed(0)}%</span>}
                    <span>{new Date(r.createdAt).toLocaleDateString()}</span>
                  </div>
                </div>
                <span className={`px-2 py-0.5 text-xs rounded-full ${statusColor(r.status)}`}>{r.status}</span>
              </div>
              {r.status === 'GENERATED' && (
                <div className="flex gap-2 mt-3 pt-3 border-t">
                  <button onClick={() => acknowledge(r.id)} className="text-green-600 hover:text-green-800 text-sm">Acknowledge</button>
                  <button onClick={() => dismiss(r.id)} className="text-gray-500 hover:text-gray-700 text-sm">Dismiss</button>
                </div>
              )}
            </div>
          ))}
          {recommendations.length === 0 && <p className="text-gray-500">No recommendations yet. Run evaluation to generate.</p>}
        </div>
      )}

      {tab === 'rules' && (
        <div className="space-y-3">
          {rules.map((rule: any) => (
            <div key={rule.id} className="p-4 border rounded flex justify-between items-center">
              <div>
                <p className="font-medium">{rule.ruleName}</p>
                <p className="text-sm text-gray-500">{rule.ruleCategory} | Priority: {rule.priority}</p>
                {rule.ruleDescription && <p className="text-xs text-gray-400 mt-1">{rule.ruleDescription}</p>}
              </div>
              <div className="flex gap-2">
                <span className={`px-2 py-0.5 text-xs rounded-full ${rule.enabled ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'}`}>{rule.enabled ? 'Active' : 'Disabled'}</span>
                <button onClick={() => deleteRule(rule.id)} className="text-red-500 hover:text-red-700 text-sm">Delete</button>
              </div>
            </div>
          ))}
          {rules.length === 0 && <p className="text-gray-500">No rules configured.</p>}
        </div>
      )}

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-lg space-y-4">
            <h3 className="text-lg font-semibold">New AI Rule</h3>
            <input placeholder="Rule Name" value={form.ruleName} onChange={e => setForm({...form, ruleName: e.target.value})} className="w-full border rounded px-3 py-2" />
            <select value={form.ruleCategory} onChange={e => setForm({...form, ruleCategory: e.target.value})} className="w-full border rounded px-3 py-2">
              <option value="LEAVE">Leave</option>
              <option value="PERFORMANCE">Performance</option>
              <option value="RETENTION">Retention</option>
              <option value="TRAINING">Training</option>
              <option value="SUCCESSION">Succession</option>
            </select>
            <textarea placeholder="Description" value={form.ruleDescription} onChange={e => setForm({...form, ruleDescription: e.target.value})} className="w-full border rounded px-3 py-2" rows={2} />
            <textarea placeholder='Trigger Condition (JSON)' value={form.triggerCondition} onChange={e => setForm({...form, triggerCondition: e.target.value})} className="w-full border rounded px-3 py-2 font-mono text-sm" rows={3} />
            <textarea placeholder="Recommendation Template" value={form.recommendationText} onChange={e => setForm({...form, recommendationText: e.target.value})} className="w-full border rounded px-3 py-2" rows={3} />
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { createRule({...form, triggerCondition: form.triggerCondition}); setShowCreate(false); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
