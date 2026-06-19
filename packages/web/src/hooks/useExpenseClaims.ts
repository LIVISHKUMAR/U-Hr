import { useState, useEffect, useCallback } from 'react';
import { expenseClaimApi } from '../services/api';

export const useExpenseClaims = (params: { employeeId?: string; managerId?: string; companyId?: string } = {}) => {
  const [claims, setClaims] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchClaims = useCallback(async () => {
    setLoading(true);
    try {
      const res = await expenseClaimApi.list(params);
      setClaims(res.data);
    } catch (e: any) { setError(e.message); }
    finally { setLoading(false); }
  }, [JSON.stringify(params)]);

  useEffect(() => { fetchClaims(); }, [fetchClaims]);

  const create = async (data: any) => { await expenseClaimApi.create(data); fetchClaims(); };
  const submit = async (id: string) => { await expenseClaimApi.submit(id); fetchClaims(); };
  const managerApprove = async (id: string, managerId: string, comments?: string) => {
    await expenseClaimApi.managerApprove(id, managerId, comments); fetchClaims();
  };
  const financeApprove = async (id: string, financeId: string, comments?: string) => {
    await expenseClaimApi.financeApprove(id, financeId, comments); fetchClaims();
  };
  const reimburse = async (id: string, reference: string) => {
    await expenseClaimApi.reimburse(id, reference); fetchClaims();
  };
  const reject = async (id: string, userId: string, comments?: string) => {
    await expenseClaimApi.reject(id, userId, comments); fetchClaims();
  };
  const remove = async (id: string) => { await expenseClaimApi.delete(id); fetchClaims(); };

  return { claims, loading, error, create, submit, managerApprove, financeApprove, reimburse, reject, remove, refresh: fetchClaims };
};
