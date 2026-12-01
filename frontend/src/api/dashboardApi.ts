import type { Dashboard } from '../types/dashboard';
import { apiClient } from './client';

export interface DashboardPeriod {
  from: string;
  to: string;
}

export async function fetchDashboard(period: DashboardPeriod): Promise<Dashboard> {
  const { data } = await apiClient.get<Dashboard>('/admin/dashboard', { params: period });
  return data;
}
