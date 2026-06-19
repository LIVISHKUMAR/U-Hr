import { useState, useEffect, useCallback } from 'react';
import { integrationApi } from '../services/api';

export function useWebhooks(companyId: string) {
  const [subscriptions, setSubscriptions] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await integrationApi.webhooks.list(companyId);
      setSubscriptions(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  const create = async (data: any) => {
    const res = await integrationApi.webhooks.create({ ...data, companyId });
    await refresh();
    return res.data;
  };

  const update = async (id: string, data: any) => {
    const res = await integrationApi.webhooks.update(id, data);
    await refresh();
    return res.data;
  };

  const remove = async (id: string) => {
    await integrationApi.webhooks.delete(id);
    await refresh();
  };

  return { subscriptions, loading, create, update, remove, refresh };
}

export function useWebhookEvents(subscriptionId: string | null) {
  const [events, setEvents] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);

  const refresh = useCallback(async () => {
    if (!subscriptionId) return;
    try {
      setLoading(true);
      const res = await integrationApi.webhooks.events(subscriptionId);
      setEvents(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [subscriptionId]);

  useEffect(() => { refresh(); }, [refresh]);

  const dispatch = async (eventType: string, payload: string) => {
    const res = await integrationApi.webhooks.dispatch(subscriptionId!, eventType, payload);
    await refresh();
    return res.data;
  };

  const retry = async (eventId: string) => {
    const res = await integrationApi.webhooks.retry(eventId);
    await refresh();
    return res.data;
  };

  return { events, loading, dispatch, retry, refresh };
}

export function useApiKeys(companyId: string) {
  const [keys, setKeys] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await integrationApi.apiKeys.list(companyId);
      setKeys(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  const create = async (data: any) => {
    const res = await integrationApi.apiKeys.create({ ...data, companyId });
    await refresh();
    return res.data;
  };

  const revoke = async (id: string) => {
    await integrationApi.apiKeys.revoke(id);
    await refresh();
  };

  return { keys, loading, create, revoke, refresh };
}

export function useErpExport() {
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState<any>(null);

  const exportData = async (companyId: string, format = 'json') => {
    try {
      setLoading(true);
      const res = await integrationApi.erp.export(companyId, format);
      setResult(res.data);
      return res.data;
    } catch (e) { console.error(e); throw e; } finally { setLoading(false); }
  };

  return { loading, result, exportData };
}

export function usePayrollExport() {
  const [loading, setLoading] = useState(false);

  const exportCsv = async (companyId: string, month: number, year: number) => {
    try {
      setLoading(true);
      const res = await integrationApi.payroll.exportCsv(companyId, month, year);
      const blob = new Blob([res.data], { type: 'text/csv' });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `payroll_${month}_${year}.csv`;
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (e) { console.error(e); throw e; } finally { setLoading(false); }
  };

  return { loading, exportCsv };
}
