import type { CSSProperties } from 'react';

export type ButtonVariant = 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger';
export type ButtonSize = 'sm' | 'md' | 'lg';

const sizeMap: Record<ButtonSize, CSSProperties> = {
  sm: { height: '32px', padding: '0 14px', fontSize: '13px', gap: '6px', borderRadius: '8px' },
  md: { height: '40px', padding: '0 20px', fontSize: '14px', gap: '8px', borderRadius: '10px' },
  lg: { height: '48px', padding: '0 28px', fontSize: '16px', gap: '10px', borderRadius: '12px' },
};

const variantMap: Record<ButtonVariant, { base: CSSProperties; hover: CSSProperties; active: CSSProperties }> = {
  primary: {
    base: { backgroundColor: 'var(--color-primary)', color: '#fff', border: 'none' },
    hover: { backgroundColor: 'var(--color-primary-hover)', transform: 'translateY(-1px)', boxShadow: '0 4px 12px rgba(0,0,0,0.15)' },
    active: { transform: 'translateY(0)', boxShadow: '0 1px 3px rgba(0,0,0,0.1)' },
  },
  secondary: {
    base: { backgroundColor: 'var(--color-secondary)', color: '#fff', border: 'none' },
    hover: { backgroundColor: 'var(--color-secondary-hover)', transform: 'translateY(-1px)' },
    active: { transform: 'translateY(0)' },
  },
  outline: {
    base: { backgroundColor: 'transparent', color: 'var(--color-primary)', border: '1.5px solid var(--color-border)', boxShadow: 'none' },
    hover: { backgroundColor: 'var(--color-primary-light)', borderColor: 'var(--color-primary)' },
    active: { backgroundColor: 'var(--color-primary-light)' },
  },
  ghost: {
    base: { backgroundColor: 'transparent', color: 'var(--color-text-primary)', border: 'none', boxShadow: 'none' },
    hover: { backgroundColor: 'var(--color-light)' },
    active: { backgroundColor: 'var(--color-border-light)' },
  },
  danger: {
    base: { backgroundColor: 'var(--color-error)', color: '#fff', border: 'none' },
    hover: { backgroundColor: 'var(--color-error)', opacity: 0.9, transform: 'translateY(-1px)' },
    active: { transform: 'translateY(0)' },
  },
};

const neoVariantMap: Record<ButtonVariant, { base: CSSProperties; hover: CSSProperties; active: CSSProperties }> = {
  primary: {
    base: { backgroundColor: 'var(--color-primary)', color: '#fff', border: '3px solid #000', borderRadius: '8px', boxShadow: '3px 3px 0px #000' },
    hover: { boxShadow: '6px 6px 0px #000', transform: 'translate(-2px, -2px)' },
    active: { boxShadow: '1px 1px 0px #000', transform: 'translate(1px, 1px)' },
  },
  secondary: {
    base: { backgroundColor: 'var(--color-secondary)', color: '#000', border: '3px solid #000', borderRadius: '8px', boxShadow: '3px 3px 0px #000' },
    hover: { boxShadow: '6px 6px 0px #000', transform: 'translate(-2px, -2px)' },
    active: { boxShadow: '1px 1px 0px #000', transform: 'translate(1px, 1px)' },
  },
  outline: {
    base: { backgroundColor: 'transparent', color: '#000', border: '3px solid #000', borderRadius: '8px', boxShadow: 'none' },
    hover: { boxShadow: '3px 3px 0px #000', transform: 'translate(-1px, -1px)' },
    active: { boxShadow: '1px 1px 0px #000', transform: 'translate(1px, 1px)' },
  },
  ghost: {
    base: { backgroundColor: 'transparent', color: '#000', border: '3px solid transparent', borderRadius: '8px', boxShadow: 'none' },
    hover: { backgroundColor: 'rgba(0,0,0,0.05)' },
    active: { backgroundColor: 'rgba(0,0,0,0.1)' },
  },
  danger: {
    base: { backgroundColor: 'var(--color-error)', color: '#fff', border: '3px solid #000', borderRadius: '8px', boxShadow: '3px 3px 0px #000' },
    hover: { boxShadow: '6px 6px 0px #000', transform: 'translate(-2px, -2px)' },
    active: { boxShadow: '1px 1px 0px #000', transform: 'translate(1px, 1px)' },
  },
};

export function getButtonStyles(variant: ButtonVariant, size: ButtonSize, isNeo: boolean, disabled: boolean, fullWidth?: boolean, isLoading?: boolean) {
  const vm = isNeo ? neoVariantMap[variant] : variantMap[variant];
  const base: CSSProperties = {
    display: 'inline-flex', alignItems: 'center', justifyContent: 'center',
    fontWeight: isNeo ? 700 : 600, fontFamily: 'var(--font-family-body)',
    lineHeight: 1, whiteSpace: 'nowrap', userSelect: 'none', textDecoration: 'none',
    cursor: disabled ? 'not-allowed' : 'pointer',
    opacity: disabled ? 0.45 : isLoading ? 0.85 : 1,
    pointerEvents: disabled ? 'none' : 'auto',
    width: fullWidth ? '100%' : undefined,
    position: 'relative', overflow: 'hidden',
    transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
    ...sizeMap[size],
    ...vm.base,
  };
  return { base, hover: vm.hover, active: vm.active };
}

export const spinnerStyle: CSSProperties = {
  width: 16, height: 16, border: '2px solid rgba(255,255,255,0.3)',
  borderTopColor: '#fff', borderRadius: '50%', animation: 'spin 0.6s linear infinite', flexShrink: 0,
};

export const iconStyle: CSSProperties = { display: 'flex', alignItems: 'center', flexShrink: 0, fontSize: 'inherit', lineHeight: 0 };
