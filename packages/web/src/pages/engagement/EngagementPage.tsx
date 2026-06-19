import { useState } from 'react';
import { useEngagementSurveys } from '../../hooks/useEngagement';

export default function EngagementPage() {
  const { surveys, loading, createSurvey, activateSurvey, closeSurvey, deleteSurvey } = useEngagementSurveys();
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ title: '', description: '', surveyType: 'ANNUAL', anonymous: true });

  if (loading) return <div className="p-6">Loading surveys...</div>;

  const statusColor = (s: string) => {
    switch (s) {
      case 'ACTIVE': return 'bg-green-100 text-green-800';
      case 'DRAFT': return 'bg-gray-100 text-gray-600';
      case 'CLOSED': return 'bg-red-100 text-red-800';
      case 'ANALYZED': return 'bg-blue-100 text-blue-800';
      default: return 'bg-gray-100 text-gray-600';
    }
  };

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Engagement Surveys</h1>
        <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">New Survey</button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {surveys.map((survey: any) => (
          <div key={survey.id} className="p-4 border rounded-lg space-y-3">
            <div className="flex justify-between items-start">
              <div>
                <h3 className="font-semibold">{survey.title}</h3>
                <p className="text-sm text-gray-500">{survey.surveyType}</p>
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${statusColor(survey.status)}`}>{survey.status}</span>
            </div>
            {survey.description && <p className="text-sm text-gray-600">{survey.description}</p>}
            <div className="flex gap-2 text-sm">
              {survey.startDate && <span className="text-gray-500">Start: {new Date(survey.startDate).toLocaleDateString()}</span>}
              {survey.endDate && <span className="text-gray-500">End: {new Date(survey.endDate).toLocaleDateString()}</span>}
            </div>
            <div className="flex gap-2 pt-2 border-t">
              {survey.status === 'DRAFT' && <button onClick={() => activateSurvey(survey.id)} className="text-green-600 hover:text-green-800 text-sm">Activate</button>}
              {survey.status === 'ACTIVE' && <button onClick={() => closeSurvey(survey.id)} className="text-yellow-600 hover:text-yellow-800 text-sm">Close</button>}
              <button onClick={() => deleteSurvey(survey.id)} className="text-red-500 hover:text-red-700 text-sm">Delete</button>
            </div>
          </div>
        ))}
        {surveys.length === 0 && <p className="text-gray-500 col-span-full">No surveys yet.</p>}
      </div>

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-semibold">New Survey</h3>
            <input placeholder="Title" value={form.title} onChange={e => setForm({...form, title: e.target.value})} className="w-full border rounded px-3 py-2" />
            <textarea placeholder="Description" value={form.description} onChange={e => setForm({...form, description: e.target.value})} className="w-full border rounded px-3 py-2" rows={3} />
            <select value={form.surveyType} onChange={e => setForm({...form, surveyType: e.target.value})} className="w-full border rounded px-3 py-2">
              <option value="ANNUAL">Annual</option>
              <option value="QUARTERLY">Quarterly</option>
              <option value="PULSE">Pulse</option>
              <option value="CUSTOM">Custom</option>
            </select>
            <label className="flex items-center gap-2">
              <input type="checkbox" checked={form.anonymous} onChange={e => setForm({...form, anonymous: e.target.checked})} />
              <span className="text-sm">Anonymous responses</span>
            </label>
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { createSurvey(form); setShowCreate(false); setForm({ title: '', description: '', surveyType: 'ANNUAL', anonymous: true }); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
