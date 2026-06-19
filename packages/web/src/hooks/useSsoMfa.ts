import { useState, useEffect, useCallback } from 'react';
import { ssoMfaApi } from '../services/api';

export function useSsoProviders(companyId: string) {
  const [providers, setProviders] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await ssoMfaApi.sso.listProviders(companyId);
      setProviders(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  const create = async (data: any) => {
    const res = await ssoMfaApi.sso.createProvider({ ...data, companyId });
    await refresh();
    return res.data;
  };

  const update = async (id: string, data: any) => {
    const res = await ssoMfaApi.sso.updateProvider(id, data);
    await refresh();
    return res.data;
  };

  const remove = async (id: string) => {
    await ssoMfaApi.sso.deleteProvider(id);
    await refresh();
  };

  return { providers, loading, create, update, remove, refresh };
}

export function useMfaStatus(userId: string | null) {
  const [status, setStatus] = useState<any>(null);
  const [loading, setLoading] = useState(false);
  const [totpUri, setTotpUri] = useState<string | null>(null);

  const refresh = useCallback(async () => {
    if (!userId) return;
    try {
      setLoading(true);
      const res = await ssoMfaApi.mfa.status(userId);
      setStatus(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [userId]);

  useEffect(() => { refresh(); }, [refresh]);

  const enable = async (type = 'TOTP') => {
    const res = await ssoMfaApi.mfa.enable(userId!, type);
    await refresh();
    return res.data;
  };

  const verify = async (code: string) => {
    const res = await ssoMfaApi.mfa.verify(userId!, code);
    await refresh();
    return res.data;
  };

  const disable = async () => {
    await ssoMfaApi.mfa.disable(userId!);
    await refresh();
  };

  const validate = async (code: string) => {
    const res = await ssoMfaApi.mfa.validate(userId!, code);
    return res.data;
  };

  const fetchTotpUri = async () => {
    const res = await ssoMfaApi.mfa.totpUri(userId!);
    setTotpUri(res.data.uri);
    return res.data.uri;
  };

  return { status, loading, enable, verify, disable, validate, totpUri, fetchTotpUri, refresh };
}
