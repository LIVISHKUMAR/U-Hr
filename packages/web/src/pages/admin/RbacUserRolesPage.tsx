import React, { useEffect, useState } from 'react';
import { Card, Button, Input, Badge } from '@uhr/design-system';
import { authApi, UserRoleDto, RoleDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

const RbacUserRolesPage: React.FC = () => {
  const perm = usePermission();
  const [userId, setUserId] = useState('');
  const [rows, setRows] = useState<UserRoleDto[]>([]);
  const [roles, setRoles] = useState<RoleDto[]>([]);
  const [draft, setDraft] = useState({ userId: '', roleId: '', companyId: '' });
  const [error, setError] = useState<string | null>(null);

  const canManage = perm.hasAuthority('PERM_rbac.user_role.manage');

  useEffect(() => {
    authApi.listRoles().then(setRoles).catch((e) => setError(e.message));
  }, []);

  const load = async () => {
    if (!userId) return;
    try {
      const r = await authApi.listUserRoles(userId);
      setRows(r);
    } catch (e: any) {
      setError(e.message);
    }
  };

  const onAssign = async () => {
    try {
      const created = await authApi.assignUserRole({
        userId: draft.userId,
        roleId: draft.roleId,
        companyId: draft.companyId || undefined,
        isActive: true,
      });
      setRows((rs) => [...rs, created]);
      setDraft({ userId: '', roleId: '', companyId: '' });
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  const onRevoke = async (id: string) => {
    if (!window.confirm('Revoke this role assignment?')) return;
    try {
      await authApi.revokeUserRole(id);
      setRows((rs) => rs.filter((r) => r.id !== id));
    } catch (e: any) {
      setError(e.message);
    }
  };

  return (
    <div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px' }}>User-Role Assignments</h3>
      {error && <div style={{ color: 'red', marginBottom: '8px' }}>{error}</div>}
      <Card padding="md">
        <div style={{ display: 'flex', gap: '8px', alignItems: 'flex-end' }}>
          <Input label="User ID" value={userId} onChange={(e: any) => setUserId(e.target.value)} />
          <Button onClick={load} disabled={!userId}>Load</Button>
        </div>
        {canManage && (
          <div style={{ marginTop: '16px', display: 'grid', gridTemplateColumns: 'repeat(3, 1fr) auto', gap: '8px' }}>
            <Input label="User ID" value={draft.userId} onChange={(e: any) => setDraft((d) => ({ ...d, userId: e.target.value }))} />
            <div>
              <label style={{ fontSize: '12px' }}>Role</label>
              <select value={draft.roleId} onChange={(e) => setDraft((d) => ({ ...d, roleId: e.target.value }))} style={{ width: '100%', padding: '8px' }}>
                <option value="">Select role…</option>
                {roles.map((r) => <option key={r.id} value={r.id}>{r.name} ({r.code})</option>)}
              </select>
            </div>
            <Input label="Company ID (optional)" value={draft.companyId} onChange={(e: any) => setDraft((d) => ({ ...d, companyId: e.target.value }))} />
            <Button onClick={onAssign} disabled={!draft.userId || !draft.roleId} style={{ alignSelf: 'end' }}>Assign</Button>
          </div>
        )}
        <table style={{ width: '100%', marginTop: '16px', fontSize: '13px', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--color-border)' }}>
              <th style={{ padding: '6px' }}>Role</th>
              <th style={{ padding: '6px' }}>Company</th>
              <th style={{ padding: '6px' }}>Effective</th>
              <th style={{ padding: '6px' }}>Status</th>
              <th style={{ padding: '6px' }}></th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => {
              const role = roles.find((x) => x.id === r.roleId);
              return (
                <tr key={r.id} style={{ borderBottom: '1px solid var(--color-border-light)' }}>
                  <td style={{ padding: '6px' }}>{role ? `${role.name} (${role.code})` : r.roleId}</td>
                  <td style={{ padding: '6px' }}><code>{r.companyId ?? '—'}</code></td>
                  <td style={{ padding: '6px' }}>{r.effectiveFrom} → {r.effectiveTo ?? '∞'}</td>
                  <td style={{ padding: '6px' }}>
                    <Badge variant={r.isActive ? 'success' : 'neutral'}>{r.isActive ? 'active' : 'inactive'}</Badge>
                  </td>
                  <td style={{ padding: '6px' }}>
                    {canManage && r.isActive && <Button size="sm" variant="ghost" onClick={() => onRevoke(r.id)}>Revoke</Button>}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </Card>
    </div>
  );
};

export default RbacUserRolesPage;
