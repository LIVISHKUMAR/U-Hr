import React, { createContext, useContext, useState, useCallback } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

interface Toast {
  id: string;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
  duration?: number;
}

interface ToastContextValue {
  addToast: (toast: Omit<Toast, 'id'>) => void;
  removeToast: (id: string) => void;
}

const ToastContext = createContext<ToastContextValue>({ addToast: () => {}, removeToast: () => {} });
export const useToast = () => useContext(ToastContext);

const iconMap: Record<string, string> = { success: '✓', error: '✕', warning: '⚠', info: 'ℹ' };
const colorMap: Record<string, { bg: string; border: string; icon: string }> = {
  success: { bg: 'var(--color-success-bg)', border: 'var(--color-success)', icon: 'var(--color-success)' },
  error: { bg: 'var(--color-error-bg)', border: 'var(--color-error)', icon: 'var(--color-error)' },
  warning: { bg: 'var(--color-warning-bg)', border: 'var(--color-warning)', icon: 'var(--color-warning)' },
  info: { bg: 'var(--color-info-bg)', border: 'var(--color-info)', icon: 'var(--color-info)' },
};

export const ToastProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [toasts, setToasts] = useState<Toast[]>([]);

  const removeToast = useCallback((id: string) => {
    setToasts(prev => prev.filter(t => t.id !== id));
  }, []);

  const addToast = useCallback((toast: Omit<Toast, 'id'>) => {
    const id = `toast-${Date.now()}-${Math.random().toString(36).slice(2, 6)}`;
    setToasts(prev => [...prev, { ...toast, id }]);
    setTimeout(() => removeToast(id), toast.duration || 4000);
  }, [removeToast]);

  return (
    <ToastContext.Provider value={{ addToast, removeToast }}>
      {children}
      <div style={{ position: 'fixed', top: '20px', right: '20px', zIndex: 9999, display: 'flex', flexDirection: 'column', gap: '8px', pointerEvents: 'none' }}>
        {toasts.map(t => {
          const c = colorMap[t.type];
          return (
            <div
              key={t.id}
              style={{
                display: 'flex', alignItems: 'center', gap: '10px',
                padding: '12px 16px', minWidth: '320px', maxWidth: '400px',
                backgroundColor: c.bg,
                border: isNeo ? `3px solid ${c.border}` : `1px solid ${c.border}`,
                borderRadius: isNeo ? '8px' : '12px',
                boxShadow: isNeo ? '4px 4px 0px #000' : '0 10px 25px rgba(0,0,0,0.1)',
                pointerEvents: 'auto',
                animation: 'toastEnter 0.2s cubic-bezier(0.16, 1, 0.3, 1)',
                fontFamily: 'var(--font-family-body)',
              }}
              role="alert"
            >
              <span style={{ color: c.icon, fontWeight: 700, fontSize: '16px' }}>{iconMap[t.type]}</span>
              <span style={{ flex: 1, fontSize: '14px', color: 'var(--color-text-primary)' }}>{t.message}</span>
              <button
                onClick={() => removeToast(t.id)}
                style={{
                  background: 'none', border: 'none', cursor: 'pointer', fontSize: '16px',
                  color: 'var(--color-text-secondary)', padding: '2px', lineHeight: 1,
                  opacity: 0.5, transition: 'opacity 0.15s',
                }}
                onMouseEnter={e => { e.currentTarget.style.opacity = '1'; }}
                onMouseLeave={e => { e.currentTarget.style.opacity = '0.5'; }}
                aria-label="Dismiss"
              >
                ✕
              </button>
            </div>
          );
        })}
      </div>
    </ToastContext.Provider>
  );
};
