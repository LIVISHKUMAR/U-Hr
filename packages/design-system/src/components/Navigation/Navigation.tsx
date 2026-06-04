import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface NavItemProps {
  icon?: React.ReactNode;
  children: React.ReactNode;
  to?: string;
  isActive?: boolean;
  onClick?: () => void;
}

export const NavItem: React.FC<NavItemProps> = ({ icon, children, isActive = false, onClick }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [isHovered, setHovered] = useState(false);

  return (
    <div
      style={{
        display: 'flex', alignItems: 'center', gap: '12px',
        cursor: 'pointer', fontFamily: 'var(--font-family-body)',
        fontWeight: isActive ? (isNeo ? 700 : 600) : 400,
        fontSize: '14px', transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
        textDecoration: 'none', userSelect: 'none', whiteSpace: 'nowrap',
        padding: isNeo ? '10px 14px' : '10px 12px',
        margin: isNeo ? '3px 8px' : '2px 8px',
        borderRadius: isNeo ? '8px' : '10px',
        backgroundColor: isActive ? (isNeo ? '#FFE66D' : 'rgba(37,99,235,0.1)') : (isHovered ? (isNeo ? 'rgba(255,255,255,0.06)' : 'rgba(255,255,255,0.04)') : 'transparent'),
        color: isActive ? (isNeo ? '#000' : '#fff') : (isNeo ? '#fff' : '#94A3B8'),
        border: isActive && isNeo ? '2px solid #000' : '2px solid transparent',
        boxShadow: isActive && isNeo ? '3px 3px 0px #000' : 'none',
      }}
      onClick={onClick}
      onMouseEnter={() => setHovered(true)}
      onMouseLeave={() => setHovered(false)}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); onClick?.(); } }}
      aria-current={isActive ? 'page' : undefined}
    >
      {icon && <span style={{ display: 'flex', alignItems: 'center', fontSize: '18px', opacity: isActive ? 1 : 0.6, width: 20, justifyContent: 'center' }}>{icon}</span>}
      {children}
    </div>
  );
};

export const NavGroup: React.FC<{ title?: string; children: React.ReactNode }> = ({ title, children }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{ marginBottom: '4px' }}>
      {title && (
        <div style={{
          padding: '8px 16px', fontSize: '11px', fontWeight: 700,
          textTransform: 'uppercase', letterSpacing: '0.08em',
          color: isNeo ? 'rgba(255,255,255,0.4)' : '#475569',
        }}>
          {title}
        </div>
      )}
      {children}
    </div>
  );
};

export const NavDivider: React.FC = () => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return <hr style={{ border: 'none', margin: '8px 16px', borderTop: isNeo ? '2px solid rgba(255,255,255,0.08)' : '1px solid #1E293B' }} />;
};

export const Navigation: React.FC<{ children: React.ReactNode; logo?: React.ReactNode; width?: number }> = ({ children, logo, width = 260 }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [isOpen, setIsOpen] = useState(false);

  return (
    <>
      <button
        onClick={() => setIsOpen(!isOpen)}
        className="uhr-nav-toggle"
        style={{
          display: 'none', position: 'fixed', top: '12px', left: '12px',
          zIndex: 1001,
          backgroundColor: isNeo ? '#1A1A2E' : '#0F172A',
          border: isNeo ? '2px solid #000' : 'none',
          borderRadius: '8px', padding: '10px', cursor: 'pointer',
          color: '#fff', boxShadow: isNeo ? '3px 3px 0px #000' : '0 2px 8px rgba(0,0,0,0.2)',
        }}
        aria-label="Toggle navigation menu"
      >
        <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
          <path d="M3 5h14M3 10h14M3 15h14" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
        </svg>
      </button>
      <nav
        style={{
          minHeight: '100vh', position: 'fixed', top: 0, left: 0,
          overflowY: 'auto', zIndex: 1000, width,
          transition: 'transform 0.3s cubic-bezier(0.4, 0, 0.2, 1), width 0.3s cubic-bezier(0.4, 0, 0.2, 1)',
          display: 'flex', flexDirection: 'column',
          backgroundColor: isNeo ? '#1A1A2E' : '#0F172A',
          borderRight: isNeo ? '4px solid #000' : '1px solid #1E293B',
          transform: isOpen ? 'translateX(0)' : 'none',
        }}
        className={'uhr-nav' + (isOpen ? ' uhr-nav-open' : '')}
        aria-label="Main navigation"
      >
        {logo && (
          <div style={{
            padding: '20px 20px', display: 'flex', alignItems: 'center', justifyContent: 'space-between',
            borderBottom: isNeo ? '3px solid #000' : '1px solid #1E293B',
          }}>
            {logo}
          </div>
        )}
        <div style={{ paddingTop: '12px', flex: 1 }}>{children}</div>
        <div style={{
          padding: '16px 20px',
          borderTop: isNeo ? '3px solid #000' : '1px solid #1E293B',
          fontSize: '11px',
          color: isNeo ? 'rgba(255,255,255,0.3)' : '#475569',
          textAlign: 'center',
        }}>
          U Hr v1.0
        </div>
      </nav>
    </>
  );
};
