import React from 'react';
import { Card, Button, Input, Select, Tabs, TabList, Tab, TabPanel, Checkbox, Badge } from '@uhr/design-system';

function SettingsIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="12" cy="12" r="3" /><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z" />
    </svg>
  );
}

const tabIcons = [
  <svg key="company" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><rect x="2" y="7" width="20" height="14" rx="2" ry="2" /><path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16" /></svg>,
  <svg key="users" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" /><circle cx="9" cy="7" r="4" /><path d="M23 21v-2a4 4 0 0 0-3-3.87" /><path d="M16 3.13a4 4 0 0 1 0 7.75" /></svg>,
  <svg key="workflows" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><line x1="8" y1="6" x2="21" y2="6" /><line x1="8" y1="12" x2="21" y2="12" /><line x1="8" y1="18" x2="21" y2="18" /><line x1="3" y1="6" x2="3.01" y2="6" /><line x1="3" y1="12" x2="3.01" y2="12" /><line x1="3" y1="18" x2="3.01" y2="18" /></svg>,
  <svg key="templates" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" /><polyline points="14 2 14 8 20 8" /><line x1="16" y1="13" x2="8" y2="13" /><line x1="16" y1="17" x2="8" y2="17" /></svg>,
  <svg key="integrations" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M10 13a5 5 0 0 0 7.54.54l3-3a5 5 0 0 0-7.07-7.07l-1.72 1.71" /><path d="M14 11a5 5 0 0 0-7.54-.54l-3 3a5 5 0 0 0 7.07 7.07l1.71-1.71" /></svg>,
  <svg key="security" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z" /></svg>,
];

const tabLabels = ['Company', 'Users & Roles', 'Workflows', 'Templates', 'Integrations', 'Security'];

export default function SettingsPage() {
  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Admin & Settings</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Configure company info, roles, workflows, templates, integrations, and security</p>
        </div>
      </div>
      <Tabs defaultTab="company">
        <TabList>
          {tabLabels.map((label, i) => {
            const idMap = ['company', 'users', 'workflows', 'templates', 'integrations', 'security'];
            return <Tab key={idMap[i]} id={idMap[i]}>{tabIcons[i]}{label}</Tab>;
          })}
        </TabList>
        <TabPanel id="company">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Company Information</h3>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
              <Input label="Company Name" defaultValue="U Hr Inc." />
              <Input label="Registration Number" defaultValue="CIN-U72200XX2024XXX100" />
              <Input label="Tax ID" defaultValue="TAX-123456" />
              <Select label="Currency" options={[{ value: 'USD', label: 'USD ($)' }, { value: 'EUR', label: 'EUR (€)' }, { value: 'INR', label: 'INR (₹)' }]} defaultValue="USD" />
              <Select label="Timezone" options={[{ value: 'UTC', label: 'UTC' }, { value: 'EST', label: 'EST' }, { value: 'IST', label: 'IST' }]} defaultValue="UTC" />
              <Select label="Date Format" options={[{ value: 'YYYY-MM-DD', label: 'YYYY-MM-DD' }, { value: 'DD/MM/YYYY', label: 'DD/MM/YYYY' }, { value: 'MM/DD/YYYY', label: 'MM/DD/YYYY' }]} />
            </div>
            <div style={{ marginTop: '16px', display: 'flex', gap: '8px' }}>
              <Button>Save Changes</Button>
              <Button variant="outline">Cancel</Button>
            </div>
          </Card>
        </TabPanel>
        <TabPanel id="users">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>User Management</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
              {['Super Admin - Full System Access', 'HR Manager - All HR modules', 'HR Executive - Limited HR access', 'Payroll Manager - Payroll module only', 'Department Head - Department-level access', 'Employee Self-Service', 'Read-Only Reports', 'Guest / Auditor'].map((l, i) => (
                <Checkbox key={l} checked={i < 5} onChange={() => {}} label={l} />
              ))}
            </div>
            <div style={{ marginTop: '16px' }}><Button>Add New Role</Button></div>
          </Card>
        </TabPanel>
        <TabPanel id="workflows">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Workflow Configurations</h3>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
              {[
                { name: 'Leave Approval', flow: 'Manager > HR > Director' },
                { name: 'Expense Reimbursement', flow: 'Manager > Finance' },
                { name: 'Recruitment', flow: 'HR > Manager > HR Head' },
              ].map((w, i) => (
                <div key={i} style={{ padding: '12px', border: '1px solid var(--color-border)', borderRadius: '8px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <div>
                    <div style={{ fontWeight: 600, color: 'var(--color-text-primary)' }}>{w.name}</div>
                    <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>{w.flow}</div>
                  </div>
                  <Button size="sm" variant="ghost">Edit</Button>
                </div>
              ))}
            </div>
          </Card>
        </TabPanel>
        <TabPanel id="templates">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Document Templates</h3>
            <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)' }}>Offer letter, Appointment letter, Confirmation letter, Separation letter, Experience letter templates available.</p>
          </Card>
        </TabPanel>
        <TabPanel id="integrations">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Third-Party Integrations</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(200px, 1fr))', gap: '12px' }}>
              {[{ n: 'Slack', s: 'Connected' }, { n: 'Google Workspace', s: 'Connected' }, { n: 'QuickBooks', s: 'Pending' }, { n: 'Okta SSO', s: 'Not Configured' }].map(i => (
                <div key={i.n} style={{ padding: '12px', border: '1px solid var(--color-border)', borderRadius: '8px' }}>
                  <div style={{ fontWeight: 600, fontSize: '14px', color: 'var(--color-text-primary)' }}>{i.n}</div>
                  <Badge variant={i.s === 'Connected' ? 'success' : i.s === 'Pending' ? 'warning' : 'neutral'}>{i.s}</Badge>
                </div>
              ))}
            </div>
          </Card>
        </TabPanel>
        <TabPanel id="security">
          <Card padding="md">
            <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px', color: 'var(--color-text-primary)' }}>Security Settings</h3>
            <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)' }}>Password policy, 2FA, IP whitelisting, session timeout, and audit logs configuration.</p>
          </Card>
        </TabPanel>
      </Tabs>
    </div>
  );
}
