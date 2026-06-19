import { useState, useEffect, useCallback } from 'react';
import { trainingNominationApi } from '../services/api';

export const useTrainingNominations = (params: { employeeId?: string; programId?: string; managerId?: string } = {}) => {
  const [nominations, setNominations] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetch = useCallback(async () => {
    setLoading(true);
    try {
      const res = await trainingNominationApi.list(params);
      setNominations(res.data);
    } catch (e: any) { setError(e.message); }
    finally { setLoading(false); }
  }, [JSON.stringify(params)]);

  useEffect(() => { fetch(); }, [fetch]);

  const create = async (data: any) => { await trainingNominationApi.create(data); fetch(); };
  const managerApprove = async (id: string, managerId: string, comments?: string) => {
    await trainingNominationApi.managerApprove(id, managerId, comments); fetch();
  };
  const lndApprove = async (id: string, lndId: string, comments?: string) => {
    await trainingNominationApi.lndApprove(id, lndId, comments); fetch();
  };
  const enroll = async (id: string) => { await trainingNominationApi.enroll(id); fetch(); };
  const complete = async (id: string, score?: number, certUrl?: string) => {
    await trainingNominationApi.complete(id, score, certUrl); fetch();
  };
  const reject = async (id: string, comments?: string) => {
    await trainingNominationApi.reject(id, comments); fetch();
  };
  const cancel = async (id: string) => { await trainingNominationApi.cancel(id); fetch(); };
  const remove = async (id: string) => { await trainingNominationApi.delete(id); fetch(); };

  return { nominations, loading, error, create, managerApprove, lndApprove, enroll, complete, reject, cancel, remove, refresh: fetch };
};
