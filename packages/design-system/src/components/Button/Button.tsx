import React, { useState } from 'react';
import { useTheme } from '../../providers/ThemeProvider';
import { getButtonStyles, spinnerStyle, iconStyle, ButtonVariant, ButtonSize } from './Button.styles';

export interface ButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant;
  size?: ButtonSize;
  isLoading?: boolean;
  leftIcon?: React.ReactNode;
  rightIcon?: React.ReactNode;
  fullWidth?: boolean;
}

export const Button = React.forwardRef<HTMLButtonElement, ButtonProps>(
  ({ variant = 'primary', size = 'md', isLoading = false, leftIcon, rightIcon, fullWidth, style, children, ...props }, ref) => {
    const { theme } = useTheme();
    const isNeo = theme === 'neobrutalism';
    const isDisabled = props.disabled || false;
    const [isHovered, setHovered] = useState(false);
    const [isFocused, setFocused] = useState(false);
    const [isPressed, setPressed] = useState(false);

    const styles = getButtonStyles(variant, size, isNeo, isDisabled, fullWidth, isLoading);
    const combined: React.CSSProperties = {
      ...styles.base,
      ...(isHovered && !isDisabled && !isLoading ? styles.hover : {}),
      ...(isPressed && !isDisabled && !isLoading ? styles.active : {}),
      ...(isFocused ? { outline: 'none', boxShadow: 'var(--color-focus) 0 0 0 2px' } : {}),
      ...style,
    };

    return (
      <button
        ref={ref}
        disabled={isDisabled || isLoading}
        style={combined}
        onMouseEnter={() => setHovered(true)}
        onMouseLeave={() => { setHovered(false); setPressed(false); }}
        onMouseDown={() => setPressed(true)}
        onMouseUp={() => setPressed(false)}
        onFocus={(e) => { setFocused(true); props.onFocus?.(e); }}
        onBlur={(e) => { setFocused(false); props.onBlur?.(e); }}
        aria-busy={isLoading}
        aria-disabled={isDisabled}
        role="button"
        tabIndex={0}
        {...props}
      >
        {isLoading && <span style={spinnerStyle} aria-hidden="true" />}
        {!isLoading && leftIcon && <span style={iconStyle} aria-hidden="true">{leftIcon}</span>}
        {children && <span>{children}</span>}
        {rightIcon && <span style={iconStyle} aria-hidden="true">{rightIcon}</span>}
      </button>
    );
  }
);
Button.displayName = 'Button';
