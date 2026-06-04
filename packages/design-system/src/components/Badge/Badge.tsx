import React from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface BadgeProps {
  variant?: 'success' | 'warning' | 'error' | 'info' | 'neutral' | 'primary';
  size?: 'sm' | 'md' | 'lg';
  children: React.ReactNode;
  dot?: boolean;
  pulse?: boolean;
  style?: React.CSSProperties;
}

const colorMap: Record<string, { bg: string; color: string; border: string }> = {
  success: { bg: 'var(--color-success-bg)', color: 'var(--color-success)', border: 'var(--color-success-border)' },
  warning: { bg: 'var(--color-warning-bg)', color: 'var(--color-warning)', border: 'var(--color-warning-border)' },
  error: { bg: 'var(--color-error-bg)', color: 'var(--color-error)', border: 'var(--color-error-border)' },
  info: { bg: 'var(--color-info-bg)', color: 'var(--color-info)', border: 'var(--color-info-border)' },
  neutral: { bg: 'var(--color-light)', color: 'var(--color-text-secondary)', border: 'var(--color-border)' },
  primary: { bg: 'var(--color-primary-light)', color: 'var(--color-primary)', border: 'var(--color-primary)' },
};

const sizeMap = {
  sm: { padding: '1px 7px', fontSize: '11px', lineHeight: '18px' },
  md: { padding: '2px 10px', fontSize: '12px', lineHeight: '22px' },
  lg: { padding: '4px 14px', fontSize: '14px', lineHeight: '26px' },
};

export const Badge: React.FC<BadgeProps> = ({ variant = 'neutral', size = 'md', children, dot = false, pulse = false, style }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const c = colorMap[variant] || colorMap.neutral;

  return (
    <span
      style={{
        display: 'inline-flex', alignItems: 'center', gap: '6px',
        ...style,
        backgroundColor: c.bg, color: c.color,
        border: isNeo ? `2px solid ${c.border}` : `1px solid ${c.border}`,
        borderRadius: isNeo ? '6px' : '100px',
        fontWeight: isNeo ? 700 : 600,
        fontFamily: 'var(--font-family-body)',
        letterSpacing: '0.01em', whiteSpace: 'nowrap',
        ...sizeMap[size],
      }}
    >
      {dot && (
        <span
          style={{
            width: 6, height: 6, borderRadius: '50%', flexShrink: 0,
            backgroundColor: c.color,
            animation: pulse ? 'badgePulse 2s ease-in-out infinite' : undefined,
          }}
        />
      )}
      {children}
    </span>
  );
};
