import React, { useEffect, useState } from 'react';
import { Card, Button, Badge } from '@uhr/design-system';
import { authApi, FeatureFlagDto } from '../../services/authApi';
import { usePermission } from '../../hooks/usePermission';

const FeatureFlagsPage: React.FC = () => {
  const perm = usePermission();
  const [flags, setFlags] = useState<FeatureFlagDto[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const canManage = perm.hasAuthority('PERM_feature_flag.manage');

  useEffect(() => {
    authApi.listFeatureFlags()
      .then(setFlags)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  const toggle = async (key: string, enabled: boolean) => {
    try {
      const updated = await authApi.toggleFeatureFlag(key, enabled);
      setFlags((fs) => fs.map((f) => (f.flagKey === updated.flagKey ? updated : f)));
    } catch (e: any) {
      setError(e.response?.data?.message ?? e.message);
    }
  };

  return (
    <div>
      <h3 style={{ fontSize: '16px', fontWeight: 600, marginBottom: '16px' }}>Feature Flags</h3>
      {error && <div style={{ color: 'red', marginBottom: '8px' }}>{error}</div>}
      {loading ? <div>Loading…</div> : (
        <Card padding="md">
          <table style={{ width: '100%', fontSize: '13px', borderCollapse: 'collapse' }}>
            <thead>
              <tr style={{ textAlign: 'left', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '8px 4px' }}>Flag</th>
                <th style={{ padding: '8px 4px' }}>Description</th>
                <th style={{ padding: '8px 4px' }}>State</th>
                <th style={{ padding: '8px 4px' }}>Updated</th>
                <th style={{ padding: '8px 4px' }}></th>
              </tr>
            </thead>
            <tbody>
              {flags.map((f) => (
                <tr key={f.id} style={{ borderBottom: '1px solid var(--color-border-light)' }}>
                  <td style={{ padding: '8px 4px' }}><code>{f.flagKey}</code></td>
                  <td style={{ padding: '8px 4px' }}>{f.description ?? '—'}</td>
                  <td style={{ padding: '8px 4px' }}>
                    <Badge variant={f.enabled ? 'success' : 'neutral'}>{f.enabled ? 'ON' : 'OFF'}</Badge>
                  </td>
                  <td style={{ padding: '8px 4px' }}>{f.updatedAt ?? '—'}</td>
                  <td style={{ padding: '8px 4px' }}>
                    {canManage && (
                      <Button size="sm" variant="outline" onClick={() => toggle(f.flagKey, !f.enabled)}>
                        {f.enabled ? 'Disable' : 'Enable'}
                      </Button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </Card>
      )}
    </div>
  );
};

export default FeatureFlagsPage;
