import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface TextareaProps extends React.TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string;
  error?: string;
  helperText?: string;
}

export const Textarea = React.forwardRef<HTMLTextAreaElement, TextareaProps>(
  ({ label, error, helperText, style, ...props }, ref) => {
    const { theme } = useTheme();
    const isNeo = theme === 'neobrutalism';
    const hasError = !!error;
    const [isFocused, setFocused] = useState(false);
    const [isHovered, setHovered] = useState(false);

    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
        {label && <label style={{ fontSize: '13px', fontWeight: 600, color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-body)' }}>{label}</label>}
        <textarea
          ref={ref}
          style={{
            width: '100%', minHeight: '90px', padding: '10px 14px',
            fontFamily: 'var(--font-family-body)', fontSize: '14px', lineHeight: '1.5',
            backgroundColor: 'var(--color-surface,#fff)', color: 'var(--color-text-primary)',
            outline: 'none', resize: 'vertical',
            transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
            ...(isNeo
              ? {
                  border: hasError ? '3px solid var(--color-error)' : '3px solid #000',
                  borderRadius: '8px',
                  boxShadow: hasError ? '3px 3px 0px var(--color-error)' : (isFocused ? '3px 3px 0px var(--color-primary)' : 'none'),
                }
              : {
                  border: `1.5px solid ${isHovered && !isFocused ? 'var(--color-primary-hover)' : hasError ? 'var(--color-error)' : 'var(--color-border)'}`,
                  borderRadius: '10px',
                  boxShadow: hasError ? '0 0 0 3px rgba(239,68,68,0.12)' : (isFocused ? '0 0 0 3px rgba(37,99,235,0.12)' : '0 1px 2px rgba(0,0,0,0.03)'),
                }),
            ...style,
          }}
          onFocus={(e) => { setFocused(true); props.onFocus?.(e); }}
          onBlur={(e) => { setFocused(false); props.onBlur?.(e); }}
          onMouseEnter={() => setHovered(true)}
          onMouseLeave={() => setHovered(false)}
          aria-invalid={hasError}
          {...props}
        />
        {error && <span style={{ fontSize: '12px', color: 'var(--color-error)' }} role="alert">{error}</span>}
        {!error && helperText && <span style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>{helperText}</span>}
      </div>
    );
  }
);
Textarea.displayName = 'Textarea';
