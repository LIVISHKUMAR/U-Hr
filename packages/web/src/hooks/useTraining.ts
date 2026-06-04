import { useQuery } from '@tanstack/react-query';
import { trainingApi } from '../services/api';

export function useTrainingPrograms(params?: any) {
  return useQuery({ queryKey: ['trainingPrograms', params], queryFn: () => trainingApi.programs(params).then(r => r.data) });
}

export function useTrainingCourses(params?: any) {
  return useQuery({ queryKey: ['trainingCourses', params], queryFn: () => trainingApi.courses(params).then(r => r.data) });
}
