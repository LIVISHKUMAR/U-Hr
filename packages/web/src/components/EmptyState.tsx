import React from 'react';
import { useTheme } from '@uhr/design-system';

interface EmptyStateProps {
  icon?: React.ReactNode;
  title: string;
  description?: string;
  action?: { label: string; onClick: () => void };
}

export const EmptyState: React.FC<EmptyStateProps> = ({ icon, title, description, action }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{
      display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
      padding: '64px 32px', textAlign: 'center',
    }}>
      {icon && (
        <div style={{
          width: 64, height: 64, borderRadius: isNeo ? '8px' : '16px',
          backgroundColor: isNeo ? '#F5F5F5' : 'var(--color-light)',
          border: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
          display: 'flex', alignItems: 'center', justifyContent: 'center',
          marginBottom: '20px', color: 'var(--color-text-secondary)',
          boxShadow: isNeo ? '3px 3px 0px #000' : 'none',
        }}>
          {icon}
        </div>
      )}
      <h3 style={{
        fontSize: '16px', fontWeight: isNeo ? 800 : 600,
        color: 'var(--color-text-primary)', marginBottom: '6px',
        fontFamily: 'var(--font-family-heading)',
        textTransform: isNeo ? 'uppercase' : 'none',
        letterSpacing: isNeo ? '-0.01em' : '0',
      }}>{title}</h3>
      {description && (
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', maxWidth: '360px', lineHeight: 1.5, marginBottom: action ? '20px' : 0 }}>
          {description}
        </p>
      )}
      {action && (
        <button
          onClick={action.onClick}
          style={{
            padding: isNeo ? '10px 20px' : '10px 20px',
            backgroundColor: isNeo ? '#FF6B35' : 'var(--color-primary)',
            color: '#fff', border: isNeo ? '3px solid #000' : 'none',
            borderRadius: isNeo ? '6px' : '10px',
            fontSize: '14px', fontWeight: isNeo ? 800 : 600,
            cursor: 'pointer',
            boxShadow: isNeo ? '3px 3px 0px #000' : '0 2px 8px rgba(37,99,235,0.3)',
            textTransform: isNeo ? 'uppercase' : 'none',
            letterSpacing: isNeo ? '0.04em' : '0',
          }}
        >{action.label}</button>
      )}
    </div>
  );
};
