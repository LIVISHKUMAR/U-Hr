import React, { useEffect, useState } from 'react';
import { Card, Button, Input, Badge } from '@uhr/design-system';
import { authApi, PermissionDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

const RbacPermissionsPage: React.FC = () => {
  const perm = usePermission();
  const [perms, setPerms] = useState<PermissionDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [draft, setDraft] = useState({ code: '', resource: '', action: '', description: '' });

  const canManage = perm.hasAuthority('PERM_rbac.permission.manage');

  useEffect(() => {
    authApi.listPermissions()
      .then(setPerms)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  const onCreate = async () => {
    try {
      const created = await authApi.createPermission(draft);
      setPerms((p) => [...p, created]);
      setDraft({ code: '', resource: '', action: '', description: '' });
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  return (
    <div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px' }}>Permissions Catalogue</h3>
      {error && <div style={{ color: 'red', marginBottom: '8px' }}>{error}</div>}
      {loading ? <div>Loading…</div> : (
        <Card padding="md">
          <table style={{ width: '100%', fontSize: '13px', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '8px 4px' }}>Code</th>
                <th style={{ padding: '8px 4px' }}>Resource</th>
                <th style={{ padding: '8px 4px' }}>Action</th>
                <th style={{ padding: '8px 4px' }}>Description</th>
              </tr>
            </thead>
            <tbody>
              {perms.map((p) => (
                <tr key={p.id} style={{ borderBottom: '1px solid var(--color-border-light)' }}>
                  <td style={{ padding: '8px 4px' }}><code>{p.code}</code></td>
                  <td style={{ padding: '8px 4px' }}>{p.resource}</td>
                  <td style={{ padding: '8px 4px' }}>{p.action}</td>
                  <td style={{ padding: '8px 4px' }}>{p.description}</td>
                </tr>
              ))}
            </tbody>
          </table>
          {canManage && (
            <div style={{ marginTop: '16px', borderTop: '1px solid var(--color-border)', paddingTop: '12px', display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '8px' }}>
              <Input placeholder="resource.action" value={draft.code} onChange={(e: any) => {
                const code = e.target.value;
                const [resource, ...rest] = code.split('.');
                setDraft((d) => ({ ...d, code, resource: resource ?? '', action: rest.join('.') }));
              }} />
              <Input placeholder="resource" value={draft.resource} onChange={(e: any) => setDraft((d) => ({ ...d, resource: e.target.value }))} />
              <Input placeholder="action" value={draft.action} onChange={(e: any) => setDraft((d) => ({ ...d, action: e.target.value }))} />
              <Input placeholder="description" value={draft.description} onChange={(e: any) => setDraft((d) => ({ ...d, description: e.target.value }))} />
              <div style={{ gridColumn: '1 / -1' }}>
                <Button onClick={onCreate} disabled={!draft.code || !draft.resource || !draft.action}>Add Permission</Button>
              </div>
            </div>
          )}
        </Card>
      )}
    </div>
  );
};

export default RbacPermissionsPage;
