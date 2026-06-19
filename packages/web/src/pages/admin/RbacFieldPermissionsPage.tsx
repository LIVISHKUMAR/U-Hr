import React, { useEffect, useState } from 'react';
import { Card, Button, Input, Badge } from '@uhr/design-system';
import { authApi, FieldPermissionDto, RoleDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

const RbacFieldPermissionsPage: React.FC = () => {
  const perm = usePermission();
  const [roles, setRoles] = useState<RoleDto[]>([]);
  const [rows, setRows] = useState<FieldPermissionDto[]>([]);
  const [filter, setFilter] = useState({ entityType: '', roleId: '' });
  const [draft, setDraft] = useState<FieldPermissionDto>({
    id: '', roleId: '', entityType: '', fieldName: '',
    accessLevel: 'HIDDEN' as const, maskPattern: '',
  });
  const [error, setError] = useState<string | null>(null);

  const canManage = perm.hasAuthority('PERM_rbac.field.manage');

  useEffect(() => {
    authApi.listRoles().then(setRoles).catch((e) => setError(e.message));
  }, []);

  const load = async () => {
    try {
      const data = await authApi.listFieldPermissions({
        entityType: filter.entityType || undefined,
        roleId: filter.roleId || undefined,
      });
      setRows(data);
    } catch (e: any) {
      setError(e.message);
    }
  };

  const onSave = async () => {
    try {
      const saved = await authApi.upsertFieldPermission(draft);
      setRows((rs) => {
        const idx = rs.findIndex((x) => x.id === saved.id);
        if (idx >= 0) {
          const copy = [...rs];
          copy[idx] = saved;
          return copy;
        }
        return [...rs, saved];
      });
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  return (
    <div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px' }}>Field-Level Permissions</h3>
      {error && <div style={{ color: 'red', marginBottom: '8px' }}>{error}</div>}
      <Card padding="md">
        <div style={{ display: 'flex', gap: '8px', alignItems: 'flex-end' }}>
          <Input label="Entity Type" placeholder="employee" value={filter.entityType} onChange={(e: any) => setFilter((f) => ({ ...f, entityType: e.target.value }))} />
          <div>
            <label style={{ fontSize: '12px' }}>Role</label>
            <select value={filter.roleId} onChange={(e) => setFilter((f) => ({ ...f, roleId: e.target.value }))} style={{ width: '100%', padding: '8px' }}>
              <option value="">— any —</option>
              {roles.map((r) => <option key={r.id} value={r.id}>{r.name} ({r.code})</option>)}
            </select>
          </div>
          <Button onClick={load}>Load</Button>
        </div>
        <table style={{ width: '100%', marginTop: '12px', fontSize: '13px', borderCollapse: 'collapse' }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--color-border)' }}>
              <th style={{ padding: '6px' }}>Role</th>
              <th style={{ padding: '6px' }}>Entity</th>
              <th style={{ padding: '6px' }}>Field</th>
              <th style={{ padding: '6px' }}>Access</th>
              <th style={{ padding: '6px' }}>Mask</th>
            </tr>
          </thead>
          <tbody>
            {rows.map((r) => {
              const role = roles.find((x) => x.id === r.roleId);
              return (
                <tr key={r.id} style={{ borderBottom: '1px solid var(--color-border-light)' }}>
                  <td style={{ padding: '6px' }}>{role ? role.code : r.roleId}</td>
                  <td style={{ padding: '6px' }}><code>{r.entityType}</code></td>
                  <td style={{ padding: '6px' }}><code>{r.fieldName}</code></td>
                  <td style={{ padding: '6px' }}><Badge>{r.accessLevel}</Badge></td>
                  <td style={{ padding: '6px' }}>{r.maskPattern ?? '—'}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
        {canManage && (
          <div style={{ marginTop: '16px', borderTop: '1px solid var(--color-border)', paddingTop: '12px', display: 'grid', gridTemplateColumns: 'repeat(6, 1fr)', gap: '8px' }}>
            <div>
              <label style={{ fontSize: '12px' }}>Role</label>
              <select value={draft.roleId} onChange={(e) => setDraft((d) => ({ ...d, roleId: e.target.value }))} style={{ width: '100%', padding: '8px' }}>
                <option value="">Select…</option>
                {roles.map((r) => <option key={r.id} value={r.id}>{r.code}</option>)}
              </select>
            </div>
            <Input label="Entity" value={draft.entityType} onChange={(e: any) => setDraft((d) => ({ ...d, entityType: e.target.value }))} />
            <Input label="Field" value={draft.fieldName} onChange={(e: any) => setDraft((d) => ({ ...d, fieldName: e.target.value }))} />
            <div>
              <label style={{ fontSize: '12px' }}>Access</label>
              <select value={draft.accessLevel} onChange={(e) => setDraft((d) => ({ ...d, accessLevel: e.target.value as any }))} style={{ width: '100%', padding: '8px' }}>
                <option value="HIDDEN">HIDDEN</option>
                <option value="READ">READ</option>
                <option value="WRITE">WRITE</option>
                <option value="MASK">MASK</option>
              </select>
            </div>
            <Input label="Mask pattern" value={draft.maskPattern ?? ''} onChange={(e: any) => setDraft((d) => ({ ...d, maskPattern: e.target.value }))} />
            <Button onClick={onSave} style={{ alignSelf: 'end' }} disabled={!draft.roleId || !draft.entityType || !draft.fieldName}>Upsert</Button>
          </div>
        )}
      </Card>
    </div>
  );
};

export default RbacFieldPermissionsPage;
