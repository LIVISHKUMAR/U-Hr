import React from 'react';
import { useTheme } from '@uhr/design-system';

interface ErrorStateProps {
  title?: string;
  message: string;
  onRetry?: () => void;
}

export const ErrorState: React.FC<ErrorStateProps> = ({ title = 'Something went wrong', message, onRetry }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{
      display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
      padding: '48px 32px', textAlign: 'center',
      border: isNeo ? '3px solid #000' : '1px solid var(--color-error)',
      borderRadius: isNeo ? '8px' : '12px',
      backgroundColor: isNeo ? '#FFE8EC' : '#FEF2F2',
    }}>
      <div style={{
        width: 48, height: 48, borderRadius: '50%',
        backgroundColor: isNeo ? '#EF4444' : 'var(--color-error)',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        marginBottom: '16px', color: '#fff',
        boxShadow: isNeo ? '3px 3px 0px #000' : 'none',
      }}>
        <svg width="24" height="24" viewBox="0 0 20 20" fill="none"><path d="M10 6v4M10 14h.01M3.86 16h12.28c1.48 0 2.44-1.6 1.73-2.91L11.73 3.59c-.69-1.28-2.77-1.28-3.46 0L2.13 13.09C1.42 14.4 2.38 16 3.86 16z" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>
      </div>
      <h3 style={{ fontSize: '16px', fontWeight: isNeo ? 800 : 600, color: isNeo ? '#000' : 'var(--color-text-primary)', marginBottom: '6px', fontFamily: 'var(--font-family-heading)' }}>{title}</h3>
      <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', maxWidth: '360px', lineHeight: 1.5, marginBottom: onRetry ? '16px' : 0 }}>{message}</p>
      {onRetry && (
        <button
          onClick={onRetry}
          style={{
            padding: '8px 20px',
            backgroundColor: isNeo ? '#000' : 'var(--color-primary)',
            color: '#fff', border: isNeo ? '3px solid #000' : 'none',
            borderRadius: isNeo ? '6px' : '8px',
            fontSize: '13px', fontWeight: isNeo ? 800 : 600,
            cursor: 'pointer',
            boxShadow: isNeo ? '2px 2px 0px #000' : 'none',
          }}
        >Retry</button>
      )}
    </div>
  );
};
