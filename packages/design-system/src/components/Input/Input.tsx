import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface InputProps extends Omit<React.InputHTMLAttributes<HTMLInputElement>, 'size'> {
  label?: string;
  error?: string;
  helperText?: string;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  size?: 'sm' | 'md' | 'lg';
  variant?: 'default' | 'error' | 'success';
  containerStyle?: React.CSSProperties;
}

const inputSizeMap = {
  sm: { height: '34px', padding: '0 10px', fontSize: '13px' },
  md: { height: '40px', padding: '0 14px', fontSize: '14px' },
  lg: { height: '48px', padding: '0 16px', fontSize: '16px' },
};

export const Input = React.forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, helperText, leftIcon, rightIcon, size = 'md', variant = 'default', style, containerStyle, ...props }, ref) => {
    const { theme } = useTheme();
    const isNeo = theme === 'neobrutalism';
    const hasError = !!error || variant === 'error';
    const isSuccess = variant === 'success';
    const [isFocused, setFocused] = useState(false);
    const [isHovered, setHovered] = useState(false);

    const inputStyle: React.CSSProperties = {
      width: '100%', boxSizing: 'border-box',
      fontFamily: 'var(--font-family-body)',
      backgroundColor: 'var(--color-surface,#fff)',
      color: 'var(--color-text-primary)',
      outline: 'none',
      transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
      ...inputSizeMap[size],
      ...(isNeo
        ? {
            border: hasError ? '3px solid var(--color-error)' : isSuccess ? '3px solid var(--color-success)' : '3px solid #000',
            borderRadius: '8px',
            boxShadow: hasError ? '3px 3px 0px var(--color-error)' : isSuccess ? '3px 3px 0px var(--color-success)' : (isFocused ? '3px 3px 0px var(--color-primary)' : 'none'),
          }
        : {
            border: hasError ? '1.5px solid var(--color-error)' : isSuccess ? '1.5px solid var(--color-success)' : `1.5px solid ${isHovered && !isFocused ? 'var(--color-primary-hover)' : 'var(--color-border)'}`,
            borderRadius: '10px',
            boxShadow: hasError ? '0 0 0 3px rgba(239,68,68,0.12)' : isSuccess ? '0 0 0 3px rgba(16,185,129,0.12)' : (isFocused ? '0 0 0 3px rgba(37,99,235,0.12)' : '0 1px 2px rgba(0,0,0,0.03)'),
          }),
      paddingLeft: leftIcon ? '36px' : (size === 'sm' ? '10px' : '14px'),
      paddingRight: rightIcon ? '36px' : (size === 'sm' ? '10px' : '14px'),
      ...(hasError ? { backgroundColor: isNeo ? '#FFE8EC' : '#FEF2F2' } : {}),
      ...style,
    };

    return (
      <div style={{ display: 'flex', flexDirection: 'column', gap: '6px', ...containerStyle }}>
        {label && (
          <label style={{ fontSize: '13px', fontWeight: 600, color: 'var(--color-text-primary)', fontFamily: 'var(--font-family-body)', letterSpacing: '0.01em' }}>
            {label}
          </label>
        )}
        <div style={{ position: 'relative' }}>
          {leftIcon && (
            <span style={{ position: 'absolute', top: '50%', transform: 'translateY(-50%)', left: '12px', color: 'var(--color-text-secondary)', display: 'flex', pointerEvents: 'none', fontSize: '16px' }}>
              {leftIcon}
            </span>
          )}
          <input
            ref={ref}
            style={inputStyle}
            onFocus={(e) => { setFocused(true); props.onFocus?.(e); }}
            onBlur={(e) => { setFocused(false); props.onBlur?.(e); }}
            onMouseEnter={() => setHovered(true)}
            onMouseLeave={() => setHovered(false)}
            aria-invalid={hasError}
            aria-describedby={error && props.name ? `${props.name}-error` : undefined}
            {...props}
          />
          {rightIcon && (
            <span style={{ position: 'absolute', top: '50%', transform: 'translateY(-50%)', right: '12px', color: 'var(--color-text-secondary)', display: 'flex', pointerEvents: 'auto', fontSize: '16px' }}>
              {rightIcon}
            </span>
          )}
        </div>
        {error && <span style={{ fontSize: '12px', color: 'var(--color-error)', display: 'flex', alignItems: 'center', gap: '4px' }} id={props.name ? `${props.name}-error` : undefined} role="alert">{error}</span>}
        {!error && helperText && <span style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>{helperText}</span>}
      </div>
    );
  }
);
Input.displayName = 'Input';
