import React, { useEffect, useCallback } from 'react';
import { useTheme } from '../../providers/ThemeProvider';

export interface ModalProps {
  isOpen: boolean;
  onClose: () => void;
  size?: 'sm' | 'md' | 'lg' | 'xl' | 'full';
  children: React.ReactNode;
  closeOnOverlay?: boolean;
  closeOnEscape?: boolean;
}

const sizeMap: Record<string, string> = { sm: '400px', md: '500px', lg: '700px', xl: '900px', full: '95vw' };

const Modal: React.FC<ModalProps> = ({ isOpen, onClose, size = 'md', children, closeOnOverlay = true, closeOnEscape = true }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const modalRef = React.useRef<HTMLDivElement>(null);

  const handleEsc = useCallback((e: KeyboardEvent) => {
    if (closeOnEscape && e.key === 'Escape') onClose();
  }, [closeOnEscape, onClose]);

  useEffect(() => {
    if (isOpen) {
      document.addEventListener('keydown', handleEsc);
      document.body.style.overflow = 'hidden';
      document.body.style.paddingRight = '6px';
    }
    return () => {
      document.removeEventListener('keydown', handleEsc);
      document.body.style.overflow = '';
      document.body.style.paddingRight = '';
    };
  }, [isOpen, handleEsc]);

  useEffect(() => {
    if (isOpen) {
      setTimeout(() => modalRef.current?.focus(), 50);
    }
  }, [isOpen]);

  if (!isOpen) return null;

  return (
    <div style={{
      position: 'fixed', inset: 0, zIndex: 9998,
      display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '20px',
    }} role="dialog" aria-modal="true">
      <div
        onClick={() => closeOnOverlay && onClose()}
        style={{
          position: 'absolute', inset: 0,
          backgroundColor: isNeo ? 'rgba(0,0,0,0.7)' : 'rgba(15,23,42,0.5)',
          backdropFilter: isNeo ? 'blur(2px)' : 'blur(6px)',
        }}
      />
      <div
        ref={modalRef}
        tabIndex={-1}
        style={{
          position: 'relative',
          backgroundColor: 'var(--color-surface,#fff)',
          border: isNeo ? '4px solid #000' : 'none',
          borderRadius: isNeo ? '14px' : '20px',
          boxShadow: isNeo ? '10px 10px 0px #000' : '0 25px 50px -12px rgba(0,0,0,0.3)',
          maxWidth: sizeMap[size], width: '100%', maxHeight: '85vh', overflow: 'auto',
          padding: isNeo ? '20px' : '28px',
          animation: 'modalEnter 0.2s cubic-bezier(0.16, 1, 0.3, 1)',
        }}
      >
        {children}
      </div>
    </div>
  );
};

const ModalHeader: React.FC<{ children: React.ReactNode; onClose?: () => void }> = ({ children, onClose }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{
      paddingBottom: '16px',
      borderBottom: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
      marginBottom: '16px',
      fontWeight: isNeo ? 700 : 600, fontSize: isNeo ? '20px' : '18px',
      fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)',
      display: 'flex', alignItems: 'center', justifyContent: 'space-between',
    }}>
      <div>{children}</div>
      {onClose && (
        <button
          onClick={onClose}
          style={{
            background: 'none', border: 'none', cursor: 'pointer',
            fontSize: '20px', color: 'var(--color-text-secondary)',
            padding: '4px', borderRadius: '4px', display: 'flex',
            transition: 'color 0.15s',
          }}
          onMouseEnter={e => { e.currentTarget.style.color = 'var(--color-text-primary)'; }}
          onMouseLeave={e => { e.currentTarget.style.color = 'var(--color-text-secondary)'; }}
          aria-label="Close modal"
        >
          ✕
        </button>
      )}
    </div>
  );
};

const ModalBody: React.FC<{ children: React.ReactNode }> = ({ children }) => (
  <div style={{ marginBottom: '16px', color: 'var(--color-text-secondary)', fontSize: '14px', lineHeight: '1.6' }}>
    {children}
  </div>
);

const ModalFooter: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  return (
    <div style={{
      paddingTop: '16px',
      borderTop: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
      display: 'flex', justifyContent: 'flex-end', gap: '10px',
    }}>
      {children}
    </div>
  );
};

export { Modal, ModalHeader, ModalBody, ModalFooter };
