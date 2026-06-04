import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { Card, Input, Select, Badge } from '@uhr/design-system';
import { useEmployees } from '../../hooks/useEmployees';
import { LoadingTable } from '../../components/LoadingStates';
import { ErrorState } from '../../components/ErrorState';
import { EmptyState } from '../../components/EmptyState';

const bgColors = ['#FF6B35', '#4ECDC4', '#2563EB', '#8B5CF6', '#06D6A0', '#F59E0B', '#118AB2', '#EC4899', '#14B8A6', '#FF6B35'];
const statusVariant = (s: string) => s === 'Active' ? 'success' as const : s === 'Inactive' ? 'neutral' as const : s === 'Resigned' ? 'warning' as const : 'error' as const;

export default function EmployeeListPage() {
  const navigate = useNavigate();
  const [search, setSearch] = useState('');
  const [deptFilter, setDeptFilter] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const { data, isLoading, error, refetch } = useEmployees({ search: search || undefined, department: deptFilter || undefined, status: statusFilter || undefined });

  const employees = Array.isArray(data) ? data : data?.content ?? [];

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '24px' }}>
        <div>
          <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>Employees</h2>
          <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Manage and view all employees across your organization</p>
        </div>
        <button style={{
          padding: '10px 20px', backgroundColor: 'var(--color-primary)', color: '#fff',
          border: 'none', borderRadius: '10px', cursor: 'pointer', fontSize: '14px',
          fontWeight: 600, display: 'flex', alignItems: 'center', gap: '8px',
          transition: 'all 0.15s ease', boxShadow: '0 1px 3px rgba(0,0,0,0.1)',
        }}
          onMouseEnter={e => { e.currentTarget.style.transform = 'translateY(-1px)'; e.currentTarget.style.boxShadow = '0 4px 12px rgba(0,0,0,0.15)'; }}
          onMouseLeave={e => { e.currentTarget.style.transform = 'translateY(0)'; e.currentTarget.style.boxShadow = '0 1px 3px rgba(0,0,0,0.1)'; }}
        >
          <svg width="16" height="16" viewBox="0 0 20 20" fill="none"><path d="M10 3v14M3 10h14" stroke="#fff" strokeWidth="2" strokeLinecap="round"/></svg>
          Add Employee
        </button>
      </div>

      <Card padding="md" variant="default" style={{ marginBottom: '20px' }}>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'flex-end', flexWrap: 'wrap' }}>
          <div style={{ flex: 1, minWidth: '240px' }}>
            <Input placeholder="Search by name, email, or ID..." value={search} onChange={e => setSearch(e.target.value)} leftIcon={<svg width="16" height="16" viewBox="0 0 20 20" fill="none"><circle cx="9" cy="9" r="5" stroke="currentColor" strokeWidth="1.5"/><path d="M13 13l4 4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>} />
          </div>
          <div style={{ width: '180px' }}>
            <Select placeholder="All Departments" value={deptFilter} onChange={e => setDeptFilter(e.target.value)} options={[{ value: 'engineering', label: 'Engineering' }, { value: 'design', label: 'Design' }, { value: 'product', label: 'Product' }, { value: 'marketing', label: 'Marketing' }, { value: 'sales', label: 'Sales' }, { value: 'hr', label: 'HR' }, { value: 'finance', label: 'Finance' }]} />
          </div>
          <div style={{ width: '150px' }}>
            <Select placeholder="All Status" value={statusFilter} onChange={e => setStatusFilter(e.target.value)} options={[{ value: 'Active', label: 'Active' }, { value: 'Inactive', label: 'Inactive' }, { value: 'Resigned', label: 'Resigned' }, { value: 'Terminated', label: 'Terminated' }]} />
          </div>
        </div>
      </Card>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
        <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>
          Showing <strong style={{ color: 'var(--color-text-primary)' }}>{employees.length}</strong> employees
        </div>
      </div>

      {isLoading ? (
        <LoadingTable rows={8} cols={6} />
      ) : error ? (
        <ErrorState message="Failed to load employees." onRetry={refetch} />
      ) : employees.length === 0 ? (
        <EmptyState
          title="No employees found"
          description={search || deptFilter || statusFilter ? "Try adjusting your filters." : "No employees have been added yet."}
          icon={<svg width="24" height="24" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M1 18v-2a4 4 0 014-4h4a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>}
        />
      ) : (
        <div style={{ overflowX: 'auto', border: '1px solid var(--color-border)', borderRadius: '14px', background: 'var(--color-surface)' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ backgroundColor: '#F8FAFC', borderBottom: '2px solid var(--color-border)' }}>
                {['Employee', 'Department', 'Designation', 'Joining Date', 'Status'].map(h => (
                  <th key={h} style={{ padding: '12px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, color: 'var(--color-text-secondary)', textTransform: 'uppercase', letterSpacing: '0.05em', whiteSpace: 'nowrap' }}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {employees.map((emp: any, i: number) => (
                <tr key={emp.id || i}
                  style={{ borderBottom: '1px solid var(--color-border)', cursor: 'pointer', transition: 'background 0.1s' }}
                  onClick={() => navigate(`/employees/${emp.id}`)}
                  onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-light)'; }}
                  onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent'; }}
                >
                  <td style={{ padding: '12px 16px' }}>
                    <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
                      <div style={{ width: 32, height: 32, borderRadius: '50%', backgroundColor: bgColors[emp.id?.charCodeAt(5) % 10 || 0], color: '#fff', display: 'flex', alignItems: 'center', justifyContent: 'center', fontSize: '12px', fontWeight: 600 }}>
                        {emp.firstName ? emp.firstName[0] : '?'}{emp.lastName ? emp.lastName[0] : ''}
                      </div>
                      <div>
                        <div style={{ fontSize: '14px', fontWeight: 500, color: 'var(--color-text-primary)' }}>{emp.firstName} {emp.lastName}</div>
                        <div style={{ fontSize: '12px', color: 'var(--color-text-tertiary)' }}>{emp.email}</div>
                      </div>
                    </div>
                  </td>
                  <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{emp.department || '—'}</td>
                  <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)' }}>{emp.designation || '—'}</td>
                  <td style={{ padding: '12px 16px', fontSize: '13px', color: 'var(--color-text-tertiary)' }}>{emp.dateOfJoining || '—'}</td>
                  <td style={{ padding: '12px 16px' }}>
                    <Badge variant={statusVariant(emp.status)} size="sm" dot>{emp.status}</Badge>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
