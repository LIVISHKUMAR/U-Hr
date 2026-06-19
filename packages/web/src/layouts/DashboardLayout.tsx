import React, { useState } from 'react';
import { Outlet, useNavigate, useLocation } from 'react-router-dom';
import { useTheme, Navigation, NavItem, NavGroup, NavDivider, Avatar } from '@uhr/design-system';
import { useAuthStore } from '../store/authStore';
import { useTranslation } from 'react-i18next';

const icons = {
  dashboard: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><rect x="2" y="2" width="7" height="7" rx="1.5" stroke="currentColor" strokeWidth="1.5"/><rect x="11" y="2" width="7" height="7" rx="1.5" stroke="currentColor" strokeWidth="1.5"/><rect x="2" y="11" width="7" height="7" rx="1.5" stroke="currentColor" strokeWidth="1.5"/><rect x="11" y="11" width="7" height="7" rx="1.5" stroke="currentColor" strokeWidth="1.5"/></svg>,
  employees: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><circle cx="7" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M1 18v-2a4 4 0 014-4h4a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><circle cx="14" cy="6" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M19 18v-2a4 4 0 00-3-3.87" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
  attendance: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><rect x="2" y="3" width="16" height="15" rx="2" stroke="currentColor" strokeWidth="1.5"/><path d="M2 7h16" stroke="currentColor" strokeWidth="1.5"/><path d="M6 1v4M14 1v4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/><path d="M6 11l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>,
  leave: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M16 2H4a2 2 0 00-2 2v12a2 2 0 002 2h12a2 2 0 002-2V4a2 2 0 00-2-2z" stroke="currentColor" strokeWidth="1.5"/><path d="M8 7v6M12 7v6M6 10h8" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
  payroll: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="8" stroke="currentColor" strokeWidth="1.5"/><path d="M6 10h8M10 6v8" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
  profile: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="7" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M3 18v-2a4 4 0 014-4h6a4 4 0 014 4v2" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
  payslips: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M4 4h12v12H4V4z" stroke="currentColor" strokeWidth="1.5"/><path d="M4 8h12M4 12h12" stroke="currentColor" strokeWidth="1.5"/><circle cx="10" cy="14" r="1" fill="currentColor"/></svg>,
  approvals: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M4 4h12v12H4V4z" stroke="currentColor" strokeWidth="1.5" rx="2"/><path d="M7 10l2 2 4-4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>,
  recruitment: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M10 2l3 6 6 1-4.5 4.5L15.5 18 10 15 4.5 18l1.5-5.5L2 9l6-1 2-6z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/></svg>,
  onboarding: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M10 3v14M3 10h14" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
  performance: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M2 18L7 9l4 4 5-9" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>,
  training: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M10 3l-7 4 7 4 7-4-7-4z" stroke="currentColor" strokeWidth="1.5"/><path d="M3 11v3l7 4 7-4v-3" stroke="currentColor" strokeWidth="1.5"/></svg>,
  benefits: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M10 1l3 6 6 1-4.5 4.5L15.5 18 10 15 4.5 18l1.5-5.5L2 9l6-1 2-6z" stroke="currentColor" strokeWidth="1.5" strokeLinejoin="round"/></svg>,
  compliance: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M10 2v16M2 10h16" stroke="currentColor" strokeWidth="1.5"/><circle cx="10" cy="10" r="8" stroke="currentColor" strokeWidth="1.5"/></svg>,
  separation: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><path d="M15 5l-6 6m0 0l-4-4m4 4l4 4" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>,
  analytics: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><rect x="2" y="12" width="4" height="6" rx="1" stroke="currentColor" strokeWidth="1.5"/><rect x="8" y="7" width="4" height="11" rx="1" stroke="currentColor" strokeWidth="1.5"/><rect x="14" y="2" width="4" height="16" rx="1" stroke="currentColor" strokeWidth="1.5"/></svg>,
  org: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><rect x="4" y="2" width="12" height="4" rx="1.5" stroke="currentColor" strokeWidth="1.5"/><rect x="2" y="14" width="6" height="4" rx="1" stroke="currentColor" strokeWidth="1.5"/><rect x="12" y="14" width="6" height="4" rx="1" stroke="currentColor" strokeWidth="1.5"/><path d="M7 6v4H5v4M13 6v4h2v4" stroke="currentColor" strokeWidth="1.5"/><path d="M10 6v3" stroke="currentColor" strokeWidth="1.5"/></svg>,
  settings: <svg width="18" height="18" viewBox="0 0 20 20" fill="none"><circle cx="10" cy="10" r="3" stroke="currentColor" strokeWidth="1.5"/><path d="M10 1v2M10 17v2M1 10h2M17 10h2M3.5 3.5l1.5 1.5M15 15l1.5 1.5M3.5 16.5l1.5-1.5M15 5l1.5-1.5" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round"/></svg>,
};

