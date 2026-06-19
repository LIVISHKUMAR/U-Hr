import { useState } from 'react';
import { useCountryPayroll } from '../../hooks/useCountryPayroll';

export default function CountryPayrollPage() {
  const { profiles, loading, createProfile } = useCountryPayroll();
  const [selectedCountry, setSelectedCountry] = useState<string | null>(null);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ countryCode: '', countryName: '', currencyCode: '', currencySymbol: '' });

  if (loading) return <div className="p-6">Loading...</div>;

  return (
    <div className="p-6 space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">Multi-Country Payroll Configuration</h1>
        <button onClick={() => setShowCreate(true)} className="bg-blue-600 text-white px-4 py-2 rounded hover:bg-blue-700">Add Country</button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
        {profiles.map((p: any) => (
          <div key={p.id} className={`p-4 border rounded-lg cursor-pointer ${selectedCountry === p.countryCode ? 'border-blue-500 bg-blue-50' : 'border-gray-200 hover:border-gray-400'}`}
            onClick={() => setSelectedCountry(p.countryCode)}>
            <div className="flex justify-between items-start">
              <div>
                <p className="font-semibold text-lg">{p.countryCode} <span className="text-gray-500 font-normal">{p.countryName}</span></p>
                <p className="text-sm text-gray-600 mt-1">{p.currencyCode} ({p.currencySymbol})</p>
                <div className="flex gap-4 mt-2 text-xs text-gray-500">
                  <span>FY: {p.fiscalYearStart}-{p.fiscalYearEnd}</span>
                  <span>Week: {p.workWeekDays}d / {p.workWeekHours}h</span>
                </div>
                <div className="flex gap-4 mt-1 text-xs text-gray-500">
                  <span>OT: {p.overtimeMultiplier}x</span>
                  <span>Holiday: {p.holidayPremium}x</span>
                  {p.nightShiftPremium > 0 && <span>Night: +{(p.nightShiftPremium * 100).toFixed(0)}%</span>}
                </div>
                {p.minWageHourly && <p className="text-xs text-gray-500 mt-1">Min wage: {p.currencySymbol}{p.minWageHourly}/hr</p>}
              </div>
              <span className={`px-2 py-0.5 text-xs rounded-full ${p.enabled ? 'bg-green-100 text-green-800' : 'bg-gray-100 text-gray-600'}`}>{p.enabled ? 'Active' : 'Disabled'}</span>
            </div>
          </div>
        ))}
        {profiles.length === 0 && <p className="text-gray-500">No country profiles configured.</p>}
      </div>

      {selectedCountry && (
        <div className="p-4 border rounded-lg bg-gray-50">
          <p className="text-sm text-gray-600">Selected: <strong>{selectedCountry}</strong>. Tax rules, social contributions, and holidays are configured per-country in the backend API.</p>
          <p className="text-xs text-gray-400 mt-1">Full configuration UI will be available when feature.payroll.multi_country is enabled.</p>
        </div>
      )}

      {showCreate && (
        <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
          <div className="bg-white rounded-lg p-6 w-full max-w-md space-y-4">
            <h3 className="text-lg font-semibold">Add Country Profile</h3>
            <input placeholder="Country Code (e.g., USA)" value={form.countryCode} onChange={e => setForm({...form, countryCode: e.target.value})} className="w-full border rounded px-3 py-2" maxLength={3} />
            <input placeholder="Country Name" value={form.countryName} onChange={e => setForm({...form, countryName: e.target.value})} className="w-full border rounded px-3 py-2" />
            <input placeholder="Currency Code (e.g., USD)" value={form.currencyCode} onChange={e => setForm({...form, currencyCode: e.target.value})} className="w-full border rounded px-3 py-2" maxLength={3} />
            <input placeholder="Currency Symbol (e.g., $)" value={form.currencySymbol} onChange={e => setForm({...form, currencySymbol: e.target.value})} className="w-full border rounded px-3 py-2" maxLength={5} />
            <div className="flex justify-end gap-2">
              <button onClick={() => setShowCreate(false)} className="px-4 py-2 border rounded hover:bg-gray-50">Cancel</button>
              <button onClick={() => { createProfile(form); setShowCreate(false); setForm({ countryCode: '', countryName: '', currencyCode: '', currencySymbol: '' }); }} className="px-4 py-2 bg-blue-600 text-white rounded hover:bg-blue-700">Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
