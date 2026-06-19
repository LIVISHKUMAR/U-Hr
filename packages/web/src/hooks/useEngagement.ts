import { useState, useEffect, useCallback } from 'react';
import { engagementApi } from '../services/api';

export const useEngagementSurveys = () => {
  const [surveys, setSurveys] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchSurveys = useCallback(async () => {
    setLoading(true);
    try {
      const res = await engagementApi.listSurveys();
      setSurveys(res.data);
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchSurveys(); }, [fetchSurveys]);

  const createSurvey = async (data: any) => {
    await engagementApi.createSurvey(data);
    fetchSurveys();
  };

  const activateSurvey = async (id: string) => {
    await engagementApi.activateSurvey(id);
    fetchSurveys();
  };

  const closeSurvey = async (id: string) => {
    await engagementApi.closeSurvey(id);
    fetchSurveys();
  };

  const deleteSurvey = async (id: string) => {
    await engagementApi.deleteSurvey(id);
    fetchSurveys();
  };

  return { surveys, loading, error, createSurvey, activateSurvey, closeSurvey, deleteSurvey, refresh: fetchSurveys };
};
