import { useState, useEffect, useCallback } from 'react';
import { aiRecommendationsApi } from '../services/api';

export const useAiRecommendations = (employeeId?: string) => {
  const [recommendations, setRecommendations] = useState<any[]>([]);
  const [rules, setRules] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchRecommendations = useCallback(async () => {
    setLoading(true);
    try {
      const [recRes, ruleRes] = await Promise.all([
        aiRecommendationsApi.listRecommendations(employeeId),
        aiRecommendationsApi.listRules(),
      ]);
      setRecommendations(recRes.data);
      setRules(ruleRes.data);
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, [employeeId]);

  useEffect(() => { fetchRecommendations(); }, [fetchRecommendations]);

  const evaluate = async () => {
    await aiRecommendationsApi.evaluate();
    fetchRecommendations();
  };

  const acknowledge = async (id: string) => {
    await aiRecommendationsApi.acknowledge(id);
    fetchRecommendations();
  };

  const dismiss = async (id: string) => {
    await aiRecommendationsApi.dismiss(id);
    fetchRecommendations();
  };

  const createRule = async (data: any) => {
    await aiRecommendationsApi.createRule(data);
    fetchRecommendations();
  };

  const deleteRule = async (id: string) => {
    await aiRecommendationsApi.deleteRule(id);
    fetchRecommendations();
  };

  return { recommendations, rules, loading, error, evaluate, acknowledge, dismiss, createRule, deleteRule, refresh: fetchRecommendations };
};
