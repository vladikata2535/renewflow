import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { fetchAuditEvents } from '../../api/auditApi';
import { queryKeys } from '../../api/queryKeys';
import type { AuditFilter } from '../../types/audit';

export function useAuditEvents(filter: AuditFilter, enabled: boolean) {
  return useQuery({
    queryKey: queryKeys.audit.list(filter),
    queryFn: () => fetchAuditEvents(filter),
    placeholderData: keepPreviousData,
    enabled,
  });
}
