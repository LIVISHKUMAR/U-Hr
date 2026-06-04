import React from 'react';
import { useTheme } from '../../providers/ThemeProvider';

interface TableContextValue { variant: string; isHoverable: boolean; isNeo: boolean; }
const TableContext = React.createContext<TableContextValue>({ variant: 'default', isHoverable: true, isNeo: false });

export const Table: React.FC<{ variant?: 'default' | 'striped' | 'bordered'; isHoverable?: boolean; children: React.ReactNode; style?: React.CSSProperties }> = ({ variant = 'default', isHoverable = true, children, style }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <TableContext.Provider value={{ variant, isHoverable, isNeo }}>
      <div style={{ overflowX: 'auto', border: isNeo ? '3px solid #000' : '1px solid var(--color-border)', borderRadius: isNeo ? '10px' : '14px', ...style }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontFamily: 'var(--font-family-body)' }}>{children}</table>
      </div>
    </TableContext.Provider>
  );
};

export const Thead: React.FC<{ children: React.ReactNode; style?: React.CSSProperties }> = ({ children, style }) => {
  const { isNeo } = React.useContext(TableContext);
  return (
    <thead style={{ backgroundColor: isNeo ? '#1A1A2E' : '#F8FAFC', ...style }}>
      {children}
    </thead>
  );
};

export const Tbody: React.FC<{ children: React.ReactNode }> = ({ children }) => <tbody>{children}</tbody>;

export const Tr: React.FC<{ children: React.ReactNode; isStriped?: boolean; isSelected?: boolean; onClick?: React.MouseEventHandler<HTMLTableRowElement>; style?: React.CSSProperties }> = ({ children, isStriped, isSelected, onClick, style }) => {
  const { variant, isHoverable, isNeo } = React.useContext(TableContext);
  return (
    <tr
      onClick={onClick}
      style={{
        backgroundColor: isSelected ? 'var(--color-primary-light)' : isStriped ? 'var(--color-light)' : 'transparent',
        borderBottom: `1px solid ${isNeo ? '#000' : 'var(--color-border)'}`,
        borderLeft: isSelected && !isNeo ? '3px solid var(--color-primary)' : 'none',
        transition: 'background-color 0.1s ease',
        cursor: onClick ? 'pointer' : undefined,
        ...style,
      }}
      onMouseEnter={isHoverable ? e => { if (!isSelected) e.currentTarget.style.backgroundColor = '#F1F5F9'; } : undefined}
      onMouseLeave={isHoverable ? e => { e.currentTarget.style.backgroundColor = isSelected ? 'var(--color-primary-light)' : isStriped ? 'var(--color-light)' : 'transparent'; } : undefined}
    >
      {children}
    </tr>
  );
};

export const Th: React.FC<{ children: React.ReactNode; style?: React.CSSProperties }> = ({ children, style }) => (
  <th style={{ padding: '12px 16px', textAlign: 'left', fontSize: '12px', fontWeight: 600, color: '#fff', letterSpacing: '0.03em', textTransform: 'uppercase', whiteSpace: 'nowrap', ...style }}>
    {children}
  </th>
);

export const Td: React.FC<{ children: React.ReactNode; style?: React.CSSProperties }> = ({ children, style }) => (
  <td style={{ padding: '12px 16px', fontSize: '14px', color: 'var(--color-text-primary)', verticalAlign: 'middle', ...style }}>
    {children}
  </td>
);
