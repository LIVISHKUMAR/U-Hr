import React from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { Card, Button, Badge } from '@uhr/design-system';
import { useEmployee } from '../../hooks/useEmployees';
import { usePermission } from '../../hooks/usePermission';
import SystemRolesTab from './SystemRolesTab';

const fallback = {
  name: 'Sarah Chen', initials: 'SC', role: 'Senior Software Engineer', dept: 'Engineering',
  email: 'sarah@uhr.com', phone: '+1 555-0123', joined: '2022-03-15', status: 'Active',
  dob: '1992-06-15', gender: 'Female', blood: 'O+', nationality: 'American',
  marital: 'Single', emergency: '+1 555-0456', empType: 'Full-time',
  designation: 'Senior Developer', grade: 'L4', reporting: 'Alex Johnson',
  workMode: 'Hybrid', education: 'BS Computer Science, Stanford University, 2014 (GPA: 3.8)',
  documents: 'Resume, ID Proof, Education Certificates, Experience Letters uploaded.',
  history: 'Joined as Software Engineer (2022). Promoted to Senior Developer (2023).',
};

const FieldRow: React.FC<{ label: string; value: string }> = ({ label, value }) => (
  <div style={{ display: 'flex', flexDirection: 'column', gap: '2px' }}>
    <span style={{ fontSize: '11px', fontWeight: 600, color: 'var(--color-text-tertiary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>{label}</span>
    <span style={{ fontSize: '14px', color: 'var(--color-text-primary)', fontWeight: 500 }}>{value}</span>
  </div>
);

const baseTabs = ['Personal Information', 'Professional', 'Education', 'Documents', 'History'];

export default function EmployeeDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { data, isLoading } = useEmployee(id || '');
  const emp = isLoading || !data ? fallback : data;
  const [activeTab, setActiveTab] = React.useState('Personal Information');
  const perm = usePermission();

  const canViewRoles = perm.hasPermission('PERM_rbac.user_role.read') || perm.hasRole('SUPER_ADMIN');
  const tabs = canViewRoles ? [...baseTabs, 'System Roles'] : baseTabs;

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '4px' }}>
            <button onClick={() => navigate('/employees')} style={{
              background: 'none', border: 'none', cursor: 'pointer', padding: '4px 8px',
              borderRadius: '8px', color: 'var(--color-text-secondary)', fontSize: '14px',
              display: 'flex', alignItems: 'center', gap: '4px', transition: 'all 0.15s',
            }}
              onMouseEnter={e => { e.currentTarget.style.background = 'var(--color-light)'; e.currentTarget.style.color = 'var(--color-text-primary)'; }}
              onMouseLeave={e => { e.currentTarget.style.background = 'transparent'; e.currentTarget.style.color = 'var(--color-text-secondary)'; }}
            >
              <svg width="16" height="16" viewBox="0 0 20 20" fill="none"><path d="M13 4l-6 6 6 6" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/></svg>
              Back
            </button>
            <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Employee Profile</h2>
          </div>
          <p style={{ fontSize: '13px', color: 'var(--color-text-tertiary)', marginLeft: '56px' }}>Employee ID: EMP-{id || '001'}</p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <Button variant="outline" size="sm">Edit Profile</Button>
          <Button variant="ghost" size="sm">Actions</Button>
        </div>
      </div>

      <Card padding="lg" variant="elevated" style={{ marginBottom: '24px' }}>
        <div style={{ display: 'flex', gap: '24px', alignItems: 'flex-start' }}>
          <div style={{
            width: 80, height: 80, borderRadius: '16px',
            background: 'linear-gradient(135deg, var(--color-primary), var(--color-primary-hover))',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: '#fff', fontSize: '28px', fontWeight: 700, flexShrink: 0,
            boxShadow: '0 4px 12px rgba(0,0,0,0.1)',
          }}>
            {emp.initials || 'SC'}
          </div>
          <div style={{ flex: 1 }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '4px' }}>
              <h3 style={{ fontSize: '20px', fontWeight: 700, color: 'var(--color-text-primary)', margin: 0 }}>{emp.name || 'Sarah Chen'}</h3>
              <Badge variant={emp.status === 'Active' ? 'success' : 'warning'} size="sm" dot>{emp.status || 'Active'}</Badge>
            </div>
            <p style={{ color: 'var(--color-text-secondary)', fontSize: '14px', marginBottom: '14px' }}>{emp.role || 'Senior Software Engineer'} · {emp.dept || 'Engineering'}</p>
            <div style={{ display: 'flex', gap: '24px', fontSize: '13px', color: 'var(--color-text-tertiary)', flexWrap: 'wrap' }}>
              <span style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                <svg width="14" height="14" viewBox="0 0 20 20" fill="none"><path d="M16 16v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><circle cx="10" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/></svg>
                {emp.email}
              </span>
              <span style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                <svg width="14" height="14" viewBox="0 0 20 20" fill="none"><path d="M3 5a2 2 0 012-2h10a2 2 0 012 2v10a2 2 0 01-2 2H5a2 2 0 01-2-2V5z" stroke="currentColor" strokeWidth="1.5"/><path d="M3 8h14" stroke="currentColor" strokeWidth="1.5"/></svg>
                {emp.phone}
              </span>
              <span style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                <svg width="14" height="14" viewBox="0 0 20 20" fill="none"><rect x="2" y="3" width="16" height="15" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 7h16" stroke="currentColor" strokeWidth="1.5"/><path d="M6 1v4M14 1v4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>
                Joined {emp.joined}
              </span>
            </div>
          </div>
        </div>
      </Card>

      <div style={{ display: 'flex', gap: '4px', borderBottom: '1px solid var(--color-border)', marginBottom: '20px', overflowX: 'auto' }}>
        {tabs.map(tab => (
          <button key={tab}
            onClick={() => setActiveTab(tab)}
            style={{
              padding: '8px 16px', cursor: 'pointer', fontSize: '13px',
              fontWeight: activeTab === tab ? 600 : 400,
              color: activeTab === tab ? 'var(--color-primary)' : 'var(--color-text-secondary)',
              backgroundColor: 'transparent', border: 'none',
              borderBottom: activeTab === tab ? '2px solid var(--color-primary)' : '2px solid transparent',
              marginBottom: '-1px', transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
              whiteSpace: 'nowrap',
            }}
          >
            {tab}
          </button>
        ))}
      </div>

      <Card padding="lg" variant="default">
        {activeTab === 'Personal Information' && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: '24px' }}>
            <FieldRow label="Date of Birth" value={emp.dob || '1992-06-15'} />
            <FieldRow label="Gender" value={emp.gender || 'Female'} />
            <FieldRow label="Blood Group" value={emp.blood || 'O+'} />
            <FieldRow label="Nationality" value={emp.nationality || 'American'} />
            <FieldRow label="Marital Status" value={emp.marital || 'Single'} />
            <FieldRow label="Emergency Contact" value={emp.emergency || '+1 555-0456'} />
          </div>
        )}
        {activeTab === 'Professional' && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(220px, 1fr))', gap: '24px' }}>
            <FieldRow label="Employee Type" value={emp.empType || 'Full-time'} />
            <FieldRow label="Department" value={emp.dept || 'Engineering'} />
            <FieldRow label="Designation" value={emp.designation || 'Senior Developer'} />
            <FieldRow label="Grade" value={emp.grade || 'L4'} />
            <FieldRow label="Reporting Manager" value={emp.reporting || 'Alex Johnson'} />
            <FieldRow label="Work Mode" value={emp.workMode || 'Hybrid'} />
          </div>
        )}
        {activeTab === 'Education' && <p style={{ fontSize: '14px', lineHeight: '1.6', color: 'var(--color-text-secondary)' }}>{emp.education || 'BS Computer Science, Stanford University, 2014 (GPA: 3.8)'}</p>}
        {activeTab === 'Documents' && <p style={{ fontSize: '14px', lineHeight: '1.6', color: 'var(--color-text-secondary)' }}>{emp.documents || 'Resume, ID Proof, Education Certificates, Experience Letters uploaded.'}</p>}
        {activeTab === 'History' && <p style={{ fontSize: '14px', lineHeight: '1.6', color: 'var(--color-text-secondary)' }}>{emp.history || 'Joined as Software Engineer (2022). Promoted to Senior Developer (2023).'}</p>}
        {activeTab === 'System Roles' && <SystemRolesTab userId={id || ''} />}
      </Card>
    </div>
  );
}
