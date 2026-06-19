import { useState, useEffect, useCallback } from 'react';
import { countryPayrollApi } from '../services/api';

export const useCountryPayroll = () => {
  const [profiles, setProfiles] = useState<any[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchProfiles = useCallback(async () => {
    setLoading(true);
    try {
      const res = await countryPayrollApi.listProfiles();
      setProfiles(res.data);
    } catch (e: any) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { fetchProfiles(); }, [fetchProfiles]);

  const createProfile = async (data: any) => {
    await countryPayrollApi.createProfile(data);
    fetchProfiles();
  };

  const updateProfile = async (code: string, data: any) => {
    await countryPayrollApi.updateProfile(code, data);
    fetchProfiles();
  };

  return { profiles, loading, error, createProfile, updateProfile, refresh: fetchProfiles };
};
