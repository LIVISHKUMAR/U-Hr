import React, { useState } from 'react';
import { Card, Button, Select, Badge } from '@uhr/design-system';
import { useMyPayslips } from '../../hooks/usePayroll';
import { useAuthStore } from '../../store/authStore';

const fallbackPayslips = [
  { id: '1', month: 'May 2026', gross: 85000, deductions: 18500, net: 66500, status: 'PAID' },
  { id: '2', month: 'April 2026', gross: 85000, deductions: 18300, net: 66700, status: 'PAID' },
  { id: '3', month: 'March 2026', gross: 85000, deductions: 18300, net: 66700, status: 'PAID' },
  { id: '4', month: 'February 2026', gross: 85000, deductions: 18200, net: 66800, status: 'PAID' },
  { id: '5', month: 'January 2026', gross: 82000, deductions: 18000, net: 64000, status: 'PAID' },
  { id: '6', month: 'December 2025', gross: 82000, deductions: 18000, net: 64000, status: 'PAID' },
];

function DollarIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <line x1="12" y1="1" x2="12" y2="23" />
      <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6" />
    </svg>
  );
}

function TrendingDownIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <polyline points="23 18 13.5 8.5 8.5 13.5 1 6" />
      <polyline points="17 18 23 18 23 12" />
    </svg>
  );
}

function WalletIcon() {
  return (
    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="1" y="6" width="22" height="14" rx="2" ry="2" />
      <line x1="16" y1="14" x2="16" y2="14.01" />
      <path d="M1 10h22" />
    </svg>
  );
}

function DownloadIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
      <polyline points="7 10 12 15 17 10" />
      <line x1="12" y1="15" x2="12" y2="3" />
    </svg>
  );
}

function FileIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
      <polyline points="14 2 14 8 20 8" />
      <line x1="16" y1="13" x2="8" y2="13" />
      <line x1="16" y1="17" x2="8" y2="17" />
      <polyline points="10 9 9 9 8 9" />
    </svg>
  );
}

function CalculatorIcon() {
  return (
    <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <rect x="4" y="2" width="16" height="20" rx="2" />
      <line x1="8" y1="6" x2="16" y2="6" />
      <line x1="8" y1="10" x2="16" y2="10" />
      <line x1="8" y1="14" x2="8" y2="14.01" />
      <line x1="12" y1="14" x2="12" y2="14.01" />
      <line x1="16" y1="14" x2="16" y2="14.01" />
      <line x1="8" y1="18" x2="8" y2="18.01" />
      <line x1="12" y1="18" x2="12" y2="18.01" />
      <line x1="16" y1="18" x2="16" y2="18.01" />
    </svg>
  );
}

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '12px 16px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', letterSpacing: '0.5px', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '12px 16px', fontSize: '14px' };
const thRight: React.CSSProperties = { ...thStyle, textAlign: 'right' };
const tdRight: React.CSSProperties = { ...tdStyle, textAlign: 'right' };

export default function MyPayslipsPage() {
  const user = useAuthStore(s => s.user);
  const employeeId = user?.id || 'me';
  const { data: payslips } = useMyPayslips(employeeId);
  const [year, setYear] = useState('2026');

  const list = (payslips && payslips.length > 0) ? payslips : fallbackPayslips;
  const ytd = list
    .filter((p: any) => (p.month || p.period || '').toString().includes(year))
    .reduce((acc: any, p: any) => ({
      gross: acc.gross + (p.gross || p.grossEarnings || 0),
      deductions: acc.deductions + (p.deductions || p.totalDeductions || 0),
      net: acc.net + (p.net || p.netPay || 0),
    }), { gross: 0, deductions: 0, net: 0 });

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>My Payslips</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Download payslips, view YTD earnings, tax computation, and Form 16</p>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '16px', marginBottom: '24px' }}>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <DollarIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>YTD Gross ({year})</span>
          </div>
          <div style={{ fontSize: '28px', fontWeight: 700, color: 'var(--color-text-primary)' }}>₹{ytd.gross.toLocaleString()}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Total Earnings</div>
        </Card>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <TrendingDownIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>YTD Deductions ({year})</span>
          </div>
          <div style={{ fontSize: '28px', fontWeight: 700, color: 'var(--color-text-primary)' }}>₹{ytd.deductions.toLocaleString()}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Total Deductions</div>
        </Card>
        <Card padding="md" style={{ cursor: 'default', transition: 'box-shadow 0.2s' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '8px' }}>
            <WalletIcon />
            <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>YTD Net ({year})</span>
          </div>
          <div style={{ fontSize: '28px', fontWeight: 700, color: 'var(--color-text-primary)' }}>₹{ytd.net.toLocaleString()}</div>
          <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>Take Home</div>
        </Card>
      </div>

      <Card padding="md" style={{ marginBottom: '16px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
            <Select
              value={year}
              onChange={(e: any) => setYear(e.target.value)}
              options={[
                { value: '2026', label: '2026' },
                { value: '2025', label: '2025' },
                { value: '2024', label: '2024' },
              ]}
            />
            <Button variant="outline">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"><polygon points="22 3 11 14 11 22 13 20 13 14 22 3" /><line x1="5" y1="3" x2="19" y2="3" /></svg>
              Apply Filter
            </Button>
          </div>
          <div style={{ display: 'flex', gap: '8px' }}>
            <Button variant="ghost"><FileIcon /> Download Form 16</Button>
            <Button variant="ghost"><CalculatorIcon /> Tax Computation</Button>
          </div>
        </div>
      </Card>

      <Card padding="none">
        <div style={{ padding: '16px', borderBottom: '1px solid var(--color-border)' }}>
          <h3 style={{ fontSize: '16px', fontWeight: 600 }}>Payslip History</h3>
        </div>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Month</th>
              <th style={thRight}>Gross</th>
              <th style={thRight}>Deductions</th>
              <th style={thRight}>Net Pay</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {list.map((p: any, i: number) => (
              <tr
                key={p.id}
                style={{
                  borderTop: '1px solid var(--color-border)',
                  background: i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)',
                  transition: 'background 0.15s',
                  cursor: 'default',
                }}
                onMouseEnter={(e) => { e.currentTarget.style.background = 'var(--color-bg-hover, #f0f0f0)'; }}
                onMouseLeave={(e) => { e.currentTarget.style.background = i % 2 === 0 ? 'transparent' : 'var(--color-bg-secondary, #f9f9f9)'; }}
              >
                <td style={{ ...tdStyle, fontWeight: 500 }}>{p.month || p.period || '-'}</td>
                <td style={tdRight}>₹{(p.gross || p.grossEarnings || 0).toLocaleString()}</td>
                <td style={tdRight}>₹{(p.deductions || p.totalDeductions || 0).toLocaleString()}</td>
                <td style={{ ...tdRight, fontWeight: 600 }}>₹{(p.net || p.netPay || 0).toLocaleString()}</td>
                <td style={tdStyle}><Badge variant="success" dot>{p.status || 'PAID'}</Badge></td>
                <td style={tdStyle}>
                  <Button size="sm" variant="ghost">
                    <DownloadIcon /> Download PDF
                  </Button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>
    </div>
  );
}
