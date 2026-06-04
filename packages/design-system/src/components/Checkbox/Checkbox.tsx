import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface CheckboxProps {
  checked: boolean;
  onChange: (e: boolean) => void;
  label?: string;
  disabled?: boolean;
  id?: string;
  indeterminate?: boolean;
}

export const Checkbox: React.FC<CheckboxProps> = ({ checked, onChange, label, disabled = false, id, indeterminate = false }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const uid = id || `cb-${Math.random().toString(36).slice(2, 8)}`;

  return (
    <label htmlFor={uid} style={{
      display: 'inline-flex', alignItems: 'center', gap: '10px',
      fontFamily: 'var(--font-family-body)', fontSize: '14px',
      color: 'var(--color-text-primary)',
      cursor: disabled ? 'not-allowed' : 'pointer',
      opacity: disabled ? 0.5 : 1,
    }}>
      <input
        id={uid}
        type="checkbox"
        checked={checked}
        onChange={(e) => !disabled && onChange(e.target.checked)}
        disabled={disabled}
        style={{ position: 'absolute', width: '1px', height: '1px', overflow: 'hidden', clip: 'rect(0,0,0,0)', border: 0 }}
        aria-checked={indeterminate ? 'mixed' : checked}
        aria-disabled={disabled}
      />
      <div
        style={{
          width: 20, height: 20, display: 'flex', alignItems: 'center', justifyContent: 'center',
          backgroundColor: checked || indeterminate ? 'var(--color-primary)' : 'transparent',
          cursor: disabled ? 'not-allowed' : 'pointer',
          transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
          position: 'relative',
          flexShrink: 0,
          ...(isNeo
            ? { border: '3px solid #000', borderRadius: '4px' }
            : { border: `2px solid ${checked || indeterminate ? 'var(--color-primary)' : 'var(--color-border)'}`, borderRadius: '6px' }),
          ...(checked && !isNeo ? { boxShadow: '0 0 0 2px rgba(37,99,235,0.2)' } : {}),
        }}
        onClick={() => !disabled && onChange(!checked)}
        aria-hidden="true"
      >
        {indeterminate ? (
          <span style={{ width: 10, height: 2, backgroundColor: '#fff', borderRadius: 1 }} />
        ) : checked ? (
          <span style={{ color: '#fff', fontSize: '13px', fontWeight: 700, lineHeight: 1 }}>✓</span>
        ) : null}
      </div>
      {label && <span>{label}</span>}
    </label>
  );
};
