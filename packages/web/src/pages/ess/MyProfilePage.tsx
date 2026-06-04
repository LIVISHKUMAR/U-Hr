import React from 'react';
import { Card, Button, Input, Badge } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import { useEmployee, useUpdateEmployee } from '../../hooks/useEmployees';

const fallback = {
  id: '1', employeeCode: 'EMP-001',
  name: 'Sarah Chen', email: 'sarah@uhr.com', workEmail: 'sarah.chen@uhr.com',
  phone: '+1-555-0100', dob: '1990-05-15', gender: 'Female', bloodGroup: 'O+',
  nationality: 'American', maritalStatus: 'Single',
  address: '123 Main St, Apt 4B', city: 'San Francisco', state: 'CA', country: 'USA', zipCode: '94105',
  department: 'Engineering', designation: 'Senior Developer', jobGrade: 'L4',
  reportingManager: 'Alex Johnson', hrBusinessPartner: 'Maria Garcia',
  workLocation: 'San Francisco HQ', employmentType: 'Full-time',
  dateOfJoining: '2022-03-15', probationEndDate: '2022-09-15', confirmationDate: '2022-09-15',
  status: 'Active',
  bankName: 'Chase Bank', accountNumber: '****5678', ifscCode: 'CHAS0001234',
  panNumber: 'ABCDE1234F', uanNumber: '100123456789',
};

function PersonIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
      <circle cx="12" cy="7" r="4" />
    </svg>
  );
}

function BriefcaseIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="2" y="7" width="20" height="14" rx="2" ry="2" />
      <path d="M16 21V5a2 2 0 0 0-2-2h-4a2 2 0 0 0-2 2v16" />
    </svg>
  );
}

function MapPinIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z" />
      <circle cx="12" cy="10" r="3" />
    </svg>
  );
}

function BankIcon() {
  return (
    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="1 12 12 3 23 12" />
      <path d="M5 12v6h14v-6" />
      <rect x="3" y="18" width="18" height="3" rx="1" />
    </svg>
  );
}

function CancelIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="18" y1="6" x2="6" y2="18" />
      <line x1="6" y1="6" x2="18" y2="18" />
    </svg>
  );
}

function SaveIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M19 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11l5 5v11a2 2 0 0 1-2 2z" />
      <polyline points="17 21 17 13 7 13 7 21" />
      <polyline points="7 3 7 8 15 8" />
    </svg>
  );
}

const sectionHeaderStyle: React.CSSProperties = {
  display: 'flex', alignItems: 'center', gap: '8px',
  fontSize: '15px', fontWeight: 600, marginBottom: '16px',
  color: 'var(--color-text-primary)',
};

export default function MyProfilePage() {
  const { user } = useAuthStore();
  const employeeId = user?.id || '1';
  const { data: profile, isLoading } = useEmployee(employeeId);
  const updateEmployee = useUpdateEmployee(employeeId);
  const p = profile || fallback;

  const handleSave = () => {
    updateEmployee.mutate(p, {
      onSuccess: () => alert('Profile updated'),
      onError: (e: any) => alert('Failed: ' + (e?.message || 'Unknown')),
    });
  };

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>My Profile</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Welcome back, {user?.name || p.name}</p>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
        <Card padding="md">
          <div style={sectionHeaderStyle}>
            <PersonIcon />
            Personal Information
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Full Name" defaultValue={p.name} disabled />
            <Input label="Email (Personal)" defaultValue={p.email} />
            <Input label="Phone" defaultValue={p.phone} />
            <Input label="Date of Birth" type="date" defaultValue={p.dob} />
            <Input label="Gender" defaultValue={p.gender} />
            <Input label="Blood Group" defaultValue={p.bloodGroup} />
            <Input label="Nationality" defaultValue={p.nationality} />
            <Input label="Marital Status" defaultValue={p.maritalStatus} />
          </div>
        </Card>

        <Card padding="md">
          <div style={sectionHeaderStyle}>
            <BriefcaseIcon />
            Employment Information
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Employee Code" defaultValue={p.employeeCode} disabled />
            <Input label="Department" defaultValue={p.department} disabled />
            <Input label="Designation" defaultValue={p.designation} disabled />
            <Input label="Job Grade" defaultValue={p.jobGrade} disabled />
            <Input label="Reporting Manager" defaultValue={p.reportingManager} disabled />
            <Input label="HR Business Partner" defaultValue={p.hrBusinessPartner} disabled />
            <Input label="Work Location" defaultValue={p.workLocation} disabled />
            <Input label="Date of Joining" defaultValue={p.dateOfJoining} disabled />
            <div>
              <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Status</div>
              <Badge variant="success" dot>{p.status}</Badge>
            </div>
          </div>
        </Card>

        <Card padding="md">
          <div style={sectionHeaderStyle}>
            <MapPinIcon />
            Address
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Street" defaultValue={p.address} />
            <Input label="City" defaultValue={p.city} />
            <Input label="State" defaultValue={p.state} />
            <Input label="Country" defaultValue={p.country} />
            <Input label="Zip Code" defaultValue={p.zipCode} />
          </div>
        </Card>

        <Card padding="md">
          <div style={sectionHeaderStyle}>
            <BankIcon />
            Banking & Statutory
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Bank Name" defaultValue={p.bankName} />
            <Input label="Account Number" defaultValue={p.accountNumber} disabled />
            <Input label="IFSC Code" defaultValue={p.ifscCode} />
            <Input label="PAN Number" defaultValue={p.panNumber} />
            <Input label="UAN Number" defaultValue={p.uanNumber} />
          </div>
        </Card>
      </div>

      <div style={{ display: 'flex', gap: '12px', marginTop: '16px' }}>
        <Button onClick={handleSave} disabled={updateEmployee.isPending}>
          <SaveIcon /> {updateEmployee.isPending ? 'Saving...' : 'Save Changes'}
        </Button>
        <Button variant="outline">
          <CancelIcon /> Request Update (HR Approval)
        </Button>
      </div>
    </div>
  );
}
