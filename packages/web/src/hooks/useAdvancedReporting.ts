import { useState, useEffect, useCallback } from 'react';
import { advancedReportingApi } from '../services/api';

export function useReportTemplates(companyId: string) {
  const [templates, setTemplates] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await advancedReportingApi.templates.list(companyId);
      setTemplates(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  const create = async (data: any) => {
    const res = await advancedReportingApi.templates.create({ ...data, companyId });
    await refresh();
    return res.data;
  };

  const update = async (id: string, data: any) => {
    const res = await advancedReportingApi.templates.update(id, data);
    await refresh();
    return res.data;
  };

  const remove = async (id: string) => {
    await advancedReportingApi.templates.delete(id);
    await refresh();
  };

  const run = async (id: string, format = 'CSV') => {
    const res = await advancedReportingApi.templates.run(id, companyId, format);
    await refresh();
    return res.data;
  };

  return { templates, loading, create, update, remove, run, refresh };
}

export function useReportRuns(companyId: string) {
  const [runs, setRuns] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await advancedReportingApi.runs.list(companyId);
      setRuns(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  return { runs, loading, refresh };
}

export function useScheduledReports(companyId: string) {
  const [scheduled, setScheduled] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);

  const refresh = useCallback(async () => {
    try {
      setLoading(true);
      const res = await advancedReportingApi.scheduled.list(companyId);
      setScheduled(res.data);
    } catch (e) { console.error(e); } finally { setLoading(false); }
  }, [companyId]);

  useEffect(() => { if (companyId) refresh(); }, [companyId, refresh]);

  const create = async (data: any) => {
    const res = await advancedReportingApi.scheduled.create({ ...data, companyId });
    await refresh();
    return res.data;
  };

  const update = async (id: string, data: any) => {
    const res = await advancedReportingApi.scheduled.update(id, data);
    await refresh();
    return res.data;
  };

  const remove = async (id: string) => {
    await advancedReportingApi.scheduled.delete(id);
    await refresh();
  };

  return { scheduled, loading, create, update, remove, refresh };
}

export function useReportExport() {
  const [loading, setLoading] = useState(false);

  const exportCsv = async (companyId: string, dataSource: string, filters?: string, columns?: string) => {
    try {
      setLoading(true);
      const res = await advancedReportingApi.export.csv(companyId, dataSource, filters, columns);
      const blob = new Blob([res.data], { type: 'text/csv' });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = dataSource + '_report.csv';
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (e) { console.error(e); throw e; } finally { setLoading(false); }
  };

  const exportPdf = async (companyId: string, dataSource: string, filters?: string, columns?: string) => {
    try {
      setLoading(true);
      const res = await advancedReportingApi.export.pdf(companyId, dataSource, filters, columns);
      const blob = new Blob([res.data], { type: 'application/pdf' });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = dataSource + '_report.pdf';
      a.click();
      window.URL.revokeObjectURL(url);
    } catch (e) { console.error(e); throw e; } finally { setLoading(false); }
  };

  return { loading, exportCsv, exportPdf };
}