const navItems = [
  { group: 'Main', items: [
    { path: '/', label: 'Dashboard', icon: icons.dashboard },
    { path: '/employees', label: 'Employees', icon: icons.employees },
    { path: '/attendance', label: 'Attendance', icon: icons.attendance },
    { path: '/leave', label: 'Leave', icon: icons.leave },
    { path: '/payroll', label: 'Payroll', icon: icons.payroll },
    { path: '/reports', label: 'Reports', icon: icons.analytics },
  ]},
  { group: 'Self Service', items: [
    { path: '/me', label: 'My Profile', icon: icons.profile },
    { path: '/me/attendance', label: 'My Attendance', icon: icons.attendance },
    { path: '/me/leave', label: 'My Leave', icon: icons.leave },
    { path: '/me/payslips', label: 'My Payslips', icon: icons.payslips },
    { path: '/expense-claims', label: 'Expense Claims', icon: icons.payslips },
    { path: '/me/approvals', label: 'My Approvals', icon: icons.approvals },
    { path: '/me/inbox', label: 'Inbox', icon: icons.approvals },
    { path: '/me/profile-updates', label: 'My Profile Updates', icon: icons.profile },
    { path: '/team/approvals', label: 'Team Approvals', icon: icons.approvals },
    { path: '/team/profile-updates', label: 'Team Profile Updates', icon: icons.profile },
    { path: '/manager', label: 'Manager Hub', icon: icons.dashboard },
  ]},
  { group: 'Talent', items: [
    { path: '/recruitment', label: 'Recruitment', icon: icons.recruitment },
    { path: '/onboarding', label: 'Onboarding', icon: icons.onboarding },
    { path: '/performance', label: 'Performance', icon: icons.performance },
    { path: '/training', label: 'Training', icon: icons.training },
    { path: '/training/nominations', label: 'Training Nominations', icon: icons.training },
    { path: '/succession', label: 'Succession', icon: icons.org },
    { path: '/engagement', label: 'Engagement', icon: icons.analytics },
  ]},
  { group: 'Organization', items: [
    { path: '/benefits', label: 'Benefits', icon: icons.benefits },
    { path: '/compliance', label: 'Compliance', icon: icons.compliance },
    { path: '/separation', label: 'Separation', icon: icons.separation },
    { path: '/integrations', label: 'Integrations', icon: icons.settings },
    { path: '/sso-mfa', label: 'SSO & MFA', icon: icons.settings },
    { path: '/advanced-reports', label: 'Advanced Reports', icon: icons.analytics },
    { path: '/analytics', label: 'Analytics', icon: icons.analytics },
    { path: '/organization', label: 'Org Structure', icon: icons.org },
    { path: '/settings', label: 'Settings', icon: icons.settings },
  ]},
  { group: 'Admin', items: [
    { path: '/admin/roles', label: 'Roles', icon: icons.settings },
    { path: '/admin/permissions', label: 'Permissions', icon: icons.settings },
    { path: '/admin/user-roles', label: 'User Roles', icon: icons.settings },
    { path: '/admin/field-permissions', label: 'Field Perms', icon: icons.settings },
    { path: '/admin/feature-flags', label: 'Feature Flags', icon: icons.settings },
    { path: '/admin/leave-policies', label: 'Leave Policies', icon: icons.leave },
    { path: '/admin/attendance-rules', label: 'Att. Rules', icon: icons.attendance },
    { path: '/admin/documents', label: 'Documents', icon: icons.compliance },
    { path: '/admin/workflows', label: 'Workflows', icon: icons.approvals },
    { path: '/admin/compliance-data', label: 'Compliance', icon: icons.compliance },
    { path: '/admin/data-retention', label: 'Data Retention', icon: icons.settings },
    { path: '/admin/ai-recommendations', label: 'AI Rules', icon: icons.analytics },
    { path: '/payroll/countries', label: 'Countries', icon: icons.payroll },
  ]},
];

