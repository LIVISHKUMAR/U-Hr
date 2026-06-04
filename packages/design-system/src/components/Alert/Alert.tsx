import React from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface AlertProps {
  variant?: 'success' | 'warning' | 'error' | 'info';
  title?: string;
  children: React.ReactNode;
  onClose?: () => void;
}

const iconMap: Record<string, string> = { success: '✓', warning: '⚠', error: '✕', info: 'ℹ' };
const colorMap: Record<string, { bg: string; border: string; icon: string; iconBg: string }> = {
  success: { bg: 'var(--color-success-bg)', border: 'var(--color-success)', icon: 'var(--color-success)', iconBg: 'var(--color-success-bg)' },
  warning: { bg: 'var(--color-warning-bg)', border: 'var(--color-warning)', icon: 'var(--color-warning)', iconBg: 'var(--color-warning-bg)' },
  error: { bg: 'var(--color-error-bg)', border: 'var(--color-error)', icon: 'var(--color-error)', iconBg: 'var(--color-error-bg)' },
  info: { bg: 'var(--color-info-bg)', border: 'var(--color-info)', icon: 'var(--color-info)', iconBg: 'var(--color-info-bg)' },
};

export const Alert: React.FC<AlertProps> = ({ variant = 'info', title, children, onClose }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const c = colorMap[variant];

  return (
    <div
      style={{
        padding: '16px', backgroundColor: c.bg,
        border: isNeo ? `3px solid ${c.border}` : `1px solid ${c.border}`,
        borderRadius: isNeo ? '8px' : '12px',
        display: 'flex', alignItems: 'flex-start', gap: '12px',
        fontFamily: 'var(--font-family-body)', position: 'relative',
        animation: 'slideDown 0.2s ease',
      }}
      role="alert"
    >
      <span style={{
        width: '24px', height: '24px', borderRadius: '50%', backgroundColor: c.iconBg,
        color: c.icon, display: 'flex', alignItems: 'center', justifyContent: 'center',
        fontSize: '13px', fontWeight: 700, flexShrink: 0, border: `1.5px solid ${c.icon}`,
      }}>
        {iconMap[variant]}
      </span>
      <div style={{ flex: 1, fontSize: '14px', color: 'var(--color-text-secondary)', lineHeight: '1.5' }}>
        {title && <div style={{ fontWeight: 600, marginBottom: '4px', color: 'var(--color-text-primary)', fontSize: '14px' }}>{title}</div>}
        <div>{children}</div>
      </div>
      {onClose && (
        <button
          onClick={onClose}
          style={{
            background: 'none', border: 'none', cursor: 'pointer', fontSize: '18px',
            color: 'var(--color-text-secondary)', padding: '0', width: 24, height: 24,
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            borderRadius: '4px', flexShrink: 0, opacity: 0.6,
            transition: 'opacity 0.15s',
          }}
          onMouseEnter={e => { e.currentTarget.style.opacity = '1'; }}
          onMouseLeave={e => { e.currentTarget.style.opacity = '0.6'; }}
          aria-label="Close alert"
        >
          ✕
        </button>
      )}
    </div>
  );
};
