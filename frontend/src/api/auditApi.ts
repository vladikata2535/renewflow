import type { AuditEvent, AuditFilter } from '../types/audit';
import type { Page } from '../types/common';
import { apiClient } from './client';

export async function fetchAuditEvents(filter: AuditFilter): Promise<Page<AuditEvent>> {
  const { data } = await apiClient.get<Page<AuditEvent>>('/admin/audit-events', { params: filter });
  return data;
}
