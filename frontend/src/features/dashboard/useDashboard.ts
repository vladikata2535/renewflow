import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { type DashboardPeriod, fetchDashboard } from '../../api/dashboardApi';
import { queryKeys } from '../../api/queryKeys';

export function useDashboard(period: DashboardPeriod, enabled: boolean) {
  return useQuery({
    queryKey: queryKeys.dashboard.period(period),
    queryFn: () => fetchDashboard(period),
    placeholderData: keepPreviousData,
    enabled,
  });
}
