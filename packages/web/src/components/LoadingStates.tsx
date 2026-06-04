import React from 'react';
import { useTheme } from '@uhr/design-system';

export const LoadingSpinner: React.FC<{ size?: number; text?: string }> = ({ size = 32, text }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', padding: '48px 24px', gap: '16px' }}>
      <div style={{
        width: size, height: size,
        border: isNeo ? `4px solid #000` : `3px solid var(--color-border)`,
        borderTopColor: isNeo ? '#FF6B35' : 'var(--color-primary)',
        borderRadius: '50%',
        animation: 'spin 0.6s linear infinite',
      }} />
      {text && <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', fontWeight: 500 }}>{text}</p>}
    </div>
  );
};

export const LoadingCard: React.FC = () => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '16px', padding: '24px' }}>
      {[1, 2, 3].map(i => (
        <div key={i} style={{
          height: '16px', borderRadius: isNeo ? '4px' : '8px',
          background: 'linear-gradient(90deg, var(--color-skeleton, #E2E8F0) 25%, var(--color-light, #F1F5F9) 50%, var(--color-skeleton, #E2E8F0) 75%)',
          backgroundSize: '200% 100%',
          animation: 'skeleton 1.5s ease-in-out infinite',
          width: `${85 - i * 15}%`,
        }} />
      ))}
    </div>
  );
};

export const LoadingTable: React.FC<{ rows?: number; cols?: number }> = ({ rows = 5, cols = 4 }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{ padding: '24px' }}>
      {Array.from({ length: rows }).map((_, r) => (
        <div key={r} style={{ display: 'flex', gap: '16px', padding: '12px 0', borderBottom: `1px solid ${isNeo ? '#000' : 'var(--color-border)'}` }}>
          {Array.from({ length: cols }).map((_, c) => (
            <div key={c} style={{
              height: '14px', borderRadius: '6px', flex: c === 0 ? 2 : 1,
              background: 'linear-gradient(90deg, var(--color-skeleton, #E2E8F0) 25%, var(--color-light, #F1F5F9) 50%, var(--color-skeleton, #E2E8F0) 75%)',
              backgroundSize: '200% 100%',
              animation: `skeleton 1.5s ease-in-out ${r * 0.1}s infinite`,
            }} />
          ))}
        </div>
      ))}
    </div>
  );
};