export default function DashboardLayout() {
  const { theme, toggleTheme } = useTheme();
  const { user, logout } = useAuthStore();
  const navigate = useNavigate();
  const location = useLocation();
  const { i18n } = useTranslation();
  const isNeo = theme === 'neobrutalism';
  const [sidebarCollapsed, setSidebarCollapsed] = useState(false);
  const [showUserMenu, setShowUserMenu] = useState(false);

  const sidebarWidth = sidebarCollapsed ? 0 : 260;

  const toggleLanguage = () => {
    const newLang = i18n.language === 'en' ? 'ar' : 'en';
    i18n.changeLanguage(newLang);
    localStorage.setItem('uhr-language', newLang);
    document.documentElement.dir = newLang === 'ar' ? 'rtl' : 'ltr';
  };

  return (
    <div style={{ display: 'flex', minHeight: '100vh', backgroundColor: 'var(--color-light)' }}>
       {!sidebarCollapsed && (
         <div style={{ 
           width: sidebarWidth, 
           flexShrink: 0, 
           position: 'relative',
           display: 'flex',
           flexDirection: 'column'
         }}>
           <div style={{ 
              flex: 1, 
              overflowY: 'auto',
              overflowX: 'hidden',
              paddingRight: '8px',
              scrollbarWidth: 'thin',  /* Firefox */
              scrollbarColor: 'var(--color-medium, #94A3B8) transparent'  /* Firefox */
            }}>
             <Navigation
               logo={
                 <div style={{ display: 'flex', alignItems: 'center', gap: '12px', width: '100%' }}>
                   <div style={{
                     width: 32, height: 32, borderRadius: isNeo ? '6px' : '10px',
                     backgroundColor: 'var(--color-primary)',
                     display: 'flex', alignItems: 'center', justifyContent: 'center',
                     color: '#fff', fontWeight: 800, fontSize: '16px',
                     boxShadow: isNeo ? '3px 3px 0px #000' : 'none',
                   }}>U</div>
                   <div>
                     <div style={{ fontSize: '16px', fontWeight: isNeo ? 700 : 600, color: '#fff', fontFamily: 'var(--font-family-heading)', lineHeight: 1.2 }}>U Hr</div>
                     <div style={{ fontSize: '10px', color: isNeo ? 'rgba(255,255,255,0.4)' : '#475569', letterSpacing: '0.05em', textTransform: 'uppercase' }}>HRIM Platform</div>
                   </div>
                 </div>
               }
             >
               {navItems.map((g) => (
                 <React.Fragment key={g.group}>
                   <NavGroup title={g.group}>
                     {g.items.map((item) => (
                       <NavItem
                         key={item.path}
                         icon={item.icon}
                         isActive={location.pathname === item.path}
                         onClick={() => navigate(item.path)}
                       >
                         {item.label}
                       </NavItem>
                     ))}
                   </NavGroup>
                   <NavDivider />
                 </React.Fragment>
               ))}
             </Navigation>
           </div>
           {/* Scrollbar styling for WebKit browsers */}
           <style>{`
             ::-webkit-scrollbar {
               width: 6px;
               border-radius: 3px;
             }
             ::-webkit-scrollbar-track {
               background: var(--color-light);
               border-radius: 3px;
             }
             ::-webkit-scrollbar-thumb {
               background: var(--color-border);
               border-radius: 3px;
               border: 2px solid var(--color-light);
             }
             ::-webkit-scrollbar-thumb:hover {
               background: var(--color-text-secondary);
             }
           `}</style>
         </div>
       )}
      <div style={{ flex: 1, marginLeft: 0, display: 'flex', flexDirection: 'column', minWidth: 0 }}>
        <header style={{
          height: '64px', display: 'flex', alignItems: 'center', justifyContent: 'space-between',
          padding: '0 24px', backgroundColor: 'var(--color-surface,#fff)',
          borderBottom: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
          position: 'sticky', top: 0, zIndex: 100,
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <button
              onClick={() => setSidebarCollapsed(!sidebarCollapsed)}
              style={{
                background: 'none', border: 'none', cursor: 'pointer', width: 36, height: 36,
                borderRadius: isNeo ? '6px' : '8px', display: 'flex', alignItems: 'center',
                justifyContent: 'center', color: 'var(--color-text-secondary)',
                transition: 'all 0.15s ease', fontSize: '18px',
              }}
              onMouseEnter={e => { e.currentTarget.style.backgroundColor = 'var(--color-light)'; }}
              onMouseLeave={e => { e.currentTarget.style.backgroundColor = 'transparent'; }}
              aria-label={sidebarCollapsed ? 'Open sidebar' : 'Close sidebar'}
            >
              <svg width="20" height="20" viewBox="0 0 20 20" fill="none">
                <path d={sidebarCollapsed ? "M7 4l6 6-6 6" : "M13 4l-6 6 6 6"} stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
            <div>
              <h1 style={{ fontSize: isNeo ? '18px' : '16px', fontWeight: isNeo ? 700 : 600, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>
                {getPageTitle(location.pathname)}
              </h1>
              <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)', marginTop: '2px' }}>
                {new Date().toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}
              </div>
            </div>
          </div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '8px' }}>
            <button
              onClick={toggleLanguage}
              style={{
                background: 'none', border: 'none', cursor: 'pointer', height: 36,
                borderRadius: isNeo ? '6px' : '8px', display: 'flex', alignItems: 'center',
                justifyContent: 'center', color: isNeo ? '#fff' : 'var(--color-text-primary)',
                backgroundColor: isNeo ? 'var(--color-primary)' : 'var(--color-light)',
                fontSize: '14px', fontWeight: 600, padding: '0 12px', gap: '6px',
                transition: 'all 0.15s ease',
              }}
              title={`Switch to ${i18n.language === 'en' ? 'Arabic' : 'English'}`}
            >
              <span>{i18n.language === 'en' ? 'عربي' : 'EN'}</span>
            </button>
            <button
              onClick={toggleTheme}
              style={{
                background: 'none', border: 'none', cursor: 'pointer', height: 36,
                borderRadius: isNeo ? '6px' : '8px', display: 'flex', alignItems: 'center',
                justifyContent: 'center', color: isNeo ? '#fff' : 'var(--color-text-primary)',
                backgroundColor: isNeo ? 'var(--color-primary)' : 'var(--color-light)',
                fontSize: '14px', fontWeight: 600, padding: '0 12px', gap: '6px',
                transition: 'all 0.15s ease',
              }}
              title={`Switch to ${isNeo ? 'Minimalism' : 'Neobrutalism'} theme`}
            >
              <span>{isNeo ? '◇' : '◆'}</span>
              <span style={{ fontSize: '12px' }}>{isNeo ? 'Neo' : 'Min'}</span>
            </button>
            <div style={{ position: 'relative' }}>
              <div
                onClick={() => setShowUserMenu(!showUserMenu)}
                style={{ cursor: 'pointer', padding: '4px', borderRadius: isNeo ? '6px' : '8px', transition: 'background 0.15s', display: 'flex', alignItems: 'center', gap: '8px' }}
                role="button"
                tabIndex={0}
                onKeyDown={(e) => { if (e.key === 'Enter') setShowUserMenu(!showUserMenu); }}
              >
                <Avatar name={user?.name || 'Admin'} size="sm" showOnline bordered />
              </div>
              {showUserMenu && (
                <>
                  <div onClick={() => setShowUserMenu(false)} style={{ position: 'fixed', inset: 0, zIndex: 49 }} />
                  <div style={{
                    position: 'absolute', top: '100%', right: 0, marginTop: '4px',
                    minWidth: '200px', backgroundColor: 'var(--color-surface,#fff)',
                    border: isNeo ? '3px solid #000' : '1px solid var(--color-border)',
                    borderRadius: isNeo ? '10px' : '12px',
                    boxShadow: isNeo ? '4px 4px 0px #000' : '0 10px 25px rgba(0,0,0,0.1)',
                    padding: '6px', zIndex: 50,
                  }}>
                    <div style={{ padding: '8px 12px', borderBottom: isNeo ? '2px solid #000' : '1px solid var(--color-border)', marginBottom: '4px' }}>
                      <div style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)' }}>{user?.name || 'Admin'}</div>
                      <div style={{ fontSize: '12px', color: 'var(--color-text-secondary)' }}>{user?.email || 'admin@uhr.com'}</div>
                    </div>
                    {[
                      { label: 'My Profile', path: '/me', icon: icons.profile },
                      { label: 'Settings', path: '/settings', icon: icons.settings },
                    ].map(item => (
                      <div key={item.path}
                        onClick={() => { navigate(item.path); setShowUserMenu(false); }}
                        style={{ display: 'flex', alignItems: 'center', gap: '10px', padding: '8px 12px', borderRadius: '6px', cursor: 'pointer', fontSize: '14px', color: 'var(--color-text-primary)', transition: 'background 0.1s' }}
                        onMouseEnter={e => { e.currentTarget.style.background = 'var(--color-light)'; }}
                        onMouseLeave={e => { e.currentTarget.style.background = 'transparent'; }}
                      >
                        <span style={{ width: '16px', display: 'flex', color: 'var(--color-text-secondary)' }}>{item.icon}</span>
                        {item.label}
                      </div>
                    ))}
                    <div style={{ borderTop: isNeo ? '2px solid #000' : '1px solid var(--color-border)', margin: '4px 0' }} />
                    <div onClick={() => { logout(); navigate('/login'); setShowUserMenu(false); }}
                      style={{ display: 'flex', alignItems: 'center', gap: '10px', padding: '8px 12px', borderRadius: '6px', cursor: 'pointer', fontSize: '14px', color: 'var(--color-error)', transition: 'background 0.1s' }}
                      onMouseEnter={e => { e.currentTarget.style.background = 'var(--color-error-bg)'; }}
                      onMouseLeave={e => { e.currentTarget.style.background = 'transparent'; }}
                    >
                      <svg width="16" height="16" viewBox="0 0 20 20" fill="none"><path d="M8 17H4a2 2 0 01-2-2V5a2 2 0 012-2h4M16 10H8M13 7l3 3-3 3" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round"/></svg>
                      Sign Out
                    </div>
                  </div>
                </>
              )}
            </div>
          </div>
        </header>
        <main style={{ flex: 1, padding: '28px 32px', overflow: 'auto', animation: 'fadeIn 0.2s ease' }}>
          <Outlet />
        </main>
      </div>
    </div>
  );
}

