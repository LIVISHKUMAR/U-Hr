import React, { useState, useRef, useEffect } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface DropdownItem {
  key: string;
  label: string;
  icon?: React.ReactNode;
  onClick?: () => void;
  danger?: boolean;
  divider?: boolean;
}

export interface DropdownProps {
  trigger: React.ReactNode;
  items: DropdownItem[];
  align?: 'left' | 'right';
  width?: number;
}

export const Dropdown: React.FC<DropdownProps> = ({ trigger, items, align = 'left', width }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [open, setOpen] = useState(false);
  const ref = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const handleClickOutside = (e: MouseEvent) => {
      if (ref.current && !ref.current.contains(e.target as Node)) setOpen(false);
    };
    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  useEffect(() => {
    const handleEsc = (e: KeyboardEvent) => { if (e.key === 'Escape') setOpen(false); };
    if (open) document.addEventListener('keydown', handleEsc);
    return () => document.removeEventListener('keydown', handleEsc);
  }, [open]);

  return (
    <div ref={ref} style={{ position: 'relative', display: 'inline-block' }}>
      <div
        onClick={() => setOpen(!open)}
        onKeyDown={(e) => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); setOpen(!open); } }}
        role="button"
        tabIndex={0}
        aria-haspopup="true"
        aria-expanded={open}
      >
        {trigger}
      </div>
      {open && (
        <div
          style={{
            position: 'absolute', top: '100%', marginTop: '6px',
            minWidth: width || '200px', backgroundColor: 'var(--color-surface,#fff)',
            padding: '6px', zIndex: 50,
            border: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
            borderRadius: isNeo ? '10px' : '12px',
            boxShadow: isNeo ? '4px 4px 0px #000' : '0 10px 25px rgba(0,0,0,0.1)',
            animation: 'dropdownEnter 0.12s cubic-bezier(0.16, 1, 0.3, 1)',
            [align]: 0,
          }}
          role="menu"
        >
          {items.map(item =>
            item.divider ? (
              <hr key={item.key} style={{ border: 'none', borderTop: isNeo ? '2px solid #000' : '1px solid var(--color-border)', margin: '4px 0' }} />
            ) : (
              <div
                key={item.key}
                onClick={() => { item.onClick?.(); setOpen(false); }}
                style={{
                  display: 'flex', alignItems: 'center', gap: '10px',
                  padding: '8px 12px', borderRadius: '8px', cursor: 'pointer',
                  fontSize: '14px', fontFamily: 'var(--font-family-body)',
                  color: item.danger ? 'var(--color-error)' : 'var(--color-text-primary)',
                  fontWeight: item.danger ? 500 : 400,
                  transition: 'all 0.1s ease', border: 'none', background: 'none',
                  width: '100%', textAlign: 'left', boxSizing: 'border-box',
                }}
                role="menuitem"
                onMouseEnter={e => { e.currentTarget.style.backgroundColor = isNeo ? 'var(--color-light)' : '#F1F5F9'; }}
                onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent'; }}
              >
                {item.icon && <span style={{ display: 'flex', width: '18px', flexShrink: 0 }}>{item.icon}</span>}
                {item.label}
              </div>
            )
          )}
        </div>
      )}
    </div>
  );
};
