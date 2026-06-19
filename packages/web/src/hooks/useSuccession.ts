import { useState, useEffect, useCallback } from 'react';
import { successionApi } from '../services/api';

export const useSuccessionPlans = () => {
  const [plans, setPlans] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchPlans = useCallback(async () => {
    setLoading(true);
    try {
      const res = await successionApi.listPlans();
      setPlans(res.data);
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchPlans(); }, [fetchPlans]);

  const createPlan = async (data: any) => {
    await successionApi.createPlan(data);
    fetchPlans();
  };

  const updatePlan = async (id: string, data: any) => {
    await successionApi.updatePlan(id, data);
    fetchPlans();
  };

  const deletePlan = async (id: string) => {
    await successionApi.deletePlan(id);
    fetchPlans();
  };

  return { plans, loading, error, createPlan, updatePlan, deletePlan, refresh: fetchPlans };
};

export const useSuccessionCandidates = (planId: string | null) => {
  const [candidates, setCandidates] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (!planId) return;
    setLoading(true);
    successionApi.listCandidates(planId)
      .then(res => setCandidates(res.data))
      .catch(() => setCandidates([]))
      .finally(() => setLoading(false));
  }, [planId]);

  const addCandidate = async (data: any) => {
    if (!planId) return;
    await successionApi.addCandidate(planId, data);
    const res = await successionApi.listCandidates(planId);
    setCandidates(res.data);
  };

  const updateCandidate = async (candidateId: string, data: any) => {
    if (!planId) return;
    await successionApi.updateCandidate(planId, candidateId, data);
    const res = await successionApi.listCandidates(planId);
    setCandidates(res.data);
  };

  const removeCandidate = async (candidateId: string) => {
    if (!planId) return;
    await successionApi.removeCandidate(planId, candidateId);
    setCandidates(prev => prev.filter(c => c.id !== candidateId));
  };

  return { candidates, loading, addCandidate, updateCandidate, removeCandidate };
};
