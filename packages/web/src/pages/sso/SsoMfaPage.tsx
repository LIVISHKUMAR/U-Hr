import React, { useState } from 'react';
import { Card, Button, Badge, Modal, ModalHeader, ModalBody, ModalFooter, Input, Textarea } from '@uhr/design-system';
import { useSsoProviders, useMfaStatus } from '../../hooks/useSsoMfa';

const tableStyle: React.CSSProperties = { width: '100%', borderCollapse: 'collapse' };
const thStyle: React.CSSProperties = { padding: '10px 14px', textAlign: 'left', fontSize: '11px', fontWeight: 600, textTransform: 'uppercase', color: 'var(--color-text-secondary)', background: 'var(--color-bg-secondary, #f5f5f5)' };
const tdStyle: React.CSSProperties = { padding: '10px 14px', fontSize: '13px' };
const DEMO_COMPANY = '00000000-0000-0000-0000-000000000001';
const DEMO_USER = '00000000-0000-0000-0000-000000000002';

export default function SsoMfaPage() {
  const [tab, setTab] = useState<'sso' | 'mfa'>('sso');

  return (
    <div style={{ animation: 'slideUp 0.3s ease' }}>
      <div style={{ marginBottom: '24px' }}>
        <h2 style={{ fontSize: '22px', fontWeight: 700, fontFamily: 'var(--font-family-heading)', color: 'var(--color-text-primary)', margin: 0 }}>SSO & MFA</h2>
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
          Single Sign-On provider configuration and multi-factor authentication settings
        </p>
      </div>

      <div style={{ display: 'flex', gap: '8px', marginBottom: '16px', flexWrap: 'wrap' }}>
        {(['sso', 'mfa'] as const).map(t => (
          <Button key={t} size="sm" variant={tab === t ? 'primary' : 'outline'} onClick={() => setTab(t)}>
            {t === 'sso' ? 'SSO Providers' : 'Multi-Factor Auth'}
          </Button>
        ))}
      </div>

      {tab === 'sso' && <SsoTab />}
      {tab === 'mfa' && <MfaTab />}
    </div>
  );
}

