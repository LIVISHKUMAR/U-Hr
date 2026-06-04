import React, { useState, Children, isValidElement, useCallback } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

interface TabsContextValue {
  activeTab: string;
  setActiveTab: (id: string) => void;
  isNeo: boolean;
}

const TabsContext = React.createContext<TabsContextValue>({ activeTab: '', setActiveTab: () => {}, isNeo: false });

export const Tabs: React.FC<{ defaultTab: string; children: React.ReactNode }> = ({ defaultTab, children }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [activeTab, setActiveTab] = useState(defaultTab);

  return (
    <TabsContext.Provider value={{ activeTab, setActiveTab, isNeo }}>
      <div>{children}</div>
    </TabsContext.Provider>
  );
};

export const TabList: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { isNeo } = React.useContext(TabsContext);
  return (
    <div role="tablist" style={{
      display: 'flex', gap: '4px', borderBottom: isNeo ? '3px solid #000' : '1px solid var(--color-border)', marginBottom: '20px', overflowX: 'auto',
    }}>
      {children}
    </div>
  );
};

export const Tab: React.FC<{ id: string; children: React.ReactNode; badge?: number | string }> = ({ id, children, badge }) => {
  const { activeTab, setActiveTab, isNeo } = React.useContext(TabsContext);
  const isActive = activeTab === id;

  return (
    <button
      role="tab"
      aria-selected={isActive}
      onClick={() => setActiveTab(id)}
      style={{
        padding: isNeo ? '10px 20px' : '8px 16px',
        cursor: 'pointer', fontSize: isNeo ? '14px' : '13px',
        fontWeight: isActive ? (isNeo ? 700 : 600) : 400,
        color: isActive ? (isNeo ? '#000' : 'var(--color-primary)') : 'var(--color-text-secondary)',
        backgroundColor: 'transparent',
        border: 'none',
        borderBottom: isActive ? (isNeo ? '3px solid #000' : '2px solid var(--color-primary)') : '3px solid transparent',
        marginBottom: isActive && isNeo ? '0' : '-1px',
        transition: 'all 0.15s cubic-bezier(0.4, 0, 0.2, 1)',
        whiteSpace: 'nowrap', display: 'flex', alignItems: 'center', gap: '6px',
        fontFamily: 'var(--font-family-body)',
      }}
      onMouseEnter={e => { if (!isActive) e.currentTarget.style.color = isNeo ? '#000' : 'var(--color-text-primary)'; }}
      onMouseLeave={e => { if (!isActive) e.currentTarget.style.color = 'var(--color-text-secondary)'; }}
    >
      {children}
      {badge !== undefined && (
        <span style={{
          padding: '0 6px', borderRadius: '100px', fontSize: '11px', fontWeight: 600,
          backgroundColor: isActive ? 'var(--color-primary)' : 'var(--color-light)',
          color: isActive ? '#fff' : 'var(--color-text-secondary)',
          lineHeight: '18px',
        }}>
          {badge}
        </span>
      )}
    </button>
  );
};

export const TabPanel: React.FC<{ id: string; children: React.ReactNode }> = ({ id, children }) => {
  const { activeTab } = React.useContext(TabsContext);
  if (activeTab !== id) return null;
  return <div role="tabpanel" style={{ animation: 'fadeIn 0.2s ease' }}>{children}</div>;
};
