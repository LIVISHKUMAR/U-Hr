import React from 'react';
import { useTheme } from '@uhr/design-system';

const dotPatternSvg = `url("data:image/svg+xml,%3Csvg width='20' height='20' viewBox='0 0 20 20' xmlns='http://www.w3.org/2000/svg'%3E%3Ccircle cx='2' cy='2' r='1.5' fill='rgba(0,0,0,0.08)'/%3E%3C/svg%3E")`;

export default function AuthLayout({ children }: { children: React.ReactNode }) {
  const { theme, toggleTheme } = useTheme();
  const isNeo = theme === 'neobrutalism';

  return (
    <div style={{
      minHeight: '100vh', width: '100%',
      display: 'flex', flexDirection: 'row',
      backgroundColor: isNeo ? '#FFF8E7' : '#F8FAFC',
      overflow: 'hidden',
    }}>
      {/* ── LEFT PANEL ── */}
      <div style={{
        flex: '0 0 52%', maxWidth: '52%', minHeight: '100vh',
        position: 'relative', overflow: 'hidden',
        display: 'flex', flexDirection: 'column', justifyContent: 'space-between',
        backgroundColor: isNeo ? '#FF6B35' : '#0F172A',
        backgroundImage: isNeo ? dotPatternSvg : 'none',
        padding: isNeo ? '40px 48px 40px' : '48px 56px 48px',
      }}>
        {/* Theme toggle */}
        <div style={{ position: 'fixed', top: '20px', right: '20px', zIndex: 1000 }}>
          <button
            onClick={toggleTheme}
            style={{
              padding: '8px 16px',
              backgroundColor: isNeo ? '#000' : '#1E293B',
              color: '#fff',
              border: isNeo ? '3px solid #000' : '1px solid #334155',
              borderRadius: isNeo ? '6px' : '100px',
              cursor: 'pointer', fontSize: '13px', fontWeight: 700,
              fontFamily: 'var(--font-family-body)',
              boxShadow: isNeo ? '3px 3px 0px #000' : '0 2px 8px rgba(0,0,0,0.3)',
              transition: 'all 0.15s ease',
              display: 'flex', alignItems: 'center', gap: '6px',
            }}
            onMouseEnter={e => { e.currentTarget.style.transform = 'translateY(-1px)'; e.currentTarget.style.boxShadow = isNeo ? '5px 5px 0px #000' : '0 4px 12px rgba(0,0,0,0.3)'; }}
            onMouseLeave={e => { e.currentTarget.style.transform = 'translateY(0)'; e.currentTarget.style.boxShadow = isNeo ? '3px 3px 0px #000' : '0 2px 8px rgba(0,0,0,0.3)'; }}
          >
            {isNeo ? '◇ NEO' : '◆ MIN'}
          </button>
        </div>

        {/* Logo */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: isNeo ? '48px' : '56px' }}>
          <div style={{
            width: 36, height: 36, borderRadius: isNeo ? '4px' : '10px',
            backgroundColor: isNeo ? '#000' : '#2563EB',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            color: '#fff', fontWeight: 800, fontSize: '18px',
            border: isNeo ? '2px solid #000' : 'none',
            boxShadow: isNeo ? '2px 2px 0px #000' : 'none',
          }}>U</div>
          <span style={{
            fontSize: '18px', fontWeight: isNeo ? 800 : 700,
            color: '#fff', fontFamily: 'var(--font-family-heading)',
            letterSpacing: isNeo ? '-0.01em' : '-0.02em',
          }}>U Hr</span>
        </div>

        {/* Headline */}
        <div style={{ marginBottom: 'auto' }}>
          <h1 style={{
            fontSize: isNeo ? '44px' : '42px',
            fontWeight: isNeo ? 900 : 800,
            color: '#fff', fontFamily: 'var(--font-family-heading)',
            lineHeight: isNeo ? 1.05 : 1.1,
            letterSpacing: isNeo ? '-0.03em' : '-0.02em',
            textTransform: isNeo ? 'uppercase' : 'none',
            marginBottom: '20px',
            maxWidth: '520px',
          }}>
            {isNeo
              ? <>The Future Of<br/>Workforce<br/>Management.</>
              : <>Enterprise-grade<br/>HR infrastructure<br/>for modern teams.</>
            }
          </h1>
          <p style={{
            fontSize: isNeo ? '14px' : '15px',
            lineHeight: 1.6,
            color: isNeo ? 'rgba(0,0,0,0.7)' : 'rgba(255,255,255,0.65)',
            maxWidth: '440px',
            fontWeight: isNeo ? 400 : 400,
          }}>
            {isNeo
              ? <>No fluff. No gradients. Just high-speed<br/>structural integrity for your modern<br/>workforce.</>
              : <>Unified HR infrastructure that scales with your organization. Payroll, attendance, recruitment, and compliance — one platform.</>
            }
          </p>
        </div>

        {/* Stats */}
        <div style={{
          display: 'flex', gap: isNeo ? '12px' : '20px',
          marginTop: '48px',
        }}>
          {[
            { value: '12k+', label: isNeo ? 'ACTIVE NODES MANAGED' : 'Active employees managed' },
            { value: '99.9%', label: isNeo ? 'GLOBAL UPTIME LOCK' : 'Global uptime SLA' },
          ].map(s => (
            <div key={s.value} style={{
              backgroundColor: isNeo ? '#fff' : 'rgba(255,255,255,0.08)',
              backdropFilter: isNeo ? 'none' : 'blur(8px)',
              border: isNeo ? '3px solid #000' : '1px solid rgba(255,255,255,0.12)',
              borderRadius: isNeo ? '6px' : '14px',
              padding: isNeo ? '14px 18px' : '16px 24px',
              flex: 1,
              boxShadow: isNeo ? '3px 3px 0px #000' : '0 4px 12px rgba(0,0,0,0.15)',
            }}>
              <div style={{
                fontSize: isNeo ? '28px' : '28px',
                fontWeight: isNeo ? 900 : 700,
                color: isNeo ? '#000' : '#fff',
                fontFamily: 'var(--font-family-heading)',
                lineHeight: 1, marginBottom: '4px',
              }}>{s.value}</div>
              <div style={{
                fontSize: isNeo ? '10px' : '11px',
                fontWeight: isNeo ? 700 : 500,
                color: isNeo ? 'rgba(0,0,0,0.5)' : 'rgba(255,255,255,0.5)',
                textTransform: 'uppercase',
                letterSpacing: '0.06em',
              }}>{s.label}</div>
            </div>
          ))}
        </div>

        {/* Decorative rotating square for neo */}
        {isNeo && (
          <div style={{
            position: 'absolute', top: '60px', right: '60px',
            width: '60px', height: '60px',
            backgroundColor: '#FFE66D',
            border: '3px solid #000',
            transform: 'rotate(15deg)',
            boxShadow: '3px 3px 0px #000',
          }} />
        )}
      </div>

      {/* ── RIGHT PANEL ── */}
      <div style={{
        flex: '1 1 48%', maxWidth: '48%', minHeight: '100vh',
        display: 'flex', alignItems: 'center', justifyContent: 'center',
        backgroundColor: isNeo ? '#FAFAFA' : '#FFFFFF',
        position: 'relative',
        padding: '40px',
      }}>
        {children}
      </div>
    </div>
  );
}
