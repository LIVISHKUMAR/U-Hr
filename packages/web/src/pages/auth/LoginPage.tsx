import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useTheme, Alert } from '@uhr/design-system';
import { useAuthStore } from '../../store/authStore';
import { authApi } from '../../services/authApi';

export default function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuthStore();
  const { theme } = useTheme();
  const isNeo = theme === 'neobrutalism';
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      const data: any = await authApi.login(username, password);
      const u = data?.user || {};
      login(
        { id: u.id || '', name: u.fullName || u.username || username, username: u.username || username, email: u.email || '', role: (u.role || 'EMPLOYEE').toLowerCase() },
        data?.accessToken, data?.refreshToken
      );
      navigate('/');
    } catch (err: any) {
      setError(err?.response?.data?.message || err?.message || 'Invalid credentials. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div style={{ width: '100%', maxWidth: '420px' }}>
      {/* Title */}
      <div style={{ marginBottom: isNeo ? '32px' : '36px' }}>
        {isNeo && (
          <div style={{ fontSize: '11px', fontWeight: 700, color: '#888', letterSpacing: '0.12em', textTransform: 'uppercase', marginBottom: '6px' }}>
            Security Clearance Level 1
          </div>
        )}
        <h2 style={{
          fontSize: isNeo ? '32px' : '28px',
          fontWeight: isNeo ? 900 : 700,
          color: isNeo ? '#000' : '#0F172A',
          fontFamily: 'var(--font-family-heading)',
          textTransform: isNeo ? 'uppercase' : 'none',
          letterSpacing: isNeo ? '-0.03em' : '-0.02em',
          marginBottom: '4px',
        }}>
          {isNeo ? 'Sign In' : 'Welcome back'}
        </h2>
        <p style={{ fontSize: '14px', color: isNeo ? '#666' : '#64748B', fontWeight: 400 }}>
          {isNeo ? 'Enter your credentials to access the system.' : 'Sign in to your account to continue.'}
        </p>
      </div>

      {/* Error */}
      {error && (
        <div style={{ marginBottom: '20px' }}>
          <Alert variant="error" onClose={() => setError('')}>{error}</Alert>
        </div>
      )}

      {/* Form */}
      <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: isNeo ? '18px' : '20px' }}>
        {/* Employee ID */}
        <div>
          <label style={{
            display: 'block', fontSize: '12px', fontWeight: isNeo ? 700 : 600,
            color: isNeo ? '#000' : '#374151',
            marginBottom: '6px', textTransform: isNeo ? 'uppercase' : 'none',
            letterSpacing: isNeo ? '0.08em' : '0',
          }}>Employee ID</label>
          <div style={{ position: 'relative' }}>
            <span style={{
              position: 'absolute', left: '14px', top: '50%', transform: 'translateY(-50%)',
              color: '#999', display: 'flex', alignItems: 'center',
            }}>
              <svg width="16" height="16" viewBox="0 0 20 20" fill="none"><path d="M16 16v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><circle cx="10" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/></svg>
            </span>
            <input
              type="text" value={username} onChange={e => setUsername(e.target.value)}
              placeholder="admin@uhr" autoComplete="username" required
              style={{
                width: '100%', padding: '12px 14px 12px 42px',
                fontSize: '14px', fontFamily: 'var(--font-family-body)',
                backgroundColor: isNeo ? '#fff' : '#F8FAFC',
                color: isNeo ? '#000' : '#0F172A',
                border: isNeo ? '3px solid #000' : '1.5px solid #E2E8F0',
                borderRadius: isNeo ? '6px' : '12px',
                outline: 'none',
                transition: 'border-color 0.15s ease, box-shadow 0.15s ease',
                boxShadow: isNeo ? '3px 3px 0px #000' : 'none',
              }}
              onFocus={e => { e.currentTarget.style.borderColor = isNeo ? '#FF6B35' : '#2563EB'; if (!isNeo) e.currentTarget.style.boxShadow = '0 0 0 3px rgba(37,99,235,0.1)'; }}
              onBlur={e => { e.currentTarget.style.borderColor = isNeo ? '#000' : '#E2E8F0'; e.currentTarget.style.boxShadow = isNeo ? '3px 3px 0px #000' : 'none'; }}
            />
          </div>
        </div>

        {/* Access Token */}
        <div>
          <label style={{
            display: 'block', fontSize: '12px', fontWeight: isNeo ? 700 : 600,
            color: isNeo ? '#000' : '#374151',
            marginBottom: '6px', textTransform: isNeo ? 'uppercase' : 'none',
            letterSpacing: isNeo ? '0.08em' : '0',
          }}>Access Token</label>
          <div style={{ position: 'relative' }}>
            <span style={{
              position: 'absolute', left: '14px', top: '50%', transform: 'translateY(-50%)',
              color: '#999', display: 'flex', alignItems: 'center',
            }}>
              <svg width="16" height="16" viewBox="0 0 20 20" fill="none"><rect x="3" y="9" width="14" height="9" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M7 9V6a3 3 0 016 0v3" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><circle cx="10" cy="14" r="1" fill="currentColor"/></svg>
            </span>
            <input
              type="password" value={password} onChange={e => setPassword(e.target.value)}
              placeholder="••••••••" autoComplete="current-password" required
              style={{
                width: '100%', padding: '12px 14px 12px 42px',
                fontSize: '14px', fontFamily: 'var(--font-family-body)',
                backgroundColor: isNeo ? '#fff' : '#F8FAFC',
                color: isNeo ? '#000' : '#0F172A',
                border: isNeo ? '3px solid #000' : '1.5px solid #E2E8F0',
                borderRadius: isNeo ? '6px' : '12px',
                outline: 'none',
                transition: 'border-color 0.15s ease, box-shadow 0.15s ease',
                boxShadow: isNeo ? '3px 3px 0px #000' : 'none',
              }}
              onFocus={e => { e.currentTarget.style.borderColor = isNeo ? '#FF6B35' : '#2563EB'; if (!isNeo) e.currentTarget.style.boxShadow = '0 0 0 3px rgba(37,99,235,0.1)'; }}
              onBlur={e => { e.currentTarget.style.borderColor = isNeo ? '#000' : '#E2E8F0'; e.currentTarget.style.boxShadow = isNeo ? '3px 3px 0px #000' : 'none'; }}
            />
          </div>
        </div>

        {/* Remember mode */}
        <label style={{
          display: 'flex', alignItems: 'center', gap: '10px',
          fontSize: isNeo ? '12px' : '13px', color: isNeo ? '#555' : '#64748B',
          cursor: 'pointer', textTransform: isNeo ? 'uppercase' : 'none',
          letterSpacing: isNeo ? '0.06em' : '0',
          fontWeight: isNeo ? 700 : 400,
          marginTop: '-4px',
        }}>
          <input
            type="checkbox"
            style={{
              width: '16px', height: '16px', accentColor: isNeo ? '#FF6B35' : '#2563EB',
              cursor: 'pointer',
            }}
          />
          {isNeo ? 'Remember Mode' : 'Remember me'}
        </label>

        {/* Submit */}
        <button type="submit" disabled={loading} style={{
          width: '100%', padding: isNeo ? '14px 24px' : '13px 24px',
          backgroundColor: isNeo ? '#FF6B35' : '#2563EB',
          color: '#fff', border: isNeo ? '3px solid #000' : 'none',
          borderRadius: isNeo ? '6px' : '12px',
          fontSize: isNeo ? '14px' : '15px',
          fontWeight: isNeo ? 800 : 600,
          fontFamily: 'var(--font-family-body)',
          cursor: loading ? 'not-allowed' : 'pointer',
          opacity: loading ? 0.7 : 1,
          textTransform: isNeo ? 'uppercase' : 'none',
          letterSpacing: isNeo ? '0.08em' : '0',
          boxShadow: isNeo ? '4px 4px 0px #000' : '0 2px 8px rgba(37,99,235,0.3)',
          transition: 'all 0.15s ease',
        }}
          onMouseEnter={e => { if (!loading) { e.currentTarget.style.transform = 'translateY(-1px)'; e.currentTarget.style.boxShadow = isNeo ? '6px 6px 0px #000' : '0 4px 16px rgba(37,99,235,0.4)'; } }}
          onMouseLeave={e => { e.currentTarget.style.transform = 'translateY(0)'; e.currentTarget.style.boxShadow = isNeo ? '4px 4px 0px #000' : '0 2px 8px rgba(37,99,235,0.3)'; }}
        >
          {loading ? 'Authenticating...' : (isNeo ? 'Access Mainframe' : 'Sign in')}
        </button>

        {/* Alternatives */}
        {isNeo && (
          <div style={{ marginTop: '4px' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '12px', marginBottom: '14px' }}>
              <div style={{ flex: 1, height: '1px', backgroundColor: '#E5E7EB' }} />
              <span style={{ fontSize: '11px', fontWeight: 700, color: '#999', letterSpacing: '0.1em', textTransform: 'uppercase' }}>Alternatives</span>
              <div style={{ flex: 1, height: '1px', backgroundColor: '#E5E7EB' }} />
            </div>
            <div style={{ display: 'flex', gap: '10px' }}>
              {[
                { icon: 'G', label: 'Google' },
                { icon: 'MS', label: 'Microsoft' },
              ].map(p => (
                <button key={p.label} type="button" style={{
                  flex: 1, padding: '10px 0', backgroundColor: '#fff',
                  border: '3px solid #000', borderRadius: '6px',
                  fontSize: '13px', fontWeight: 700, color: '#333',
                  cursor: 'pointer', display: 'flex', alignItems: 'center',
                  justifyContent: 'center', gap: '8px',
                  boxShadow: '2px 2px 0px #000',
                  transition: 'all 0.15s ease',
                }}
                  onMouseEnter={e => { e.currentTarget.style.transform = 'translateY(-1px)'; e.currentTarget.style.boxShadow = '3px 3px 0px #000'; }}
                  onMouseLeave={e => { e.currentTarget.style.transform = 'translateY(0)'; e.currentTarget.style.boxShadow = '2px 2px 0px #000'; }}
                >
                  <span style={{ fontWeight: 900, fontSize: '14px' }}>{p.icon}</span>
                  {p.label}
                </button>
              ))}
            </div>
          </div>
        )}

        {!isNeo && (
          <div style={{ display: 'flex', gap: '10px', marginTop: '4px' }}>
            {[
              { icon: (
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92a5.06 5.06 0 01-2.2 3.32v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.1z" fill="#4285F4"/><path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"/><path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z" fill="#FBBC05"/><path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z" fill="#EA4335"/></svg>
              ), label: 'Google' },
              { icon: (
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none"><path d="M11.4 24H0V12.6h11.4V24z" fill="#F25022"/><path d="M24 24H12.6V12.6H24V24z" fill="#7FBA00"/><path d="M11.4 11.4H0V0h11.4v11.4z" fill="#00A4EF"/><path d="M24 11.4H12.6V0H24v11.4z" fill="#FFB900"/></svg>
              ), label: 'Microsoft' },
            ].map(p => (
              <button key={p.label} type="button" style={{
                flex: 1, padding: '10px 0', backgroundColor: '#fff',
                border: '1.5px solid #E2E8F0', borderRadius: '12px',
                fontSize: '13px', fontWeight: 500, color: '#374151',
                cursor: 'pointer', display: 'flex', alignItems: 'center',
                justifyContent: 'center', gap: '8px',
                transition: 'all 0.15s ease',
              }}
                onMouseEnter={e => { e.currentTarget.style.borderColor = '#CBD5E1'; e.currentTarget.style.boxShadow = '0 2px 8px rgba(0,0,0,0.06)'; }}
                onMouseLeave={e => { e.currentTarget.style.borderColor = '#E2E8F0'; e.currentTarget.style.boxShadow = 'none'; }}
              >
                {p.icon}
                {p.label}
              </button>
            ))}
          </div>
        )}
      </form>

      {/* Footer legal */}
      <p style={{
        marginTop: isNeo ? '20px' : '24px',
        fontSize: isNeo ? '10px' : '11px',
        color: isNeo ? '#999' : '#94A3B8',
        lineHeight: 1.5,
        textAlign: 'center',
        textTransform: isNeo ? 'uppercase' : 'none',
        letterSpacing: isNeo ? '0.06em' : '0',
      }}>
        {isNeo
          ? 'By logging in, you agree to our standard operations protocol.'
          : 'By continuing, you agree to our Terms of Service and Privacy Policy.'
        }
      </p>

      {/* Demo credentials (dev only) */}
      {import.meta.env.DEV && (
        <div style={{
          marginTop: '16px', padding: '10px 14px',
          backgroundColor: isNeo ? '#F5F5F5' : '#F1F5F9',
          border: isNeo ? '2px dashed #ccc' : '1px solid #E2E8F0',
          borderRadius: isNeo ? '6px' : '10px',
        }}>
          <div style={{ fontSize: '11px', fontWeight: isNeo ? 700 : 600, color: isNeo ? '#666' : '#64748B', marginBottom: '2px' }}>Demo Credentials</div>
          <code style={{ fontSize: '12px', color: isNeo ? '#333' : '#475569', fontFamily: 'var(--font-family-mono)' }}>admin@uhr / admin123</code>
        </div>
      )}
    </div>
  );
}