function SsoTab() {
  const { providers, loading, create, remove } = useSsoProviders(DEMO_COMPANY);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({
    name: '', protocol: 'OIDC', clientId: '', clientSecret: '',
    metadataUrl: '', authorizationUrl: '', tokenUrl: '', userinfoUrl: '',
    issuer: '', redirectUri: '', certificate: '', domainHint: '',
  });

  const handleCreate = async () => {
    await create({ ...form, isActive: true, allowIdpInitiated: false });
    setShowCreate(false);
    setForm({ name: '', protocol: 'OIDC', clientId: '', clientSecret: '', metadataUrl: '', authorizationUrl: '', tokenUrl: '', userinfoUrl: '', issuer: '', redirectUri: '', certificate: '', domainHint: '' });
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>SSO Identity Providers</h3>
        <Button size="sm" variant="primary" onClick={() => setShowCreate(true)}>Add Provider</Button>
      </div>

      <Card style={{ padding: '16px', marginBottom: '16px', borderLeft: '4px solid var(--color-info)' }}>
        <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', margin: 0 }}>
          SSO allows employees to log in using your organization's identity provider (Google Workspace, Azure AD, Okta, etc.).
          Configure SAML 2.0 or OpenID Connect endpoints below.
        </p>
      </Card>

      <Card style={{ padding: 0, overflow: 'hidden' }}>
        <table style={tableStyle}>
          <thead>
            <tr>
              <th style={thStyle}>Name</th>
              <th style={thStyle}>Protocol</th>
              <th style={thStyle}>Domain</th>
              <th style={thStyle}>Status</th>
              <th style={thStyle}>Actions</th>
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>Loading...</td></tr>
            ) : providers.length === 0 ? (
              <tr><td colSpan={5} style={{ ...tdStyle, textAlign: 'center', color: 'var(--color-text-secondary)' }}>No SSO providers configured</td></tr>
            ) : providers.map(p => (
              <tr key={p.id} style={{ borderBottom: '1px solid var(--color-border)' }}>
                <td style={tdStyle}><strong>{p.name}</strong></td>
                <td style={tdStyle}><Badge variant={p.protocol === 'SAML' ? 'info' : 'success'}>{p.protocol}</Badge></td>
                <td style={tdStyle}><code style={{ fontSize: '12px' }}>{p.domainHint || '-'}</code></td>
                <td style={tdStyle}><Badge variant={p.isActive ? 'success' : 'neutral'}>{p.isActive ? 'Active' : 'Inactive'}</Badge></td>
                <td style={tdStyle}>
                  <div style={{ display: 'flex', gap: '4px' }}>
                    <Button size="sm" variant="outline">Edit</Button>
                    <Button size="sm" variant="error" onClick={() => remove(p.id)}>Delete</Button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </Card>

      <Modal open={showCreate} onClose={() => setShowCreate(false)}>
        <ModalHeader>Add SSO Provider</ModalHeader>
        <ModalBody>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            <Input label="Provider Name" value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="e.g. Google Workspace" />
            <div>
              <label style={{ display: 'block', fontSize: '12px', fontWeight: 600, color: 'var(--color-text-secondary)', marginBottom: '4px' }}>Protocol</label>
              <select value={form.protocol} onChange={e => setForm({ ...form, protocol: e.target.value })} style={{ width: '100%', padding: '8px 12px', borderRadius: '6px', border: '1px solid var(--color-border)', fontSize: '13px' }}>
                <option value="OIDC">OpenID Connect</option>
                <option value="SAML">SAML 2.0</option>
              </select>
            </div>
            <Input label="Client ID" value={form.clientId} onChange={e => setForm({ ...form, clientId: e.target.value })} placeholder="OAuth client ID" />
            <Input label="Client Secret" value={form.clientSecret} onChange={e => setForm({ ...form, clientSecret: e.target.value })} placeholder="OAuth client secret" type="password" />
            <Input label="Issuer URL" value={form.issuer} onChange={e => setForm({ ...form, issuer: e.target.value })} placeholder="https://accounts.google.com" />
            <Input label="Authorization URL" value={form.authorizationUrl} onChange={e => setForm({ ...form, authorizationUrl: e.target.value })} placeholder="https://accounts.google.com/o/oauth2/v2/auth" />
            <Input label="Token URL" value={form.tokenUrl} onChange={e => setForm({ ...form, tokenUrl: e.target.value })} placeholder="https://oauth2.googleapis.com/token" />
            <Input label="Userinfo URL" value={form.userinfoUrl} onChange={e => setForm({ ...form, userinfoUrl: e.target.value })} placeholder="https://openidconnect.googleapis.com/v1/userinfo" />
            <Input label="Redirect URI" value={form.redirectUri} onChange={e => setForm({ ...form, redirectUri: e.target.value })} placeholder="https://uhr.example.com/auth/callback" />
            <Input label="Domain Hint" value={form.domainHint} onChange={e => setForm({ ...form, domainHint: e.target.value })} placeholder="example.com" />
            {form.protocol === 'SAML' && <Textarea label="X.509 Certificate" value={form.certificate} onChange={e => setForm({ ...form, certificate: e.target.value })} placeholder="-----BEGIN CERTIFICATE-----..." rows={3} />}
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowCreate(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleCreate} disabled={!form.name}>Create</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}

function MfaTab() {
  const { status, loading, enable, verify, disable, totpUri, fetchTotpUri } = useMfaStatus(DEMO_USER);
  const [showSetup, setShowSetup] = useState(false);
  const [verifyCode, setVerifyCode] = useState('');
  const [setupResult, setSetupResult] = useState<any>(null);

  const handleEnable = async () => {
    const result = await enable('TOTP');
    setSetupResult(result);
    await fetchTotpUri();
    setShowSetup(true);
  };

  const handleVerify = async () => {
    const result = await verify(verifyCode);
    if (result.verified) {
      setShowSetup(false);
      setVerifyCode('');
      setSetupResult(null);
    }
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h3 style={{ fontSize: '16px', fontWeight: 600, color: 'var(--color-text-primary)', margin: 0 }}>Multi-Factor Authentication</h3>
        {!status?.enabled ? (
          <Button size="sm" variant="primary" onClick={handleEnable} disabled={loading}>Enable 2FA</Button>
        ) : (
          <Button size="sm" variant="error" onClick={disable}>Disable 2FA</Button>
        )}
      </div>

      <Card style={{ padding: '24px' }}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
          <div>
            <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 12px 0' }}>Status</h4>
            <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Enabled</span>
                <Badge variant={status?.enabled ? 'success' : 'neutral'}>{status?.enabled ? 'Yes' : 'No'}</Badge>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Verified</span>
                <Badge variant={status?.verified ? 'success' : 'warning'}>{status?.verified ? 'Yes' : 'Pending'}</Badge>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Type</span>
                <Badge variant="info">{status?.type || 'None'}</Badge>
              </div>
              <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                <span style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>Locked</span>
                <Badge variant={status?.locked ? 'error' : 'success'}>{status?.locked ? 'Yes' : 'No'}</Badge>
              </div>
            </div>
          </div>

          <div>
            <h4 style={{ fontSize: '14px', fontWeight: 600, color: 'var(--color-text-primary)', margin: '0 0 12px 0' }}>How it works</h4>
            <ul style={{ fontSize: '13px', color: 'var(--color-text-secondary)', margin: 0, paddingLeft: '20px', lineHeight: 1.8 }}>
              <li>Enable 2FA to generate a TOTP secret</li>
              <li>Scan the QR code with Google Authenticator or similar app</li>
              <li>Enter the 6-digit code to verify setup</li>
              <li>Backup codes are generated for emergency access</li>
              <li>After 5 failed attempts, MFA is locked for 15 minutes</li>
            </ul>
          </div>
        </div>
      </Card>

      <Modal open={showSetup} onClose={() => setShowSetup(false)}>
        <ModalHeader>Set Up TOTP 2FA</ModalHeader>
        <ModalBody>
          {setupResult?.secret && (
            <div style={{ textAlign: 'center', marginBottom: '16px' }}>
              <p style={{ fontSize: '13px', color: 'var(--color-text-secondary)', marginBottom: '12px' }}>
                Scan this secret with your authenticator app, or enter it manually:
              </p>
              <div style={{ padding: '12px', background: 'var(--color-bg-secondary, #f5f5f5)', borderRadius: '8px', marginBottom: '12px' }}>
                <code style={{ fontSize: '14px', fontWeight: 600, letterSpacing: '2px' }}>{setupResult.secret}</code>
              </div>
              <p style={{ fontSize: '12px', color: 'var(--color-text-secondary)', margin: 0 }}>
                Issuer: {setupResult.issuer}
              </p>
            </div>
          )}
          <div>
            <Input label="Enter 6-digit code" value={verifyCode} onChange={e => setVerifyCode(e.target.value)} placeholder="000000" maxLength={6} />
            <p style={{ fontSize: '11px', color: 'var(--color-text-secondary)', marginTop: '4px' }}>
              For MVP testing: use code <strong>123456</strong> or any SHA-256-based time code
            </p>
          </div>
        </ModalBody>
        <ModalFooter>
          <Button size="sm" variant="outline" onClick={() => setShowSetup(false)}>Cancel</Button>
          <Button size="sm" variant="primary" onClick={handleVerify} disabled={verifyCode.length !== 6}>Verify & Enable</Button>
        </ModalFooter>
      </Modal>
    </>
  );
}
