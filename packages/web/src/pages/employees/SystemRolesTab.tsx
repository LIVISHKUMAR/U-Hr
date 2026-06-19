import React, { useEffect, useState } from 'react';
import { Button, Badge } from '@uhr/design-system';
import { authApi, UserRoleDto, RoleDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

interface SystemRolesTabProps {
  userId: string;
}

const SystemRolesTab: React.FC<SystemRolesTabProps> = ({ userId }) => {
  const perm = usePermission();
  const [assignments, setAssignments] = useState<UserRoleDto[]>([]);
  const [roles, setRoles] = useState<RoleDto[]>([]);
  const [selectedRoleId, setSelectedRoleId] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const canManage = perm.hasAuthority('PERM_rbac.user_role.manage');

  useEffect(() => {
    authApi.listRoles().then(setRoles).catch((e) => setError(e.message));
  }, []);

  useEffect(() => {
    if (!userId) return;
    setLoading(true);
    authApi.listUserRoles(userId)
      .then(setAssignments)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [userId]);

  const handleAssign = async () => {
    if (!selectedRoleId) return;
    try {
      const created = await authApi.assignUserRole({
        userId,
        roleId: selectedRoleId,
        isActive: true,
      });
      setAssignments((prev) => [...prev, created]);
      setSelectedRoleId('');
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  const handleRevoke = async (id: string) => {
    if (!window.confirm('Revoke this role assignment?')) return;
    try {
      await authApi.revokeUserRole(id);
      setAssignments((prev) => prev.filter((a) => a.id !== id));
    } catch (e: any) {
      setError(e.message);
    }
  };

  const getRoleName = (roleId: string) => {
    const role = roles.find((r) => r.id === roleId);
    return role ? `${role.name} (${role.code})` : roleId;
  };

  const assignedRoleIds = assignments.map((a) => a.roleId);
  const availableRoles = roles.filter((r) => !assignedRoleIds.includes(r.id));

  return (
    <div>
      {error && (
        <div style={{ padding: '8px 12px', marginBottom: '12px', background: 'var(--color-error-light, #fee)', color: 'var(--color-error, #d32f2f)', borderRadius: '6px', fontSize: '13px' }}>
          {error}
        </div>
      )}

      {loading ? (
        <p style={{ fontSize: '14px', color: 'var(--color-text-secondary)' }}>Loading roles...</p>
      ) : (
        <>
          {assignments.length === 0 ? (
            <p style={{ fontSize: '14px', color: 'var(--color-text-tertiary)', marginBottom: '16px' }}>No system roles assigned yet.</p>
          ) : (
            <table style={{ width: '100%', fontSize: '13px', borderCollapse: 'collapse', marginBottom: '16px' }}>
              <thead>
                <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--color-border)' }}>
                  <th style={{ padding: '8px 6px' }}>Role</th>
                  <th style={{ padding: '8px 6px' }}>Status</th>
                  <th style={{ padding: '8px 6px' }}>Effective From</th>
                  <th style={{ padding: '8px 6px' }}>Effective To</th>
                  {canManage && <th style={{ padding: '8px 6px' }}></th>}
                </tr>
              </thead>
              <tbody>
                {assignments.map((a) => (
                  <tr key={a.id} style={{ borderBottom: '1px solid var(--color-border-light)' }}>
                    <td style={{ padding: '8px 6px', fontWeight: 500 }}>{getRoleName(a.roleId)}</td>
                    <td style={{ padding: '8px 6px' }}>
                      <Badge variant={a.isActive ? 'success' : 'neutral'} size="sm">
                        {a.isActive ? 'Active' : 'Inactive'}
                      </Badge>
                    </td>
                    <td style={{ padding: '8px 6px', color: 'var(--color-text-secondary)' }}>{a.effectiveFrom ?? '—'}</td>
                    <td style={{ padding: '8px 6px', color: 'var(--color-text-secondary)' }}>{a.effectiveTo ?? 'Indefinite'}</td>
                    {canManage && (
                      <td style={{ padding: '8px 6px' }}>
                        {a.isActive && (
                          <Button size="sm" variant="ghost" onClick={() => handleRevoke(a.id)}>
                            Revoke
                          </Button>
                        )}
                      </td>
                    )}
                  </tr>
                ))}
              </tbody>
            </table>
          )}

          {canManage && availableRoles.length > 0 && (
            <div style={{ display: 'flex', gap: '8px', alignItems: 'flex-end', borderTop: '1px solid var(--color-border)', paddingTop: '16px' }}>
              <div style={{ flex: 1 }}>
                <label style={{ fontSize: '12px', fontWeight: 600, color: 'var(--color-text-tertiary)', display: 'block', marginBottom: '4px' }}>
                  Assign New Role
                </label>
                <select
                  value={selectedRoleId}
                  onChange={(e) => setSelectedRoleId(e.target.value)}
                  style={{
                    width: '100%', padding: '8px 12px', fontSize: '13px',
                    border: '1px solid var(--color-border)', borderRadius: '6px',
                    backgroundColor: 'var(--color-bg, #fff)', color: 'var(--color-text-primary)',
                  }}
                >
                  <option value="">Select a role...</option>
                  {availableRoles.map((r) => (
                    <option key={r.id} value={r.id}>{r.name} ({r.code})</option>
                  ))}
                </select>
              </div>
              <Button onClick={handleAssign} disabled={!selectedRoleId} size="sm">
                Assign
              </Button>
            </div>
          )}

          {canManage && availableRoles.length === 0 && assignments.length > 0 && (
            <p style={{ fontSize: '13px', color: 'var(--color-text-tertiary)', borderTop: '1px solid var(--color-border)', paddingTop: '16px' }}>
              All available roles have been assigned.
            </p>
          )}
        </>
      )}
    </div>
  );
};

export default SystemRolesTab;
