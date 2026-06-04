import React, { useState, useRef } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface TooltipProps {
  content: string;
  children: React.ReactNode;
  position?: 'top' | 'bottom' | 'left' | 'right';
  delay?: number;
}

export const Tooltip: React.FC<TooltipProps> = ({ content, children, position = 'top', delay = 300 }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [visible, setVisible] = useState(false);
  const timerRef = useRef<ReturnType<typeof setTimeout>>();

  const posStyles: Record<string, React.CSSProperties> = {
    top: { bottom: '100%', left: '50%', transform: 'translateX(-50%)', marginBottom: '6px' },
    bottom: { top: '100%', left: '50%', transform: 'translateX(-50%)', marginTop: '6px' },
    left: { right: '100%', top: '50%', transform: 'translateY(-50%)', marginRight: '6px' },
    right: { left: '100%', top: '50%', transform: 'translateY(-50%)', marginLeft: '6px' },
  };

  return (
    <div
      style={{ position: 'relative', display: 'inline-flex' }}
      onMouseEnter={() => { timerRef.current = setTimeout(() => setVisible(true), delay); }}
      onMouseLeave={() => { clearTimeout(timerRef.current); setVisible(false); }}
      onFocus={() => setVisible(true)}
      onBlur={() => setVisible(false)}
    >
      {children}
      {visible && (
        <div
          style={{
            position: 'absolute', zIndex: 9999,
            padding: '6px 10px', fontSize: '12px', lineHeight: '1.4',
            backgroundColor: isNeo ? '#1A1A2E' : '#0F172A',
            color: '#fff', borderRadius: isNeo ? '6px' : '8px',
            border: isNeo ? '2px solid #000' : 'none',
            boxShadow: isNeo ? '2px 2px 0px #000' : '0 4px 10px rgba(0,0,0,0.2)',
            whiteSpace: 'nowrap', fontFamily: 'var(--font-family-body)',
            fontWeight: 500, pointerEvents: 'none',
            animation: 'tooltipEnter 0.12s cubic-bezier(0.16, 1, 0.3, 1)',
            ...posStyles[position],
          }}
          role="tooltip"
        >
          {content}
        </div>
      )}
    </div>
  );
};
