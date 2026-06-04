import type { CSSProperties } from 'react';

export function token(name: string): string {
  return 'var(--' + name + ')';
}

export function cx(...classes: (string | undefined | false | null)[]): string {
  return classes.filter(Boolean).join(' ');
}

const spacingMap: Record<string, string> = {
  '0': '0', 'px': '1px', '0.5': '2px', '1': '4px', '1.5': '6px',
  '2': '8px', '2.5': '10px', '3': '12px', '3.5': '14px', '4': '16px',
  '5': '20px', '6': '24px', '7': '28px', '8': '32px', '9': '36px',
  '10': '40px', '11': '44px', '12': '48px', '14': '56px', '16': '64px',
  '20': '80px', '24': '96px', '28': '112px', '32': '128px',
};

export function spacing(value: number | string): string {
  return spacingMap[String(value)] ?? (typeof value === 'number' ? `${value * 4}px` : value);
}

export function transition(properties: string[] = ['all'], duration = 'var(--transition-duration)', easing = 'var(--transition-ease)'): string {
  return properties.map(p => `${p} ${duration} ${easing}`).join(', ');
}

export function focusRing(color = 'var(--color-focus, var(--color-primary))', width = '0 0 0 2px', offset = '0 0 0 4px'): CSSProperties {
  return { outline: 'none', boxShadow: `${color} ${width}` };
}

export function srOnly(): CSSProperties {
  return { position: 'absolute', width: '1px', height: '1px', padding: 0, margin: '-1px', overflow: 'hidden', clip: 'rect(0,0,0,0)', whiteSpace: 'nowrap', border: 0 };
}

export function truncate(width?: string): CSSProperties {
  return { overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', width: width || '100%' };
}

export type ElevationLevel = 0 | 1 | 2 | 3 | 4;
export function getElevation(level: ElevationLevel, isNeo: boolean): CSSProperties {
  const neo: Record<number, string> = {
    0: 'none', 1: '2px 2px 0px #000000', 2: '4px 4px 0px #000000',
    3: '6px 6px 0px #000000', 4: '8px 8px 0px #000000',
  };
  const min: Record<number, string> = {
    0: 'none',
    1: '0 1px 2px rgba(0,0,0,0.04)',
    2: '0 4px 6px -1px rgba(0,0,0,0.06), 0 2px 4px -1px rgba(0,0,0,0.03)',
    3: '0 10px 15px -3px rgba(0,0,0,0.08), 0 4px 6px -2px rgba(0,0,0,0.04)',
    4: '0 25px 50px -12px rgba(0,0,0,0.15)',
  };
  return { boxShadow: isNeo ? neo[level] : min[level] };
}

export function getBorder(isNeo: boolean, options?: { width?: string; color?: string; radius?: string }): CSSProperties {
  const bw = options?.width || (isNeo ? '3px' : '1px');
  const bc = options?.color || (isNeo ? '#000000' : 'var(--color-border)');
  const br = options?.radius || (isNeo ? '8px' : '12px');
  return { border: `${bw} solid ${bc}`, borderRadius: br };
}

export function textStyle(level: 'xs' | 'sm' | 'base' | 'lg' | 'xl' | '2xl' | '3xl' | '4xl' | '5xl' | '6xl', isNeo: boolean): CSSProperties {
  const neo: Record<string, CSSProperties> = {
    xs: { fontSize: '12px', lineHeight: 1.5, fontWeight: 400 },
    sm: { fontSize: '14px', lineHeight: 1.5, fontWeight: 400 },
    base: { fontSize: '16px', lineHeight: 1.5, fontWeight: 400 },
    lg: { fontSize: '18px', lineHeight: 1.4, fontWeight: 500 },
    xl: { fontSize: '20px', lineHeight: 1.3, fontWeight: 600 },
    '2xl': { fontSize: '24px', lineHeight: 1.25, fontWeight: 700 },
    '3xl': { fontSize: '30px', lineHeight: 1.2, fontWeight: 800 },
    '4xl': { fontSize: '36px', lineHeight: 1.15, fontWeight: 800 },
    '5xl': { fontSize: '48px', lineHeight: 1.1, fontWeight: 900 },
    '6xl': { fontSize: '60px', lineHeight: 1, fontWeight: 900 },
  };
  const min: Record<string, CSSProperties> = {
    xs: { fontSize: '11px', lineHeight: 1.5, fontWeight: 400 },
    sm: { fontSize: '12px', lineHeight: 1.5, fontWeight: 400 },
    base: { fontSize: '14px', lineHeight: 1.5, fontWeight: 400 },
    lg: { fontSize: '16px', lineHeight: 1.4, fontWeight: 500 },
    xl: { fontSize: '18px', lineHeight: 1.3, fontWeight: 600 },
    '2xl': { fontSize: '20px', lineHeight: 1.25, fontWeight: 600 },
    '3xl': { fontSize: '24px', lineHeight: 1.2, fontWeight: 700 },
    '4xl': { fontSize: '28px', lineHeight: 1.15, fontWeight: 700 },
    '5xl': { fontSize: '32px', lineHeight: 1.1, fontWeight: 700 },
    '6xl': { fontSize: '36px', lineHeight: 1, fontWeight: 700 },
  };
  return isNeo ? neo[level] : min[level];
}

export function flex(css: CSSProperties = {}): CSSProperties {
  return { display: 'flex', ...css };
}

export function grid(css: CSSProperties = {}): CSSProperties {
  return { display: 'grid', ...css };
}

export function media(query: string, rules: CSSProperties): string {
  return `@media ${query} { ${Object.entries(rules).map(([k, v]) => `${k.replace(/([A-Z])/g, '-$1').toLowerCase()}: ${v};`).join('')} }`;
}

export function skeleton(width = '100%', height = '16px'): CSSProperties {
  return {
    width, height, borderRadius: '6px',
    background: 'linear-gradient(90deg, var(--color-skeleton, #E2E8F0) 25%, var(--color-light, #F1F5F9) 50%, var(--color-skeleton, #E2E8F0) 75%)',
    backgroundSize: '200% 100%',
    animation: 'skeleton 1.5s ease-in-out infinite',
  };
}