function getPageTitle(path: string): string {
  const map: Record<string, string> = {
    '/': 'Dashboard', '/employees': 'Employees', '/attendance': 'Attendance',
    '/leave': 'Leave', '/payroll': 'Payroll', '/recruitment': 'Recruitment',
    '/onboarding': 'Onboarding', '/performance': 'Performance',     '/training': 'Training',
    '/training/nominations': 'Training Nominations',
    '/benefits': 'Benefits', '/compliance': 'Compliance', '/separation': 'Separation', '/integrations': 'Integrations', '/sso-mfa': 'SSO & MFA', '/advanced-reports': 'Advanced Reports',
    '/analytics': 'Analytics', '/organization': 'Org Structure', '/settings': 'Settings',
    '/me': 'My Profile', '/me/attendance': 'My Attendance', '/me/leave': 'My Leave',
    '/me/payslips': 'My Payslips',     '/expense-claims': 'Expense Claims',
    '/me/approvals': 'My Approvals',
    '/me/inbox': 'Inbox', '/team/approvals': 'Team Approvals', '/reports': 'Reports',
    '/me/profile-updates': 'Profile Updates',
    '/team/profile-updates': 'Team Profile Updates',
    '/admin/leave-policies': 'Leave Policies',
    '/admin/attendance-rules': 'Attendance Rules',
    '/admin/documents': 'Documents',
    '/admin/workflows': 'Workflows',
    '/admin/compliance-data': 'Compliance Data',
    '/manager': 'Manager Hub',
  };
  return map[path] || 'U Hr';
}
