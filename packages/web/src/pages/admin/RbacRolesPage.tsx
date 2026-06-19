import React, { useEffect, useState } from 'react';
import { Card, Button, Input, Badge, Checkbox } from '@uhr/design-system';
import { authApi, RoleDto, PermissionDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

const RbacRolesPage: React.FC = () => {
  const perm = usePermission();
  const [roles, setRoles] = useState<RoleDto[]>([]);
  const [allPermissions, setAllPermissions] = useState<PermissionDto[]>([]);
  const [selected, setSelected] = useState<RoleDto | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [draft, setDraft] = useState({ code: '', name: '', description: '' });

  const canManage = perm.hasAuthority('PERM_rbac.role.manage');

  useEffect(() => {
    Promise.all([authApi.listRoles(), authApi.listPermissions()])
      .then(([r, p]) => {
        setRoles(r);
        setAllPermissions(p);
      })
      .catch((e) => setError(e.message ?? 'Failed to load roles'))
      .finally(() => setLoading(false));
  }, []);

  const onCreate = async () => {
    try {
      const created = await authApi.createRole({ ...draft, isSystem: false, isActive: true, permissions: [] });
      setRoles((r) => [...r, created]);
      setDraft({ code: '', name: '', description: '' });
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  const onDelete = async (id: string) => {
    if (!window.confirm('Delete this role? This cannot be undone.')) return;
    try {
      await authApi.deleteRole(id);
      setRoles((r) => r.filter((x) => x.id !== id));
      if (selected?.id === id) setSelected(null);
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  return (
    <div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px' }}>Roles</h3>
      {error && <div style={{ color: 'red', marginBottom: '8px' }}>{error}</div>}
      {loading ? (
        <div>Loading…</div>
      ) : (
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
          <Card padding="md">
            <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>All Roles</h4>
            <ul style={{ listStyle: 'none', padding: 0, margin: 0 }}>
              {roles.map((r) => (
                <li
                  key={r.id}
                  onClick={() => setSelected(r)}
                  style={{
                    padding: '8px 10px',
                    borderRadius: '6px',
                    cursor: 'pointer',
                    background: selected?.id === r.id ? 'var(--color-surface-hover)' : 'transparent',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span>
                      <strong>{r.name}</strong> <code style={{ fontSize: '12px' }}>{r.code}</code>
                    </span>
                    <span>
                      {r.isSystem && <Badge variant="info">system</Badge>}{' '}
                      {!r.isActive && <Badge variant="warning">inactive</Badge>}
                    </span>
                  </div>
                </li>
              ))}
            </ul>
            {canManage && (
              <div style={{ marginTop: '16px', borderTop: '1px solid var(--color-border)', paddingTop: '12px' }}>
                <Input label="Code" value={draft.code} onChange={(e: any) => setDraft((d) => ({ ...d, code: e.target.value }))} placeholder="e.g. hr_specialist" />
                <Input label="Name" value={draft.name} onChange={(e: any) => setDraft((d) => ({ ...d, name: e.target.value }))} placeholder="e.g. HR Specialist" />
                <Input label="Description" value={draft.description} onChange={(e: any) => setDraft((d) => ({ ...d, description: e.target.value }))} />
                <Button onClick={onCreate} disabled={!draft.code || !draft.name} style={{ marginTop: '8px' }}>Create Role</Button>
              </div>
            )}
          </Card>
          <Card padding="md">
            <h4 style={{ fontSize: '14px', fontWeight: 600, marginBottom: '8px' }}>Details</h4>
            {!selected ? (
              <p>Select a role to inspect its permissions.</p>
            ) : (
              <div>
                <div>
                  <strong>{selected.name}</strong> <code>{selected.code}</code>
                </div>
                <div style={{ fontSize: '13px', color: 'var(--color-text-secondary)' }}>{selected.description}</div>
                <h5 style={{ marginTop: '12px', fontSize: '13px' }}>Granted permissions ({selected.permissions.length})</h5>
                <div style={{ maxHeight: 260, overflow: 'auto', fontSize: '12px' }}>
                  {selected.permissions.length === 0 ? (
                    <em>none</em>
                  ) : (
                    selected.permissions.map((p) => <code key={p} style={{ display: 'inline-block', margin: '2px' }}>{p}</code>)
                  )}
                </div>
                {canManage && !selected.isSystem && (
                  <Button variant="outline" color="error" onClick={() => onDelete(selected.id)} style={{ marginTop: '12px' }}>Delete</Button>
                )}
              </div>
            )}
          </Card>
        </div>
      )}
    </div>
  );
};

export default RbacRolesPage;
