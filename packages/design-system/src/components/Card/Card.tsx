import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface CardProps extends React.HTMLAttributes<HTMLDivElement> {
  variant?: 'default' | 'elevated' | 'outlined' | 'flat';
  padding?: 'none' | 'sm' | 'md' | 'lg';
  isInteractive?: boolean;
  accent?: 'top' | 'left' | 'none';
}

const paddingMap = { none: 0, sm: '16px', md: '24px', lg: '32px' };

export const Card: React.FC<CardProps> = ({ variant = 'default', padding = 'md', isInteractive = false, accent = 'none', children, style, ...props }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [isHovered, setHovered] = useState(false);

  const base: React.CSSProperties = {
    backgroundColor: 'var(--color-surface,#fff)',
    padding: isNeo ? (padding === 'none' ? 0 : padding === 'sm' ? '12px' : padding === 'md' ? '20px' : '32px') : paddingMap[padding],
    cursor: isInteractive ? 'pointer' : 'default',
    transition: 'all 0.2s cubic-bezier(0.4, 0, 0.2, 1)',
    position: 'relative',
    overflow: 'hidden',
    ...(isNeo
      ? {
          border: '3px solid #000',
          borderRadius: '10px',
          boxShadow: variant === 'elevated' ? '6px 6px 0px #000' : variant === 'outlined' ? 'none' : '3px 3px 0px #000',
        }
      : {
          border: variant === 'outlined' ? '1px solid var(--color-border)' : variant === 'flat' ? 'none' : '1px solid transparent',
          borderRadius: '14px',
          boxShadow: variant === 'elevated' ? '0 4px 12px rgba(0,0,0,0.06), 0 1px 3px rgba(0,0,0,0.04)' : variant === 'default' ? '0 1px 3px rgba(0,0,0,0.04)' : 'none',
        }),
    ...(isInteractive && isHovered
      ? isNeo
        ? { boxShadow: '8px 8px 0px #000', transform: 'translate(-2px, -2px)' }
        : { boxShadow: '0 8px 24px rgba(0,0,0,0.08), 0 2px 4px rgba(0,0,0,0.04)', transform: 'translateY(-2px)' }
      : {}),
    ...(accent !== 'none'
      ? isNeo
        ? { borderLeft: accent === 'left' ? '6px solid var(--color-primary)' : undefined, borderTop: accent === 'top' ? '6px solid var(--color-primary)' : undefined }
        : { borderLeft: accent === 'left' ? '3px solid var(--color-primary)' : undefined, borderTop: accent === 'top' ? '3px solid var(--color-primary)' : undefined }
      : {}),
    ...style,
  };

  return (
    <div
      style={base}
      onMouseEnter={() => isInteractive && setHovered(true)}
      onMouseLeave={() => isInteractive && setHovered(false)}
      onFocus={() => isInteractive && setHovered(true)}
      onBlur={() => isInteractive && setHovered(false)}
      role={isInteractive ? 'button' : undefined}
      tabIndex={isInteractive ? 0 : undefined}
      aria-pressed={isInteractive ? isHovered : undefined}
      {...props}
    >
      {children}
    </div>
  );
};
